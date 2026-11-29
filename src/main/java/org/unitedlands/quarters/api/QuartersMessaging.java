package org.unitedlands.quarters.api;

import net.kyori.adventure.audience.Audience;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.unitedlands.quarters.Quarters;
import org.unitedlands.quarters.api.manager.ConfigManager;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.classes.Settlement;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;
import org.unitedlands.utils.United;

import java.awt.Color;
import java.util.UUID;

public class QuartersMessaging {

    public static void send(@Nullable Audience target, @NotNull String key, Object... values) {
        United.messenger().send(target, key, Quarters.getInstance(), values);
    }

    public static String get(@Nullable Audience target, @NotNull String key, Object... values) {
        return United.messenger().get(target, key, Quarters.getInstance(), values);
    }

    public static String escape(@Nullable String input) {
        if (input == null) return "";
        return United.miniMessage().get().escapeTags(input);
    }

    public static String location(@Nullable Audience target, @NotNull Location location) {
        return get(target, "general.location", location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    public static String citizenLink(@Nullable Audience target, @Nullable String name) {
        if (name == null) return get(target, "general.none");
        return get(target, "general.citizen-link", name);
    }

    public static String citizenLink(@Nullable Audience target, @Nullable UUID uuid) {
        if (uuid == null) return citizenLink(target, (String) null);

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(uuid);
        String name = citizen != null ? citizen.getName() : Bukkit.getOfflinePlayer(uuid).getName();
        return citizenLink(target, name);
    }

    public static String hexColour(@NotNull Color colour) {
        return String.format("#%06X", colour.getRGB() & 0xFFFFFF);
    }

    public static void sendInfoMessage(@NotNull Player player, @Nullable Location location, @NotNull String key, Object... values) {
        sendRaw(player, withLocation(player, get(player, key, values), location));
    }

    public static void sendCommandFeedbackToSettlement(@NotNull Settlement settlement, @NotNull Player executingPlayer, @Nullable Location location, @NotNull String key, Object... values) {
        Object[] valuesWithExecutor = new Object[values.length + 1];
        valuesWithExecutor[0] = executingPlayer.getName();
        System.arraycopy(values, 0, valuesWithExecutor, 1, values.length);

        for (Citizen citizen : settlement.getCitizens()) {
            if (!citizen.getPlayer().isOnline()) continue;

            Player player = citizen.getPlayer().getPlayer();
            if (player == null || player.equals(executingPlayer)) continue;

            boolean hasCommandFeedbackPerm = player.hasPermission("quarters.landlord.receive_command_feedback_from_town_members");
            boolean hasMayorPerm = citizen.isMayor() && ConfigManager.doMayorsBypassCertainElevatedPerms();
            if (!hasCommandFeedbackPerm && !hasMayorPerm) continue;

            sendRaw(player, withLocation(player, get(player, key, valuesWithExecutor), location));
        }
    }

    private static String withLocation(Audience target, String message, @Nullable Location location) {
        if (location == null) return message;
        return message + get(target, "general.location-suffix", location(target, location));
    }

    public static void sendRaw(@Nullable Audience target, @NotNull String message) {
        United.messenger().sendRawWithPrefix(target, message, United.messenger().getUnitedPrefix(Quarters.getInstance()));
    }
}
