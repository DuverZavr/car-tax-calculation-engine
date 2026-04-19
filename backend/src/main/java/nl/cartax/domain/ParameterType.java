package nl.cartax.domain;

public enum ParameterType {
    WEIGHT("weight"),
    CO2("co2");

    private final String dbValue;

    ParameterType(String dbValue) {
        this.dbValue = dbValue;
    }

    public String dbValue() {
        return dbValue;
    }
}
