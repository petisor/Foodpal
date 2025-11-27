package commons;

/**
 * Enumerates the measurement units for the ingredients
 */

public enum Unit {
    Gram("g"),
    Kilogram("kg"),
    Liter("l"),
    Milliliter("ml"),
    Tablespoon("tbsp"),
    Teaspoon("tsp"),
    Piece("pcs"),
    Pinch("pinch");
    private final String measurementUnit;

    Unit(String measurementUnit) {
        this.measurementUnit = measurementUnit;
    }

    public String getUnit() {
        return measurementUnit;
    }

    @Override
    public String toString() {
        return measurementUnit;
    }
}
