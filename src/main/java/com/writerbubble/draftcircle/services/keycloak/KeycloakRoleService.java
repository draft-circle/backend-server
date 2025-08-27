package com.writerbubble.draftcircle.services.keycloak;

import com.writerbubble.draftcircle.dtos.user.RoleDto;
import com.writerbubble.draftcircle.enums.UserRole;

import java.util.List;

public interface KeycloakRoleService {
    String mapRoleName(UserRole role);
    void setSingleClientRole(String keycloakUserId, UserRole targetRole);
    void create(RoleDto roleDto);
    List<RoleDto> getAll();
    RoleDto getByName(String roleName);

}
