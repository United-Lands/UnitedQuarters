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
import org.unitedlands.quarters.object.wrapper.StringConstants;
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
        if (citizen == null) throw new CommandMethodException("No Citizen data found.");
        Settlement settlement = citizen.getSettlement();
        if (settlement == null) throw new CommandMethodException(StringConstants.YOU_ARE_NOT_PART_OF_A_SETTLEMENT);

        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.isPlayerInSettlement(player)) throw new CommandMethodException(StringConstants.THIS_QUARTER_IS_NOT_PART_OF_YOUR_SETTLEMENT);

        quarter.delete();

        QuartersMessaging.sendSuccessMessage(player, StringConstants.SUCCESSFULLY_DELETED_THIS_QUARTER);
        QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, "has deleted a quarter", player.getLocation());
    }
}
