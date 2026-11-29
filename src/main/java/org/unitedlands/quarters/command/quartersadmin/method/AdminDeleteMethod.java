package org.unitedlands.quarters.command.quartersadmin.method;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;

public class AdminDeleteMethod extends CommandMethod {

    public AdminDeleteMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quartersadmin.delete");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        quarter.delete();

        QuartersMessaging.send(player, "player.delete.success");
    }
}
