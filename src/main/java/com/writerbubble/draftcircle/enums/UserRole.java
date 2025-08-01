package com.writerbubble.draftcircle.enums;

/**
 * <p>Roles for each registered and active user</p>
 * <ul>
 *     <li><b>NORMAL:</b> The default role of a user. Users with this profile can write their own stories, read restricted stories to the public, can like, comment, modify their favorite and muted lists of elements.</li>
 *     <li><b>STAFF:</b> Role granted by admins. Staff can do what regular users can't do and can nurture lists of fandoms and tags, flag stories and comments as inappropriate, as well as ban users.</li>
 *     <li><b>ADMIN:</b> Role where the user has the absolute command over everything.</li>
 *     <li><b>BANNED:</b> Users with this status have been flagged as rulebreakers and thus can no longer post, comment or change their preferences.</li>
 * </ul>
 */
public enum UserRole {
    NORMAL,
    STAFF,
    ADMIN,
    BANNED
}
