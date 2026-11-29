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

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(player);
        if (citizen == null) return;

        Settlement settlement = citizen.getSettlement();
        if (settlement == null) throw new CommandMethodException(StringConstants.YOU_ARE_NOT_PART_OF_A_SETTLEMENT);

        SettlementChunk settlementChunk = UnitedLandsDataManager.instance().getSettlementChunk(CoordinateUtils.locationToChunkCoordinates(player.getLocation()));
        if (settlementChunk == null) throw new CommandMethodException("You are not standing within a townblock");

        if (!settlement.equals(settlementChunk.getSettlement())) throw new CommandMethodException("This townblock is not part of your town");

        List<Quarter> quarters = QuarterManager.getInstance().getQuarters(settlementChunk);

        Confirmation confirmation = new Confirmation("delete-plotquarters");
        confirmation.setRunnable(() -> {
            for (Quarter quarter : quarters) {
                quarter.delete();
            }

            QuartersMessaging.sendSuccessMessage(player, "Successfully deleted all quarters in this townblock");
            QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, "has deleted all quarters in a townblock", player.getLocation());
        }).setTitle("Are you sure you want to delete all the quarters in this townblock?")
        .setSender(player)
        .setReceiver(player)
        .send();
    }
}
