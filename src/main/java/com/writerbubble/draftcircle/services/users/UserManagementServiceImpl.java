package com.writerbubble.draftcircle.services.users;

import com.writerbubble.draftcircle.dtos.user.RoleDto;
import com.writerbubble.draftcircle.services.keycloak.KeycloakAdminServiceImpl;
import com.writerbubble.draftcircle.services.keycloak.KeycloakRoleServiceImpl;
import org.keycloak.representations.idm.RoleRepresentation;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class UserManagementServiceImpl implements UserManagementService {
    private final UserServiceImpl userService;
    private final KeycloakRoleServiceImpl roleService;
    private final KeycloakAdminServiceImpl keycloakAdminService;

    public UserManagementServiceImpl(
        UserServiceImpl userService,
        KeycloakRoleServiceImpl roleService,
        KeycloakAdminServiceImpl keycloakAdminService) {
        this.userService = userService;
        this.roleService = roleService;
        this.keycloakAdminService = keycloakAdminService;
    }

    @Override
    public void promoteToStaff(Long userId) {

    }

    @Override
    public void demoteToUser(Long userId) {

    }

    @Override
    public void banUser(Long userId) {

    }

    @Override
    public void unbanUser(Long userId) {

    }

    @Override
    public void deactivateUser(Long userId) {

    }

    @Override
    public void activateUser(Long userId) {

    }

    @Override
    public void assignToGroup(String userId, String groupId) {
        keycloakAdminService.getUsersFromRealm()
            .get(userId)
            .joinGroup(groupId);
    }

    @Override
    public void assignRole(String userId, String roleName) {
       RoleRepresentation roleRepresentation = roleService.getRepByName(roleName);
       keycloakAdminService.getUsersFromRealm()
            .get(userId)
            .roles()
            .realmLevel()
            .add(Collections.singletonList(roleRepresentation));
    }
}
