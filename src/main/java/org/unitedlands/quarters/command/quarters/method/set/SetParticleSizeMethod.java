package org.unitedlands.quarters.command.quarters.method.set;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.CitizenMetadataManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

public class SetParticleSizeMethod extends CommandMethod {

    public SetParticleSizeMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.set.particlesize");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(player);
        if (citizen == null) return;

        String arg = getArgOrThrow(0, "general-errors.missing-argument");

        float value;
        try {
            value = Float.parseFloat(arg);
        } catch (NumberFormatException e) {
            throw new CommandMethodException("general-errors.invalid-argument", QuartersMessaging.escape(arg));
        }

        if (value < 0.0F || value > 4.0F) throw new CommandMethodException("player.set.particlesize.invalid-value");

        Quarter quarter = getQuarterAtPlayerOrNull(player);

        if (quarter != null && quarter.hasBasicCommandPermissions(player)) {
            quarter.setParticleSize(value);

            QuartersMessaging.send(player, "player.set.particlesize.success", value);
            QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, player.getLocation(), "player.set.particlesize.feedback", value);
            return;
        }

        CitizenMetadataManager.getInstance().setParticleSize(citizen, value);
        QuartersMessaging.send(player, "player.set.particlesize.default-success", value);
    }
}
