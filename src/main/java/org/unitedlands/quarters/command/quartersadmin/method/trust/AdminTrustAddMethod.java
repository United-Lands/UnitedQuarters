package org.unitedlands.quarters.command.quartersadmin.method.trust;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

import java.util.List;
import java.util.UUID;

public class AdminTrustAddMethod extends CommandMethod {

    public AdminTrustAddMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quartersadmin.trust.add");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        String targetCitizenName = getArgOrThrow(0, "general-errors.missing-player-name");
        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(targetCitizenName);

        if (citizen == null) throw new CommandMethodException("general-errors.player-not-found");

        UUID uuid = citizen.getUuid();
        List<UUID> trusted = quarter.getTrusted();
        if (!trusted.contains(uuid)) {
            trusted.add(citizen.getUuid());

            quarter.setTrusted(trusted);
            quarter.save();

            QuartersMessaging.send(player, "player.trust.add.success");
        } else {
            QuartersMessaging.send(player, "player.trust.add.already-trusted");
        }
    }
}
