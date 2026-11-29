package org.unitedlands.quarters.command.quarters.method.toggle;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;

public class ToggleEmbassyMethod extends CommandMethod {

    public ToggleEmbassyMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.toggle.embassy", true);
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.isPlayerInSettlement(player)) throw new CommandMethodException("general-errors.quarter-not-in-your-settlement");

        quarter.setEmbassy(!quarter.isEmbassy());
        quarter.save();

        if (quarter.isEmbassy()) {
            QuartersMessaging.send(player, "player.toggle.embassy.enabled");
            QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, player.getLocation(), "player.toggle.embassy.enabled-feedback");
        } else {
            QuartersMessaging.send(player, "player.toggle.embassy.disabled");
            QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, player.getLocation(), "player.toggle.embassy.disabled-feedback");
        }
    }
}
