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

public class SetPermMethod extends CommandMethod {

    public SetPermMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.set.perm");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.hasBasicCommandPermissions(player)) throw new CommandMethodException("general-errors.no-quarter-permission");

        String typeArg = getArgOrThrow(0, "player.set.perm.missing-action-type");
        List<ActionType> types;
        if (typeArg.equalsIgnoreCase("all")) {
            types = List.of(ActionType.values());
        } else {
            ActionType type = ActionType.fromArgument(typeArg);
            if (type == null) throw new CommandMethodException("player.set.perm.invalid-action-type");
            types = List.of(type);
        }

        PermLevel level = PermLevel.fromArgument(getArgOrThrow(1, "player.set.perm.missing-perm-level"));
        if (level == null) throw new CommandMethodException("player.set.perm.invalid-perm-level");

        boolean allowed = Boolean.parseBoolean(getArgOrThrow(2, "player.set.perm.missing-boolean"));

        for (ActionType type : types) {
            quarter.getPermissions().setPermission(type.getPermissionType(), level, allowed);
        }
        quarter.save();

        String lowerCaseLevel = level.getCommonName().toLowerCase();
        String lowerCaseType = types.size() == 1 ? types.get(0).getCommonName().toLowerCase() : "all";

        QuartersMessaging.send(player, "player.set.perm.success", lowerCaseLevel, lowerCaseType, allowed);
        QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, player.getLocation(), "player.set.perm.feedback", lowerCaseLevel, lowerCaseType, allowed);
    }
}
