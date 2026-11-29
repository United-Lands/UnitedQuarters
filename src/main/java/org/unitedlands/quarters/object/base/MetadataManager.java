package org.unitedlands.quarters.object.base;


import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.unitedlands.unitedlands.classes.interfaces.MetadataHolder;
import org.unitedlands.unitedlands.classes.metadata.BooleanMetaDataField;
import org.unitedlands.unitedlands.classes.metadata.DoubleMetaDataField;
import org.unitedlands.unitedlands.classes.metadata.StringMetaDataField;

public abstract class MetadataManager<T extends MetadataHolder> {

    public static final String METADATA_PREFIX = "Quarters_";

    /**
     * Persists the holder after its metadata has been changed
     */
    protected abstract void save(@NotNull T holder);

    public void setMetadataAsBoolean(@NotNull T geopolObject, @NotNull String key, Boolean value) {
        BooleanMetaDataField bdf = new BooleanMetaDataField(key, value);
        geopolObject.addMetadata(bdf);
        save(geopolObject);
    }

    public boolean getMetadataAsBoolean(@NotNull T geopolObject, @NotNull String key) {
        BooleanMetaDataField bdf = (BooleanMetaDataField) geopolObject.getMetadata(key);
        if (bdf == null) return false;

        return bdf.getValue();
    }

    public boolean getMetadataAsBoolean(@NotNull T geopolObject, @NotNull String key, boolean def) {
        BooleanMetaDataField bdf = (BooleanMetaDataField) geopolObject.getMetadata(key);
        if (bdf == null) return def;

        return bdf.getValue();
    }

    public void setMetadataAsDecimal(@NotNull T geopolObject, @NotNull String key, Double value) {
        DoubleMetaDataField ddf = new DoubleMetaDataField(key, value);
        geopolObject.addMetadata(ddf);
        save(geopolObject);
    }

    public @Nullable Double getMetadataAsDecimal(@NotNull T geopolObject, @NotNull String key) {
        DoubleMetaDataField ddf = (DoubleMetaDataField) geopolObject.getMetadata(key);
        if (ddf == null) return null;

        return ddf.getValue();
    }

    public Double getMetadataAsDecimal(@NotNull T geopolObject, @NotNull String key, Double def) {
        DoubleMetaDataField ddf = (DoubleMetaDataField) geopolObject.getMetadata(key);
        if (ddf == null) return def;

        return ddf.getValue();
    }

    public void setMetadataAsString(@NotNull T geopolObject, @NotNull String key, String value) {
        StringMetaDataField sdf = new StringMetaDataField(key, value);
        geopolObject.addMetadata(sdf);
        save(geopolObject);
    }

    public @Nullable String getMetadataAsString(@NotNull T geopolObject, @NotNull String key) {
        StringMetaDataField sdf = (StringMetaDataField) geopolObject.getMetadata(key);
        if (sdf == null) return null;

        return sdf.getValue();
    }

    public String getMetadataAsString(@NotNull T geopolObject, @NotNull String key, String def) {
        StringMetaDataField sdf = (StringMetaDataField) geopolObject.getMetadata(key);
        if (sdf == null) return def;

        return sdf.getValue();
    }
}
