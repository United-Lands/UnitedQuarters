package org.unitedlands.quarters.command.quarters.method.delete;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.QuarterManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.wrapper.StringConstants;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.classes.Confirmation;
import org.unitedlands.unitedlands.classes.Settlement;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

import java.util.concurrent.CopyOnWriteArrayList;

public class DeleteAllMethod extends CommandMethod {

    public DeleteAllMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.delete.all", true);
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(player);
        if (citizen == null) return;

        Settlement settlement = citizen.getSettlement();
        if (settlement == null) throw new CommandMethodException(StringConstants.YOU_ARE_NOT_PART_OF_A_SETTLEMENT);

        Confirmation confirmation = new Confirmation("delete-allquarters");
        confirmation.setRunnable(() -> {
            QuarterManager.getInstance().setQuarters(settlement, new CopyOnWriteArrayList<>());
            QuartersMessaging.sendSuccessMessage(player, "Successfully deleted all quarters in " + settlement.getName());
            QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, "has deleted all quarters in " + settlement.getName(), null);
        }).setTitle("Are you sure you want to delete all the quarters in " + settlement.getName() + "?")
        .setSender(player)
        .setReceiver(player)
        .send();
    }
}
