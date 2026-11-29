package org.unitedlands.quarters.command.quarters.method.set;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

public class SetOwnerMethod extends CommandMethod {

    public SetOwnerMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.set.owner", true);
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.isPlayerInSettlement(player)) throw new CommandMethodException("general-errors.quarter-not-in-your-settlement");

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(getArgOrThrow(0, "general-errors.missing-argument"));
        if (citizen == null) throw new CommandMethodException("general-errors.player-not-found");

        if (!quarter.isEmbassy() && !quarter.getSettlement().hasCitizen(citizen)) throw new CommandMethodException("player.set.owner.not-eligible");

        quarter.setOwner(citizen.getUuid());
        quarter.save();

        QuartersMessaging.send(player, "player.set.owner.success", citizen.getName());
        QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, player.getLocation(), "player.set.owner.feedback", citizen.getName());
        if (citizen.getPlayer() != null && citizen.getPlayer().isOnline()) QuartersMessaging.sendInfoMessage(citizen.getPlayer(), player.getLocation(), "notifications.owner-set");
    }
}
