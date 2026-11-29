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

        Citizen resident = UnitedLandsDataManager.instance().getCitizen(player);
        if (resident == null) return;

        Settlement town = resident.getSettlement();
        if (town == null) throw new CommandMethodException(StringConstants.YOU_ARE_NOT_PART_OF_A_TOWN);

        Confirmation confirmation = new Confirmation("delete-allquarters");
        confirmation.setRunnable(() -> {
            QuarterManager.getInstance().setQuarters(town, new CopyOnWriteArrayList<>());
            QuartersMessaging.sendSuccessMessage(player, "Successfully deleted all quarters in " + town.getName());
            QuartersMessaging.sendCommandFeedbackToTown(town, player, "has deleted all quarters in " + town.getName(), null);
        }).setTitle("Are you sure you want to delete all the quarters in " + town.getName() + "?")
        .setSender(player)
        .setReceiver(player)
        .send();
    }
}
