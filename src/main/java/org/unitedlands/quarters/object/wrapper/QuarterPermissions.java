package org.unitedlands.quarters.object.wrapper;

import org.jetbrains.annotations.NotNull;
import org.unitedlands.quarters.object.state.PermLevel;
import org.unitedlands.unitedlands.classes.LocationMembership;
import org.unitedlands.unitedlands.classes.PermissionHolder;
import org.unitedlands.unitedlands.classes.PermissionType;

/**
 * Towny's internal permission are intentionally not used to avoid risk of data corruption from internal Towny changes
 * <p>
 * Use {@link #fromTownyActionType(TownyPermission.ActionType) fromTownyActionType} and {@link #fromTownyPermissionLevel(TownyPermission.PermLevel) fromTownyPermissionLevel} to convert them
 */
public class QuarterPermissions implements PermissionHolder {

    public static final int ALWAYS_ALLOWED = LocationMembership.OWNER | LocationMembership.TRUSTED;

    private int breakPermissions = LocationMembership.UNSET;
    private int placePermissions = LocationMembership.UNSET;
    private int containerPermissions = LocationMembership.UNSET;
    private int switchPermissions = LocationMembership.UNSET;
    private int blockUsePermissions = LocationMembership.UNSET;
    private int interactPermissions = LocationMembership.UNSET;

    @Override
    public int getBreakPermissions() {
        return breakPermissions;
    }

    @Override
    public int getPlacePermissions() {
        return placePermissions;
    }

    @Override
    public int getContainerPermissions() {
        return containerPermissions;
    }

    @Override
    public int getSwitchPermissions() {
        return switchPermissions;
    }

    @Override
    public int getBlockUsePermissions() {
        return blockUsePermissions;
    }

    @Override
    public int getInteractPermissions() {
        return interactPermissions;
    }

    public int getPermissions(@NotNull PermissionType type) {
        return switch (type) {
            case BREAK -> breakPermissions;
            case PLACE -> placePermissions;
            case CONTAINER -> containerPermissions;
            case SWITCH -> switchPermissions;
            case BLOCK_USE -> blockUsePermissions;
            case INTERACT -> interactPermissions;
        };
    }

    public void setPermissions(@NotNull PermissionType type, int permissions) {
        switch (type) {
            case BREAK -> breakPermissions = permissions;
            case PLACE -> placePermissions = permissions;
            case CONTAINER -> containerPermissions = permissions;
            case SWITCH -> switchPermissions = permissions;
            case BLOCK_USE -> blockUsePermissions = permissions;
            case INTERACT -> interactPermissions = permissions;
        }
    }

    public void setPermission(@NotNull PermissionType type, @NotNull PermLevel level, boolean allowed) {
        int permissions = getPermissions(type);
        setPermissions(type, allowed ? permissions | level.getMembership() : permissions & ~level.getMembership());
    }

    public void resetPermissions(@NotNull PermissionType type) {
        setPermissions(type, LocationMembership.UNSET);
    }

    /**
     * @return True if the resident can perform the specified action under these permissions
     */
    public boolean testPermission(@NotNull PermissionType type, int membership) {
        if ((membership & ALWAYS_ALLOWED) != 0) return true;
        return (getPermissions(type) & membership) != 0;
    }

    public String createPermissionLine(@NotNull PermissionType type) {
        int permissions = getPermissions(type);

        StringBuilder line = new StringBuilder();
        for (PermLevel level : PermLevel.values()) {
            line.append((permissions & level.getMembership()) != 0 ? level.getSymbol() : '-');
        }
        return line.toString();
    }
}
