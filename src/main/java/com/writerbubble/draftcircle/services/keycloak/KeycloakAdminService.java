package com.writerbubble.draftcircle.services.keycloak;

import com.writerbubble.draftcircle.exceptions.users.UserCreationException;
import com.writerbubble.draftcircle.exceptions.users.UserDeletionException;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.UserRepresentation;

import java.util.Optional;

public interface KeycloakAdminService {
    RealmResource getRealm();
    UsersResource getUsersFromRealm();
    String createUser(UserRepresentation userRep, String rawPassword) throws UserCreationException;
    void updateUser(String keycloakId, UserRepresentation rep);
    void updatePassword(String keycloakId, String rawPassword);
    Optional<UserRepresentation> findUser(String keycloakId);
    void deleteUserFromRealm(String keycloakId) throws UserDeletionException;

}
