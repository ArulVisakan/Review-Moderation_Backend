package com.reviewmoderation.model.enums;

import com.reviewmoderation.model.UserRole;

/** Role stored on embedded moderation decisions and history entries (user roles + SYSTEM). */
public enum ActorRole {
    USER,
    MODERATOR,
    SYSTEM;

    public static ActorRole from(UserRole role) {
        return ActorRole.valueOf(role.name());
    }
}
