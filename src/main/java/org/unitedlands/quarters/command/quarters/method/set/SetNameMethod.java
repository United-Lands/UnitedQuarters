package org.unitedlands.quarters.command.quarters.method.set;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;

public class SetNameMethod extends CommandMethod {

    public SetNameMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.set.name");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.hasBasicCommandPermissions(player)) throw new CommandMethodException("general-errors.no-quarter-permission");

        if (args.length == 0) throw new CommandMethodException("general-errors.missing-argument");
        String name = String.join(" ", args);

        int maxNameLength = 32;
        if (name.length() > maxNameLength) throw new CommandMethodException("player.set.name.too-long", maxNameLength);

        quarter.setName(name);
        quarter.save();

        QuartersMessaging.send(player, "player.set.name.success", QuartersMessaging.escape(name));
        QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, quarter.getFirstCornerOfFirstCuboid(), "player.set.name.feedback", QuartersMessaging.escape(name));
    }
}
