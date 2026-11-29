package org.unitedlands.quarters.command.quarters.method.delete;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.QuarterManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.wrapper.StringConstants;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.classes.Confirmation;
import org.unitedlands.unitedlands.classes.Settlement;
import org.unitedlands.unitedlands.classes.SettlementChunk;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;
import org.unitedlands.unitedlands.utils.CoordinateUtils;

import java.util.List;

public class DeletePlotMethod extends CommandMethod {

    public DeletePlotMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.delete.plot", true);
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();

        Citizen resident = UnitedLandsDataManager.instance().getCitizen(player);
        if (resident == null) return;

        Settlement town = resident.getSettlement();
        if (town == null) throw new CommandMethodException(StringConstants.YOU_ARE_NOT_PART_OF_A_TOWN);

        SettlementChunk townBlock = UnitedLandsDataManager.instance().getSettlementChunk(CoordinateUtils.locationToChunkCoordinates(player.getLocation()));
        if (townBlock == null) throw new CommandMethodException("You are not standing within a townblock");

        if (!town.equals(townBlock.getSettlement())) throw new CommandMethodException("This townblock is not part of your town");

        List<Quarter> quarters = QuarterManager.getInstance().getQuarters(townBlock);

        Confirmation confirmation = new Confirmation("delete-plotquarters");
        confirmation.setRunnable(() -> {
            for (Quarter quarter : quarters) {
                quarter.delete();
            }

            QuartersMessaging.sendSuccessMessage(player, "Successfully deleted all quarters in this townblock");
            QuartersMessaging.sendCommandFeedbackToTown(town, player, "has deleted all quarters in a townblock", player.getLocation());
        }).setTitle("Are you sure you want to delete all the quarters in this townblock?")
        .setSender(player)
        .setReceiver(player)
        .send();
    }
}
