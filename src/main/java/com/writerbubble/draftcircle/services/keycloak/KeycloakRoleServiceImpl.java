package com.writerbubble.draftcircle.services.keycloak;

import com.writerbubble.draftcircle.config.keycloak.KeycloakPropertiesConfig;
import com.writerbubble.draftcircle.dtos.user.RoleDto;
import com.writerbubble.draftcircle.enums.UserRole;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.*;
import org.keycloak.representations.idm.ClientRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KeycloakRoleServiceImpl implements KeycloakRoleService {
    private final Keycloak keycloak;
    private final KeycloakPropertiesConfig propertiesConfig;

    public KeycloakRoleServiceImpl(Keycloak keycloak, KeycloakPropertiesConfig propertiesConfig) {
        this.keycloak = keycloak;
        this.propertiesConfig = propertiesConfig;
    }

    /**
     * Returns realm's roles resource.
     * @return Current realm roles resource.
     */
    private RolesResource rolesResourceInstance() {
        return keycloak.realm(propertiesConfig.getRealm()).roles();
    }


    @Override
    public String mapRoleName(UserRole role) {
        return switch (role) {
            case NORMAL -> "NORMAL";
            case STAFF -> "STAFF";
            case ADMIN -> "ADMIN";
            case BANNED -> "BANNED";
        };

    }

    @Override
    public void setSingleClientRole(String keycloakUserId, UserRole targetRole) {
        RealmResource realm =  keycloak.realm(propertiesConfig.getRealm());
        String clientId = propertiesConfig.getApplication().getClientId();

        // Retrieve client
        List<ClientRepresentation> clients = realm.clients().findByClientId(clientId);
        if (clients.isEmpty()) {
            throw new IllegalStateException("Client not found: " + clientId);
        }
        String clientUuid = clients.getFirst().getId();
        ClientResource clientResource = realm.clients().get(clientUuid);

        // Retrieve all client roles
        List<RoleRepresentation> allClientRoles = clientResource.roles().list();
        String wanted = mapRoleName(targetRole);

        RoleRepresentation targetRoleRep = allClientRoles.stream()
            .filter(r -> r.getName().equals(wanted))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("Keycloak role not found: " + wanted));

        UsersResource users = realm.users();
        UserResource userResource = users.get(keycloakUserId);
        RoleScopeResource userClientRoles = userResource.roles().clientLevel(clientUuid);

        // Retirer tous les rôles client actuels de ce « groupe » applicatif
        List<RoleRepresentation> current = userClientRoles.listAll();
        List<RoleRepresentation> toRemove = current.stream()
            .filter(r -> r.getName().equals("NORMAL") ||
                r.getName().equals("STAFF") ||
                r.getName().equals("ADMIN") ||
                r.getName().equals("BANNED"))
            .toList();
        if (!toRemove.isEmpty()) {
            userClientRoles.remove(toRemove);
        }

        // Add target role
        userClientRoles.add(List.of(targetRoleRep));

    }

    @Override
    public void create(RoleDto roleDto) {
        RoleRepresentation role = new RoleRepresentation();
        role.setName(roleDto.name());
        role.setDescription(roleDto.description());

        rolesResourceInstance().create(role);
    }

    @Override
    public List<RoleDto> getAll() {
        List<RoleRepresentation> roleRepresentations = rolesResourceInstance().list();

        return roleRepresentations.stream().map(r -> new RoleDto(r.getName(), r.getDescription())).toList();
    }

    public RoleRepresentation getRepByName(String roleName) {
        return rolesResourceInstance().get(roleName).toRepresentation();
    }

    @Override
    public RoleDto getByName(String roleName) {
        RoleRepresentation roleRepresentation = getRepByName(roleName);

        return new RoleDto(roleRepresentation.getName(), roleRepresentation.getDescription());
    }

}
