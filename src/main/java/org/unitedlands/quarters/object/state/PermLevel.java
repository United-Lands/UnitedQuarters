package org.unitedlands.quarters.object.state;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.unitedlands.unitedlands.classes.LocationMembership;

import java.util.List;

public enum PermLevel {
    RESIDENT(LocationMembership.SETTLEMENT_RESIDENT, "Resident", 's'),
    REGION(LocationMembership.REGION_RESIDENT, "Region", 'r'),
    COUNTRY(LocationMembership.COUNTRY_RESIDENT, "Country", 'c', "nation"),
    FOREIGNER(LocationMembership.FOREIGNER, "Foreigner", 'f', "outsider");

    private final int membership;
    private final String commonName;
    private final char symbol;
    private final List<String> aliases;

    PermLevel(int membership, String commonName, char symbol, String... aliases) {
        this.membership = membership;
        this.commonName = commonName;
        this.symbol = symbol;
        this.aliases = List.of(aliases);
    }

    public int getMembership() {
        return membership;
    }

    public String getCommonName() {
        return commonName;
    }

    public char getSymbol() {
        return symbol;
    }

    public String getLowerCase() {
        return name().toLowerCase();
    }

    public static @Nullable PermLevel fromArgument(@NotNull String argument) {
        String lowerCase = argument.toLowerCase();
        for (PermLevel level : values()) {
            if (level.getLowerCase().equals(lowerCase) || level.aliases.contains(lowerCase)) return level;
        }
        return null;
    }
}
