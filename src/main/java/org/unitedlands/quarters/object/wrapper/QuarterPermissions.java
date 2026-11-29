package org.unitedlands.quarters.object.wrapper;

import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.state.ActionType;
import org.unitedlands.quarters.object.state.PermLevel;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.classes.Country;
import org.unitedlands.unitedlands.classes.LocationMembership;
import org.unitedlands.unitedlands.classes.PermissionType;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Towny's internal permission are intentionally not used to avoid risk of data corruption from internal Towny changes
 * <p>
 * Use {@link #fromTownyActionType(TownyPermission.ActionType) fromTownyActionType} and {@link #fromTownyPermissionLevel(TownyPermission.PermLevel) fromTownyPermissionLevel} to convert them
 */
public class QuarterPermissions {

    private Map<PermLevel, Boolean> buildPerms = makeDefaultPerms();
    private Map<PermLevel, Boolean> destroyPerms = makeDefaultPerms();
    private Map<PermLevel, Boolean> switchPerms = makeDefaultPerms();
    private Map<PermLevel, Boolean> itemUsePerms = makeDefaultPerms();

    public Map<PermLevel, Boolean> getPermissions(@NotNull ActionType type) {
        return switch (type) {
            case BUILD -> buildPerms;
            case DESTROY -> destroyPerms;
            case SWITCH -> switchPerms;
            case ITEM_USE -> itemUsePerms;
        };
    }

    /**
     * @return True if the resident can perform the specified action under these permissions
     */
    public boolean testPermission(@NotNull PermissionType type, @NotNull Citizen citizen, @NotNull Quarter quarter) {
        Map<PermLevel, Boolean> perms = getPermissions(fromTownyActionType(type));
        return perms.get(getPermLevel(citizen, quarter));
    }

    /**
     * Calculates the {@link PermLevel} the player is considered under these permissions
     * @return The {@link PermLevel} of the player under these permissions in the specified quarter
     */
    public PermLevel getPermLevel(@NotNull Citizen citizen, @NotNull Quarter quarter) {
        OfflinePlayer player = citizen.getPlayer();
        if (player == null) return PermLevel.OUTSIDER;

        if (quarter.isPlayerInTown(citizen)) return PermLevel.RESIDENT;

        Country country = quarter.getCountry();
        if (country != null) {
            Country citizenCountry = citizen.getCountry();

            if (country.equals(citizenCountry)) return PermLevel.NATION;

            // TODO: Allies
            //if (country.hasAlly(citizenCountry)) return PermLevel.ALLY;
        }

        return PermLevel.OUTSIDER;
    }

    public void setPermission(@NotNull ActionType type, @NotNull PermLevel level, boolean allowed) {
        switch (type) {
            case BUILD -> buildPerms.put(level, allowed);
            case DESTROY -> destroyPerms.put(level, allowed);
            case SWITCH -> switchPerms.put(level, allowed);
            case ITEM_USE -> itemUsePerms.put(level, allowed);
        }
    }

    public void setPermissions(@NotNull ActionType type, @NotNull Map<PermLevel, Boolean> perms) {
        verifyPermissionsOrThrow(perms);

        switch(type) {
            case BUILD -> buildPerms = perms;
            case DESTROY -> destroyPerms = perms;
            case SWITCH -> switchPerms = perms;
            case ITEM_USE -> itemUsePerms = perms;
        }
    }

    public void resetPermissions(@NotNull ActionType type) {
        switch(type) {
            case BUILD -> buildPerms = makeDefaultPerms();
            case DESTROY -> destroyPerms = makeDefaultPerms();
            case SWITCH -> switchPerms = makeDefaultPerms();
            case ITEM_USE -> itemUsePerms = makeDefaultPerms();
        }
    }

    public static @NotNull ActionType fromTownyActionType(@NotNull PermissionType type) {
        return switch (type) {
            case PLACE -> ActionType.BUILD;
            case BREAK -> ActionType.DESTROY;
            case CONTAINER -> ActionType.SWITCH;
            case SWITCH -> ActionType.SWITCH;
            case INTERACT -> ActionType.SWITCH;
            case BLOCK_USE -> ActionType.ITEM_USE;
        };
    }

    public static @NotNull PermissionType toTownyActionType(@NotNull ActionType type) {
        return switch (type) {
            case BUILD -> PermissionType.PLACE;
            case DESTROY -> PermissionType.BREAK;
            case SWITCH -> PermissionType.SWITCH;
            case ITEM_USE -> PermissionType.BLOCK_USE;
        };
    }

    public static @NotNull PermLevel fromTownyPermissionLevel(@NotNull int level) {
        return switch (level) {
            case LocationMembership.SETTLEMENT_RESIDENT -> PermLevel.RESIDENT;
            case LocationMembership.COUNTRY_RESIDENT -> PermLevel.NATION;
            case LocationMembership.ALLY -> PermLevel.ALLY;
            case LocationMembership.FOREIGNER -> PermLevel.OUTSIDER;
            default -> PermLevel.OUTSIDER;
        };
    }

    public static @NotNull int toTownyPermissionLevel(@NotNull PermLevel level) {
        return switch (level) {
            case RESIDENT -> LocationMembership.SETTLEMENT_RESIDENT;
            case NATION -> LocationMembership.COUNTRY_RESIDENT;
            case ALLY -> LocationMembership.ALLY;
            case OUTSIDER -> LocationMembership.FOREIGNER;
        };
    }

    public static void verifyPermissionsOrThrow(Map<PermLevel, Boolean> perms) {
        for (PermLevel level : PermLevel.values()) {
            if (perms.get(level) == null) throw new IllegalArgumentException("Permission map is missing value " + level);
        }
    }

    private static Map<PermLevel, Boolean> makeDefaultPerms() {
        Map<PermLevel, Boolean> perms = new ConcurrentHashMap<>();

        perms.put(PermLevel.RESIDENT, false);
        perms.put(PermLevel.NATION, false);
        perms.put(PermLevel.ALLY, false);
        perms.put(PermLevel.OUTSIDER,false);

        return perms;
    }

    public String createPermissionLine(@NotNull ActionType type) {
        Map<PermLevel, Boolean> perms = getPermissions(type);

        return (perms.get(PermLevel.RESIDENT) ? "r" : "-") +
                (perms.get(PermLevel.NATION) ? "n" : "-") +
                (perms.get(PermLevel.ALLY) ? "a" : "-") +
                (perms.get(PermLevel.OUTSIDER) ? "o" : "-");
    }
}
