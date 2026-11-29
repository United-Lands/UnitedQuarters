package org.unitedlands.quarters.listener;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.entity.Boat;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Minecart;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import org.unitedlands.quarters.api.manager.QuarterManager;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.classes.PermissionType;
import org.unitedlands.unitedlands.classes.PlotType;
import org.unitedlands.unitedlands.classes.SettlementChunk;
import org.unitedlands.unitedlands.classes.events.base.PermissablePlayerActionEvent;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

import java.util.Set;

/**
 * This listener is to override and allow actions in quarters when the user has the necessary permissions
 */
public class TownyActionListener implements Listener {

    public static final Set<Material> VEHICLE_MATERIALS = Set.of(
            Material.ACACIA_BOAT, Material.BAMBOO_RAFT, Material.BIRCH_BOAT, Material.CHERRY_BOAT,
            Material.DARK_OAK_BOAT, Material.JUNGLE_BOAT, Material.MANGROVE_BOAT, Material.OAK_BOAT,
            Material.PALE_OAK_BOAT, Material.SPRUCE_BOAT, Material.ACACIA_CHEST_BOAT, Material.BAMBOO_CHEST_RAFT,
            Material.BIRCH_CHEST_BOAT, Material.CHERRY_CHEST_BOAT, Material.DARK_OAK_CHEST_BOAT, Material.JUNGLE_CHEST_BOAT,
            Material.MANGROVE_CHEST_BOAT, Material.OAK_CHEST_BOAT, Material.PALE_OAK_CHEST_BOAT, Material.SPRUCE_CHEST_BOAT,
            Material.MINECART, Material.CHEST_MINECART, Material.FURNACE_MINECART, Material.HOPPER_MINECART,
            Material.TNT_MINECART
    );

    @EventHandler(priority = EventPriority.HIGH)
    public void onBuild(PermissablePlayerActionEvent event) {
        parseEvent(event);
    }

    public void parseEvent(@NotNull PermissablePlayerActionEvent event) {
        //if (event.isInWilderness()) return;

        Location location = event.getLocation();

        Quarter quarter = QuarterManager.getInstance().getQuarter(location);
        if (quarter == null || !quarter.hasOwner()) return;

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(event.getPlayer().getUniqueId());
        if (citizen == null) return;

        int membership = quarter.getMembership(citizen);

        boolean allowed = quarter.getPermissions().testPermission(event.getPermissionType(), membership)
                || isAllowedByQuarterType(event, quarter, citizen);

        if (allowed) allowed = passesPlotTypeRestrictions(event, membership);

        event.setCancelled(!allowed);
    }

    private boolean isAllowedByQuarterType(PermissablePlayerActionEvent event, Quarter quarter, Citizen citizen) {
        boolean typeAction = switch (quarter.getType()) {
            case STATION -> isVehicleAction(event);
            case INN -> isBedAction(event);
            case APARTMENT -> false;
        };
        if (!typeAction) return false;

        return quarter.isEmbassy() || quarter.isPlayerInTown(citizen);
    }

    private boolean isVehicleAction(PermissablePlayerActionEvent event) {
        if (event.getPermissionType() == PermissionType.PLACE) return isVehicle(event.getMaterial());
        if (event.getPermissionType() == PermissionType.INTERACT) return isVehicle(event.getEntityType());
        return false;
    }

    private boolean isBedAction(PermissablePlayerActionEvent event) {
        if (event.getPermissionType() != PermissionType.BLOCK_USE) return false;
        return Tag.BEDS.isTagged(event.getLocation().getBlock().getType());
    }

    private boolean passesPlotTypeRestrictions(PermissablePlayerActionEvent event, int membership) {
        if (event.getMaterial() == null && event.getEntityType() == null) return true;

        SettlementChunk settlementChunk = UnitedLandsDataManager.instance().getSettlementChunk(event.getLocation());
        if (settlementChunk == null) return true;

        PlotType plotType = settlementChunk.getPlotType();
        if (plotType == null) return true;

        if (event.getEntityType() != null)
            return plotType.allowsEntity(event.getPermissionType(), event.getEntityType(), membership);
        return plotType.allowsMaterial(event.getPermissionType(), event.getMaterial(), membership);
    }

    private boolean isVehicle(Material material) {
        return material != null && VEHICLE_MATERIALS.contains(material);
    }

    private boolean isVehicle(EntityType entityType) {
        if (entityType == null || entityType.getEntityClass() == null) return false;
        return Boat.class.isAssignableFrom(entityType.getEntityClass())
                || Minecart.class.isAssignableFrom(entityType.getEntityClass());
    }

}
