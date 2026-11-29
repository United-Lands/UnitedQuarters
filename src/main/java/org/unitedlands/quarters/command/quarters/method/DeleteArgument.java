package org.unitedlands.quarters.command.quarters.method;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.command.quarters.method.delete.DeleteAllMethod;
import org.unitedlands.quarters.command.quarters.method.delete.DeletePlotMethod;
import org.unitedlands.quarters.object.base.CommandArgument;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.classes.Settlement;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

public class DeleteArgument extends CommandArgument {

    public DeleteArgument(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.delete", true);
    }

    @Override
    public void execute() {
        if (args.length == 0) {
            deleteQuarterAtLocation();
            return;
        }

        parseMethod(sender, args[0].toLowerCase(), CommandMethod.removeFirstArgument(args));
    }

    @Override
    protected void parseMethod(CommandSender sender, String method, String[] args) {
        switch (method) {
            case "all" -> new DeleteAllMethod(sender, args).execute();
            case "plot" -> new DeletePlotMethod(sender, args).execute();
        }
    }

    private void deleteQuarterAtLocation() {
        Player player = getSenderAsPlayerOrThrow();

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(player);
        if (citizen == null) throw new CommandMethodException("general-errors.no-citizen-data");
        Settlement settlement = citizen.getSettlement();
        if (settlement == null) throw new CommandMethodException("general-errors.not-in-settlement");

        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.isPlayerInSettlement(player)) throw new CommandMethodException("general-errors.quarter-not-in-your-settlement");

        quarter.delete();

        QuartersMessaging.send(player, "player.delete.success");
        QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, player.getLocation(), "player.delete.feedback");
    }
}
