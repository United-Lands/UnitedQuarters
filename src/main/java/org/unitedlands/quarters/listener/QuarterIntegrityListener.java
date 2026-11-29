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
    public void onSettlementRemoveCitizen(SettlementPlayerLeaveEvent event) {
        Settlement settlement = event.getSettlement();
        Citizen citizen = event.getCitizen();

        for (Quarter quarter : QuarterManager.getInstance().getQuarters(settlement)) {
            if (quarter.isCitizenOwner(citizen) && !quarter.isEmbassy()) {
                quarter.setOwner(null); // Remove their ownership if it's not an embassy
                quarter.save();
            }
        }
    }

    @EventHandler
    public void onSettlementUnclaimChunk(SettlementUnclaimEvent event) {
        Settlement settlement = event.getSettlement();
        if (settlement == null) return;

        for (Quarter quarter : QuarterManager.getInstance().getQuarters(event.getChunkCoordinates())) {
            quarter.delete(); // The quarter now contains wilderness and should not exist
        }
    }

    @EventHandler
    public void onNewCitizen(CitizenCreatedEvent event) {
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
        Settlement settlement = event.getSettlement();
        if (settlement == null) return;

        if (!QuarterManager.getInstance().hasQuarter(event.getSettlementChunk())) return;

        Citizen citizen = event.getBuyer();
        if (citizen == null) return;

        United.messenger().sendRaw(
                citizen.getPlayer().getPlayer(),
                "<red>The plot you are claiming contains regions from the plugin Quarters that may allow others to alter the plot</red>");
    }
}
