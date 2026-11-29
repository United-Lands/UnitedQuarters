package org.unitedlands.quarters.object.exception;

public class CommandMethodException extends RuntimeException {

    private final String key;
    private final Object[] values;

    public CommandMethodException(String key, Object... values) {
        super(key);
        this.key = key;
        this.values = values;
    }

    public String getKey() {
        return key;
    }

    public Object[] getValues() {
        return values;
    }
}
