package org.unitedlands.quarters.command.quartersadmin.method.set;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;

public class AdminSetNameMethod extends CommandMethod {

    public AdminSetNameMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quartersadmin.set.name");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (args.length == 0) throw new CommandMethodException("general-errors.missing-argument");
        String name = String.join(" ", args);

        int maxNameLength = 32;
        if (name.length() > maxNameLength) throw new CommandMethodException("player.set.name.too-long", maxNameLength);

        quarter.setName(name);
        quarter.save();

        QuartersMessaging.send(player, "player.set.name.success", QuartersMessaging.escape(name));
    }
}
