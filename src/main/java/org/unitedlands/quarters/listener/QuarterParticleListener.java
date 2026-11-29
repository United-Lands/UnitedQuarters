package org.unitedlands.quarters.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.unitedlands.quarters.Quarters;
import org.unitedlands.quarters.api.manager.ConfigManager;
import org.unitedlands.quarters.api.manager.ParticleManager;
import org.unitedlands.quarters.api.manager.QuarterManager;

public class QuarterParticleListener implements Listener {

    @EventHandler
    public void onPlayerJoin(final PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Quarters instance = Quarters.getInstance();

        player.getScheduler().runAtFixedRate(instance, task -> {
            if (!QuarterManager.getInstance().shouldRenderOutlinesForPlayer(player)) return;

            ParticleManager pm = ParticleManager.getInstance();
            pm.drawParticlesAtCurrentSelection(player);
            pm.drawParticlesAtAllQuarters(player);
            }, () -> {}, 1L, ConfigManager.getTicksBetweenParticleOutlines()
        );
    }
}
