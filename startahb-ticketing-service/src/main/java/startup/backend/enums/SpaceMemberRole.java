package startup.backend.enums;

public enum SpaceMemberRole {
    OWNER,   // the space creator — cannot be removed, only the space itself can be deleted
    MEMBER   // added/removed freely by any existing member
}
