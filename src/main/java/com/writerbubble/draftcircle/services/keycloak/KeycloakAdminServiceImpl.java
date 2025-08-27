package com.writerbubble.draftcircle.services.keycloak;

import com.writerbubble.draftcircle.config.keycloak.KeycloakPropertiesConfig;
import com.writerbubble.draftcircle.exceptions.DuplicateResourceException;
import com.writerbubble.draftcircle.exceptions.users.UserCreationException;
import com.writerbubble.draftcircle.exceptions.users.UserDeletionException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.Optional;

/**
 * <p>Wrapper for Java's Keycloak admin API client.</p>
 * <p>The methods here serve as a way to communicate between <code>UserService</code> and Keycloak.</p>
 */
@Slf4j
@Service
public class KeycloakAdminServiceImpl implements KeycloakAdminService {
    private final Keycloak keycloak;
    private final KeycloakPropertiesConfig propertiesConfig;

    public KeycloakAdminServiceImpl(
        Keycloak keycloak,
        KeycloakPropertiesConfig propertiesConfig
    ) {
        this.keycloak = keycloak;
        this.propertiesConfig = propertiesConfig;
    }

    @Override
    public RealmResource getRealm() {
        return keycloak.realm(propertiesConfig.getRealm());
    }

    @Override
    public UsersResource getUsersFromRealm() {
        return getRealm().users();
    }

    @Override
    public String createUser(UserRepresentation userRep, String rawPassword) throws UserCreationException {
        String keycloakId;
        try (Response response = getUsersFromRealm().create(userRep)) {
            int statusCode = response.getStatus();
            switch (statusCode) {
                case 201 -> { // Success
                    keycloakId = response.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");
                    getUsersFromRealm().get(keycloakId)
                        .resetPassword(buildPasswordCredential(rawPassword, false));
                    return keycloakId;
                }
                case 409 -> {
                    log.warn("User already exists in Keycloak: {}", userRep.getUsername());
                    throw new UserCreationException(MessageFormat.format("user {0} already exists: status code {1}", userRep.getUsername(), statusCode));
                }
                case 400 -> {
                    log.error("Bad request when creating user in Keycloak: {}", userRep.getUsername());
                    throw new UserCreationException(MessageFormat.format("Bad request when creating user: status code {0}", statusCode));
                }
                default -> {
                    log.error("Error creating user: status code {}", statusCode);
                    throw new UserCreationException(MessageFormat.format("Error creating user: status code {0}", statusCode));
                }
            }
        }  catch (ProcessingException e) {
            log.error("Error creating user in Keycloak", e);
            throw new UserCreationException("Error creating user");
        }
    }

    @Override
    public void updateUser(String keycloakId, UserRepresentation rep) {
        getUsersFromRealm().get(keycloakId).update(rep);
    }


    @Override
    public void updatePassword(String keycloakId, String rawPassword) {
        getUsersFromRealm().get(keycloakId).resetPassword(buildPasswordCredential(rawPassword, false));
    }

    @Override
    public Optional<UserRepresentation> findUser(String keycloakId) {
        try {
            return Optional.of(getUsersFromRealm().get(keycloakId).toRepresentation());
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public void deleteUserFromRealm(String keycloakId) throws UserDeletionException {
        try {
            getUsersFromRealm().get(keycloakId).remove();
            log.info("User {} deleted from Keycloak", keycloakId);
        } catch (Exception e) {
            log.error("Failed to delete user {} from Keycloak", keycloakId, e);
            throw new UserDeletionException(MessageFormat.format("Failed to delete user {0}: {1}", keycloakId, e));
        }


}

    private CredentialRepresentation buildPasswordCredential(String rawPassword, boolean temporary) {
        CredentialRepresentation cred = new CredentialRepresentation();
        cred.setTemporary(temporary);
        cred.setType(CredentialRepresentation.PASSWORD);
        cred.setValue(rawPassword);
        return cred;
    }

}
