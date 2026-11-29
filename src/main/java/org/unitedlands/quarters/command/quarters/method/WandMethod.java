package org.unitedlands.quarters.command.quarters.method;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.ConfigManager;
import org.unitedlands.quarters.api.manager.CitizenMetadataManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

import java.util.HashMap;

public class WandMethod extends CommandMethod {

    public WandMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.wand");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(player);
        if (citizen == null) return;

        CitizenMetadataManager cmm = CitizenMetadataManager.getInstance();

        boolean hasReceivedFreeWand = cmm.hasReceivedFreeWand(citizen);
        if (hasReceivedFreeWand) throw new CommandMethodException("player.wand.already-received");

        HashMap<Integer, ItemStack> remaining = player.getInventory().addItem(new ItemStack(ConfigManager.getWandMaterial()));
        if (!remaining.isEmpty()) throw new CommandMethodException("player.wand.inventory-full");

        cmm.setHasReceivedFreeWand(citizen, true);

        QuartersMessaging.send(player, "player.wand.success");
    }
}
