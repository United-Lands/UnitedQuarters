package org.unitedlands.quarters.object.state;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.unitedlands.unitedlands.classes.PermissionType;

import java.util.List;

public enum ActionType {
    BREAK(PermissionType.BREAK, "Break", "destroy"),
    PLACE(PermissionType.PLACE, "Place", "build"),
    CONTAINER(PermissionType.CONTAINER, "Container"),
    SWITCH(PermissionType.SWITCH, "Switch"),
    BLOCK_USE(PermissionType.BLOCK_USE, "Block Use", "item_use"),
    INTERACT(PermissionType.INTERACT, "Interact");

    private final PermissionType permissionType;
    private final String commonName;
    private final List<String> aliases;

    ActionType(PermissionType permissionType, String commonName, String... aliases) {
        this.permissionType = permissionType;
        this.commonName = commonName;
        this.aliases = List.of(aliases);
    }

    public PermissionType getPermissionType() {
        return permissionType;
    }

    public String getCommonName() {
        return commonName;
    }

    public String getLowerCase() {
        return name().toLowerCase();
    }

    public static @NotNull ActionType fromPermissionType(@NotNull PermissionType type) {
        for (ActionType actionType : values()) {
            if (actionType.permissionType == type) return actionType;
        }
        throw new IllegalArgumentException("Unknown permission type " + type);
    }

    public static @Nullable ActionType fromArgument(@NotNull String argument) {
        String lowerCase = argument.toLowerCase();
        for (ActionType actionType : values()) {
            if (actionType.getLowerCase().equals(lowerCase) || actionType.aliases.contains(lowerCase)) return actionType;
        }
        return null;
    }
}
