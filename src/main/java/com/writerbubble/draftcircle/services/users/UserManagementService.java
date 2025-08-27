package com.writerbubble.draftcircle.services.users;

public interface UserManagementService {
    void promoteToStaff(Long userId);
    void demoteToUser(Long userId);
    void banUser(Long userId);
    void unbanUser(Long userId);
    void deactivateUser(Long userId);
    void activateUser(Long userId);
    void assignToGroup(String userId, String groupId);
    void assignRole(String userId, String roleName);
}
