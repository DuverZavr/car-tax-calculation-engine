package nl.cartax.domain;

public enum FuelType {
    PETROL("petrol"),
    DIESEL("diesel"),
    ELECTRIC("electric");

    private final String dbValue;

    FuelType(String dbValue) {
        this.dbValue = dbValue;
    }

    public String dbValue() {
        return dbValue;
    }

    public static FuelType fromDb(String value) {
        if (value == null) return null;
        for (FuelType f : values()) {
            if (f.dbValue.equalsIgnoreCase(value)) return f;
        }
        throw new IllegalArgumentException("Unknown fuel type: " + value);
    }
}
