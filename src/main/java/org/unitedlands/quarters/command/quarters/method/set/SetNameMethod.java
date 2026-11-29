package org.unitedlands.quarters.command.quarters.method.set;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.wrapper.StringConstants;

public class SetNameMethod extends CommandMethod {

    public SetNameMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.set.name");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.hasBasicCommandPermissions(player)) throw new CommandMethodException(StringConstants.YOU_DO_NOT_HAVE_PERMISSION_TO_PERFORM_THIS_ACTION);

        if (args.length == 0) throw new CommandMethodException(StringConstants.A_REQUIRED_ARGUMENT_WAS_NOT_PROVIDED);
        String name = String.join(" ", args);

        int maxNameLength = 32;
        if (name.length() > maxNameLength) throw new CommandMethodException("Specified name is too long, max length is " + maxNameLength);

        quarter.setName(name);
        quarter.save();

        QuartersMessaging.sendSuccessMessage(player, "Successfully changed this quarter's name to " + name);
        QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, "has changed a quarter's name to " + name, quarter.getFirstCornerOfFirstCuboid());
    }
}
