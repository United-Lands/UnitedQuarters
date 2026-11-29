package org.unitedlands.quarters.api.manager;

import org.jetbrains.annotations.NotNull;
import org.unitedlands.quarters.object.base.MetadataManager;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.unitedlands.classes.Settlement;
import org.unitedlands.unitedlands.classes.metadata.StringMetaDataField;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import java.util.Base64;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class SettlementMetadataManager extends MetadataManager<Settlement> {

    private static SettlementMetadataManager instance;

    public static final String QUARTER_LIST_KEY = METADATA_PREFIX + "quarter_list";
    public static final String DEFAULT_SELL_PRICE_KEY = METADATA_PREFIX + "default_sell_price";
    public static final String SELL_ON_DELETE_KEY = METADATA_PREFIX + "sell_on_delete";

    private SettlementMetadataManager() {
    }

    public static SettlementMetadataManager getInstance() {
        if (instance == null)
            instance = new SettlementMetadataManager();
        return instance;
    }

    @Override
    protected void save(@NotNull Settlement settlement) {
        UnitedLandsDataManager.instance().saveSettlement(settlement, false);
    }

    public void setQuarterList(@NotNull Settlement settlement, List<Quarter> value) {
        setMetadataAsQuarterList(settlement, QUARTER_LIST_KEY, value);
    }

    public List<Quarter> getQuarterList(@NotNull Settlement settlement) {
        return getMetadataAsQuarterList(settlement, QUARTER_LIST_KEY);
    }

    public void setDefaultSellPrice(@NotNull Settlement settlement, Double value) {
        setMetadataAsDecimal(settlement, DEFAULT_SELL_PRICE_KEY, value);
    }

    public Double getDefaultSellPrice(@NotNull Settlement settlement) {
        return getMetadataAsDecimal(settlement, DEFAULT_SELL_PRICE_KEY, 0.0D);
    }

    public void setSellOnDelete(@NotNull Settlement settlement, boolean value) {
        setMetadataAsBoolean(settlement, SELL_ON_DELETE_KEY, value);
    }

    public Boolean getSellOnDelete(@NotNull Settlement settlement) {
        return getMetadataAsBoolean(settlement, SELL_ON_DELETE_KEY);
    }

    private void setMetadataAsQuarterList(@NotNull Settlement settlement, @NotNull String key, List<Quarter> value) {
        var matadataField = new StringMetaDataField(key);
        matadataField.setValue(serialize(value));
        settlement.addMetadata(matadataField);
        save(settlement);
    }

    private @NotNull List<Quarter> getMetadataAsQuarterList(@NotNull Settlement settlement, @NotNull String key) {
        StringMetaDataField metadataField = (StringMetaDataField) settlement.getMetadata(key);
        if (metadataField == null)
            return new CopyOnWriteArrayList<>();

        List<Quarter> quarters = deserialize(metadataField.getValue(), settlement);
        return quarters == null ? new CopyOnWriteArrayList<>() : quarters;
    }

    public String serialize(List<Quarter> quarters) {
        Gson gson = JSONManager.getInstance().getGson();
        JsonArray jsonArray = new JsonArray();

        for (Quarter quarter : quarters) {
            JsonElement element = gson.toJsonTree(quarter);
            jsonArray.add(element);
        }

        String json = gson.toJson(jsonArray);
        return Base64.getEncoder().encodeToString(json.getBytes());
    }

    public static List<Quarter> deserialize(String value, Settlement settlement) {
        if (value == null)
            return new CopyOnWriteArrayList<>();

        byte[] bytes = Base64.getDecoder().decode(value);
        String decoded = new String(bytes);

        Gson gson = JSONManager.getInstance().getGson();
        JsonArray jsonArray = gson.fromJson(decoded, JsonArray.class);

        List<Quarter> quarters = new CopyOnWriteArrayList<>();
        for (JsonElement element : jsonArray) {
            var elem = gson.fromJson(element, Quarter.class);
            elem.setSettlement(settlement);
            quarters.add(elem);
        }

        return quarters;
    }
}
