package org.unitedlands.quarters.listener;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import org.unitedlands.quarters.api.manager.QuarterManager;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.state.QuarterType;
import org.unitedlands.unitedlands.classes.Citizen;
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
            Material.SPRUCE_BOAT, Material.ACACIA_CHEST_BOAT, Material.BAMBOO_CHEST_RAFT, Material.BIRCH_CHEST_BOAT,
            Material.CHERRY_CHEST_BOAT, Material.DARK_OAK_CHEST_BOAT, Material.JUNGLE_CHEST_BOAT, Material.MANGROVE_CHEST_BOAT,
            Material.OAK_CHEST_BOAT, Material.SPRUCE_CHEST_BOAT, Material.MINECART
    );

    @EventHandler
    public void onBuild(PermissablePlayerActionEvent event) {
        parseEvent(event);
    }

    public void parseEvent(@NotNull PermissablePlayerActionEvent event) {
        //if (event.isInWilderness()) return;

        Location location = event.getLocation();

        Quarter quarter = QuarterManager.getInstance().getQuarter(location);
        if (quarter == null) return;

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(event.getPlayer().getUniqueId());
        if (citizen == null) return;

        if (quarter.testPermission(event.getPermissionType(), citizen)) {
            event.setCancelled(false);
            return;
        }

        if (quarter.getType().equals(QuarterType.STATION)) handleStation(event, quarter);
    }

    private void handleStation(PermissablePlayerActionEvent event, Quarter quarter) {
        if (!isVehicle(event.getLocation().getBlock().getType())) return;

        if (quarter.isEmbassy()) {
            event.setCancelled(false);
            return;
        }

        if (quarter.isPlayerInTown(event.getPlayer())) event.setCancelled(false);
    }

    private boolean isVehicle(Material material) {
        return VEHICLE_MATERIALS.contains(material);
    }

    // @EventHandler
    // public void onPlayerDeniedBedUse(PlayerDeniedBedUseEvent event) {
    //     Quarter quarter = QuarterManager.getInstance().getQuarter(event.getLocation());
    //     if (quarter == null) return;

    //     Player player = event.getPlayer();
    //     if (player == null) return;

    //     Resident resident = TownyAPI.getInstance().getResident(player);
    //     if (resident == null) return;

    //     if (quarter.isResidentOwner(resident) || quarter.getTrustedResidents().contains(resident)) {
    //         event.setCancelled(true);
    //         return;
    //     }

    //     if (!quarter.getType().equals(QuarterType.INN)) return;

    //     if (quarter.isEmbassy()) {
    //         event.setCancelled(true);
    //         return;
    //     }

    //     if (quarter.isPlayerInTown(player)) event.setCancelled(true);
    // }
}
