package org.unitedlands.quarters.listener;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.ConfigManager;
import org.unitedlands.quarters.api.manager.QuarterManager;
import org.unitedlands.quarters.api.manager.CitizenMetadataManager;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.state.EntryNotificationType;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.managers.UnitedLandsEconomyManager;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;
import org.unitedlands.utils.United;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * This class handles the notifications that may appear when entering a quarter
 */
public class QuarterEntryListener implements Listener {

    private static final Map<UUID, Optional<Quarter>> QUARTER_PLAYER_IS_IN = new ConcurrentHashMap<>();

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (!event.hasChangedBlock()) return;

        Player player = event.getPlayer();

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(player);
        if (citizen == null) return;

        Location to = event.getTo();

        Quarter quarter = QuarterManager.getInstance().getQuarter(to);

        Optional<Quarter> previousQuarter = QUARTER_PLAYER_IS_IN.getOrDefault(player.getUniqueId(), Optional.empty());
        if (quarter != null && (previousQuarter.isEmpty() || !previousQuarter.get().equals(quarter)))
            onQuarterEntry(quarter, citizen);

        QUARTER_PLAYER_IS_IN.put(player.getUniqueId(), Optional.ofNullable(quarter));
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) { // This listener is to prevent an alert when connecting inside a quarter
        Player player = event.getPlayer();
        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(player);
        if (citizen == null) return;

        Quarter quarter = QuarterManager.getInstance().getQuarter(player.getLocation());

        QUARTER_PLAYER_IS_IN.put(player.getUniqueId(), Optional.ofNullable(quarter));
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        QUARTER_PLAYER_IS_IN.remove(event.getPlayer().getUniqueId());
    }

    private void onQuarterEntry(Quarter quarter, Citizen citizen) {
        CitizenMetadataManager cmm = CitizenMetadataManager.getInstance();

        if (cmm.hasEntryNotifications(citizen) && ConfigManager.areEntryNotificationsAllowed())
            sendEntryNotification(quarter, citizen);

        if (cmm.hasEntryBlinking(citizen) && ConfigManager.isEntryParticleBlinkingAllowed())
            quarter.blinkForCitizen(citizen);
    }

    private void sendEntryNotification(Quarter quarter, Citizen citizen) {
        Player player = citizen.getPlayer().getPlayer();
        if (player == null) return;

        String owner = quarter.hasOwner()
                ? QuartersMessaging.citizenLink(player, quarter.getOwner())
                : QuartersMessaging.get(player, "notifications.entry.unowned");

        String message = QuartersMessaging.get(player, "notifications.entry.message",
                QuartersMessaging.hexColour(quarter.getColour()),
                QuartersMessaging.escape(quarter.getName()),
                owner,
                quarter.getType().getCommonName(),
                quarter.getUUID());

        if (quarter.isForSale()) {
            message += QuartersMessaging.get(player, "notifications.entry.for-sale",
                    UnitedLandsEconomyManager.instance().format(quarter.getPrice()),
                    quarter.getUUID());
        }

        EntryNotificationType notificationType = CitizenMetadataManager.getInstance().getEntryNotificationType(citizen);

        switch (notificationType) {
            case ACTION_BAR -> player.sendActionBar(United.miniMessage().get().deserialize(message));
            case CHAT -> QuartersMessaging.sendRaw(player, message);
        }
    }
}
