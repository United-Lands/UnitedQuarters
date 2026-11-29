package org.unitedlands.quarters.command.quarters.method.delete;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.QuarterManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.exception.CommandMethodException;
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
        if (settlement == null) throw new CommandMethodException("general-errors.not-in-settlement");

        Confirmation confirmation = new Confirmation("delete-allquarters");
        confirmation.setRunnable(() -> {
            QuarterManager.getInstance().setQuarters(settlement, new CopyOnWriteArrayList<>());
            QuartersMessaging.send(player, "player.delete.all.success", settlement.getCleanName());
            QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, null, "player.delete.all.feedback", settlement.getCleanName());
        }).setTitle(QuartersMessaging.get(player, "player.delete.all.confirm", settlement.getCleanName()))
        .setSender(player)
        .setReceiver(player)
        .send();
    }
}
