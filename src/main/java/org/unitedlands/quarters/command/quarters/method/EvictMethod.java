package org.unitedlands.quarters.command.quarters.method;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;

import java.util.UUID;

public class EvictMethod extends CommandMethod {

    public EvictMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.evict", true);
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.isPlayerInSettlement(player)) throw new CommandMethodException("general-errors.quarter-not-in-your-settlement");

        UUID owner = quarter.getOwner();
        if (owner == null) throw new CommandMethodException("general-errors.no-owner");

        quarter.setOwner(null);
        quarter.save();

        QuartersMessaging.send(player, "player.evict.success");
        QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, player.getLocation(), "player.evict.feedback");
    }
}
