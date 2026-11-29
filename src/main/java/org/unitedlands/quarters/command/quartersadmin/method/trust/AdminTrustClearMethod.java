package org.unitedlands.quarters.command.quartersadmin.method.trust;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;

import java.util.List;
import java.util.UUID;

public class AdminTrustClearMethod extends CommandMethod {

    public AdminTrustClearMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quartersadmin.trust.clear");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        List<UUID> trusted = quarter.getTrusted();
        trusted.clear();

        quarter.setTrusted(trusted);
        quarter.save();

        QuartersMessaging.send(player, "player.trust.clear.success");
    }
}
