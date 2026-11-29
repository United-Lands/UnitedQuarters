package org.unitedlands.quarters.command.quarters.method.set;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.CitizenMetadataManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.wrapper.StringConstants;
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

        String arg = getArgOrThrow(0, StringConstants.A_REQUIRED_ARGUMENT_WAS_NOT_PROVIDED);

        float value;
        try {
            value = Float.parseFloat(arg);
        } catch (NumberFormatException e) {
            throw new CommandMethodException(StringConstants.A_PROVIDED_ARGUMENT_WAS_INVALID + arg);
        }

        if (value < 0.0F || value > 4.0F) throw new CommandMethodException("Provided value is invalid, please provide a value between 0.0 and 4.0");

        Quarter quarter = getQuarterAtPlayerOrNull(player);

        if (quarter != null && quarter.hasBasicCommandPermissions(player)) {
            quarter.setParticleSize(value);

            QuartersMessaging.sendSuccessMessage(player, "Successfully changed this quarter's particle size to " + value);
            QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, "has changed a quarter's particle size to " + value, player.getLocation());
            return;
        }

        CitizenMetadataManager.getInstance().setParticleSize(citizen, value);
        QuartersMessaging.sendSuccessMessage(player, "Successfully changed your default quarter particle size to " + value);
    }
}
