package org.unitedlands.quarters.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.unitedlands.quarters.api.manager.QuarterManager;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.classes.Settlement;
import org.unitedlands.unitedlands.classes.events.citizen.CitizenCreatedEvent;
import org.unitedlands.unitedlands.classes.events.settlement.SettlementPlayerLeaveEvent;
import org.unitedlands.unitedlands.classes.events.settlement.SettlementUnclaimEvent;
import org.unitedlands.unitedlands.classes.events.settlementchunk.SettlementChunkPrePurchaseEvent;
import org.unitedlands.utils.United;

import java.util.List;
import java.util.UUID;

/**
 * This class listens to events to clean up and maintain the integrity of quarters' internal state
 */
public class QuarterIntegrityListener implements Listener {

    @EventHandler
    public void onTownRemoveResident(SettlementPlayerLeaveEvent event) {
        Settlement town = event.getSettlement();
        Citizen resident = event.getCitizen();

        for (Quarter quarter : QuarterManager.getInstance().getQuarters(town)) {
            if (quarter.isResidentOwner(resident) && !quarter.isEmbassy()) {
                quarter.setOwner(null); // Remove their ownership if it's not an embassy
                quarter.save();
            }
        }
    }

    @EventHandler
    public void onTownUnclaimTownBlock(SettlementUnclaimEvent event) {
        Settlement town = event.getSettlement();
        if (town == null) return;

        for (Quarter quarter : QuarterManager.getInstance().getQuarters(event.getChunkCoordinates())) {
            quarter.delete(); // The quarter now contains wilderness and should not exist
        }
    }

    @EventHandler
    public void onNewResident(CitizenCreatedEvent event) {
        UUID uuid = event.getCitizen().getUuid();

        for (Quarter quarter : QuarterManager.getInstance().getAllQuarters()) {
            boolean wasChanged = false;

            if (quarter.isOwner(uuid)) {
                quarter.setOwner(null);
                quarter.setPriceToDefaultIfApplicable();
                wasChanged = true;
            }

            List<UUID> trusted = quarter.getTrusted();
            if (trusted.remove(uuid)) {
                quarter.setTrusted(trusted);
                wasChanged = true;
            }

            if (wasChanged) quarter.save();
        }
    }

    @EventHandler
    public void onPlotPurchasedByPlayer(SettlementChunkPrePurchaseEvent event) {
        Settlement town = event.getSettlement();
        if (town == null) return;

        if (!QuarterManager.getInstance().hasQuarter(event.getSettlementChunk())) return;

        Citizen resident = event.getBuyer();
        if (resident == null) return;

        United.messenger().sendRaw(
                resident.getPlayer().getPlayer(),
                "<red>The plot you are claiming contains regions from the plugin Quarters that may allow others to alter the plot</red>");
    }
}
