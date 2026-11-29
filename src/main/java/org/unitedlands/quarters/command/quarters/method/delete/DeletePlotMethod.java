package org.unitedlands.quarters.command.quarters.method.delete;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.QuarterManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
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
        if (settlement == null) throw new CommandMethodException("general-errors.not-in-settlement");

        SettlementChunk settlementChunk = UnitedLandsDataManager.instance().getSettlementChunk(CoordinateUtils.locationToChunkCoordinates(player.getLocation()));
        if (settlementChunk == null) throw new CommandMethodException("player.delete.plot.not-in-plot");

        if (!settlement.equals(settlementChunk.getSettlement())) throw new CommandMethodException("player.delete.plot.not-your-plot");

        List<Quarter> quarters = QuarterManager.getInstance().getQuarters(settlementChunk);

        Confirmation confirmation = new Confirmation("delete-plotquarters");
        confirmation.setRunnable(() -> {
            for (Quarter quarter : quarters) {
                quarter.delete();
            }

            QuartersMessaging.send(player, "player.delete.plot.success");
            QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, player.getLocation(), "player.delete.plot.feedback");
        }).setTitle(QuartersMessaging.get(player, "player.delete.plot.confirm"))
        .setSender(player)
        .setReceiver(player)
        .send();
    }
}
