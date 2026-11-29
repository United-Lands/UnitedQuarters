package org.unitedlands.quarters.object.infoscreen;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.Quarters;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.ConfigManager;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.wrapper.QuarterPermissions;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.classes.LocationMembership;
import org.unitedlands.unitedlands.classes.infoscreen.InfoScreen;
import org.unitedlands.unitedlands.managers.UnitedLandsEconomyManager;

import java.awt.Color;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class QuarterInfoScreen extends InfoScreen {

    private static final String PATH = "info-screens.quarter.";

    public QuarterInfoScreen(Quarter quarter, Player player) {
        Quarters plugin = Quarters.getInstance();

        addComponent("header", buildHeader(QuartersMessaging.escape(quarter.getName())));

        addComponent(player, "owner", PATH + "owner", plugin,
                QuartersMessaging.citizenLink(player, quarter.getOwner()),
                quarter.getType().getCommonName());

        addComponent(player, "settlement", PATH + "settlement", plugin,
                quarter.getSettlement().getName(),
                quarter.getSettlement().getCleanName(),
                QuartersMessaging.get(player, quarter.isEmbassy() ? "general.yes" : "general.no"));

        addComponent(player, "price", PATH + "price", plugin, getPrice(quarter, player));

        addComponent(player, "size", PATH + "size", plugin,
                quarter.getCuboids().size(),
                quarter.getVolume());

        addComponent(player, "history", PATH + "history", plugin,
                QuartersMessaging.citizenLink(player, quarter.getCreator()),
                formatDate(player, quarter.getRegistered()),
                formatDate(player, quarter.getClaimedAt()));

        Color colour = quarter.getColour();
        addComponent(player, "appearance", PATH + "appearance", plugin,
                QuartersMessaging.hexColour(colour),
                colour.getRed(),
                colour.getGreen(),
                colour.getBlue(),
                getAnchor(quarter.getAnchor(), player),
                quarter.getParticleSize() != null ? quarter.getParticleSize() : ConfigManager.getDefaultParticleSize());

        addComponent(player, "trusted", PATH + "trusted", plugin, getTrusted(quarter, player));

        QuarterPermissions permissions = quarter.getPermissions();
        addComponent(player, "perm1", PATH + "perm-1", plugin,
                LocationMembership.toInfoScreenString(permissions.getBreakPermissions()),
                LocationMembership.toInfoScreenString(permissions.getPlacePermissions()),
                LocationMembership.toInfoScreenString(permissions.getContainerPermissions()));
        addComponent(player, "perm2", PATH + "perm-2", plugin,
                LocationMembership.toInfoScreenString(permissions.getSwitchPermissions()),
                LocationMembership.toInfoScreenString(permissions.getBlockUsePermissions()),
                LocationMembership.toInfoScreenString(permissions.getInteractPermissions()));
    }

    private String getPrice(Quarter quarter, Player player) {
        Double price = quarter.getPrice();
        if (price == null) return QuartersMessaging.get(player, PATH + "not-for-sale");

        String formatted = price == 0 ? QuartersMessaging.get(player, PATH + "free") : UnitedLandsEconomyManager.instance().format(price);
        return QuartersMessaging.get(player, PATH + "claimable", formatted, quarter.getUUID());
    }

    private String getAnchor(Location anchor, Player player) {
        if (anchor == null) return QuartersMessaging.get(player, PATH + "anchor-none");

        return QuartersMessaging.get(player, PATH + "anchor-set",
                anchor.getBlockX(),
                anchor.getBlockY(),
                anchor.getBlockZ(),
                QuartersMessaging.location(player, anchor));
    }

    private String getTrusted(Quarter quarter, Player player) {
        List<Citizen> trusted = quarter.getTrustedCitizens();
        if (trusted.isEmpty()) return QuartersMessaging.get(player, "general.none");

        List<String> names = new ArrayList<>();
        for (Citizen citizen : trusted) {
            if (citizen != null) names.add(QuartersMessaging.citizenLink(player, citizen.getName()));
        }

        return String.join(QuartersMessaging.get(player, PATH + "trusted-separator"), names);
    }

    private String formatDate(Player player, Long timestamp) {
        if (timestamp == null) return QuartersMessaging.get(player, "general.none");
        return new SimpleDateFormat("yyyy-MM-dd").format(new Date(timestamp));
    }
}
