package org.unitedlands.quarters.command.quarters.method.set;

import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.state.ActionType;
import org.unitedlands.quarters.object.state.PermLevel;
import org.unitedlands.quarters.object.wrapper.StringConstants;

public class SetPermMethod extends CommandMethod {

    public SetPermMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.set.perm");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.hasBasicCommandPermissions(player)) throw new CommandMethodException(StringConstants.YOU_DO_NOT_HAVE_PERMISSION_TO_PERFORM_THIS_ACTION);

        String typeArg = getArgOrThrow(0, "No action type provided");
        List<ActionType> types;
        if (typeArg.equalsIgnoreCase("all")) {
            types = List.of(ActionType.values());
        } else {
            ActionType type = ActionType.fromArgument(typeArg);
            if (type == null) throw new CommandMethodException("Invalid action type provided");
            types = List.of(type);
        }

        PermLevel level = PermLevel.fromArgument(getArgOrThrow(1, "No perm level provided"));
        if (level == null) throw new CommandMethodException("Invalid perm level provided");

        boolean allowed = Boolean.parseBoolean(getArgOrThrow(2, "No boolean provided"));

        for (ActionType type : types) {
            quarter.getPermissions().setPermission(type.getPermissionType(), level, allowed);
        }
        quarter.save();

        String lowerCaseLevel = level.getCommonName().toLowerCase();
        String lowerCaseType = types.size() == 1 ? types.get(0).getCommonName().toLowerCase() : "all";

        QuartersMessaging.sendSuccessMessage(player, "Successfully set " + lowerCaseLevel + " " + lowerCaseType + " permissions to " + allowed);
        QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, "has set a quarter's " + lowerCaseLevel + " " + lowerCaseType + " permissions to " + allowed, player.getLocation());
    }
}
