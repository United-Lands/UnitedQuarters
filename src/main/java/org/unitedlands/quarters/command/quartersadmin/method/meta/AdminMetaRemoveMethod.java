package org.unitedlands.quarters.command.quartersadmin.method.meta;

import org.bukkit.command.CommandSender;
// import org.bukkit.entity.Player;
// import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
// import org.unitedlands.quarters.object.entity.Quarter;
// import org.unitedlands.quarters.object.exception.CommandMethodException;

public class AdminMetaRemoveMethod extends CommandMethod {

    public AdminMetaRemoveMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quartersadmin.meta.remove");
    }

    @Override
    public void execute() {
        // Player player = getSenderAsPlayerOrThrow();
        // Quarter quarter = getQuarterAtPlayerOrThrow(player);

        // String key = getArgOrThrow(0, "No meta key provided", false);

        // if (!quarter.removeMetaData(key, true)) throw new CommandMethodException("This quarter has no meta named " + key);

        // QuartersMessaging.sendSuccessMessage(player, "Successfully removed meta key " + key + " from this quarter");
    }
}
