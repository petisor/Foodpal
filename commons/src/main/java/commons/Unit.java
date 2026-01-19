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

    public boolean isInformal() {
        return this == Piece || this == Pinch;
    }

    public double toGrams(double amount) {
        return switch(this) {
            case Gram -> amount;
            case Kilogram -> amount * 1000;
            case Milliliter -> amount;
            case Liter ->  amount * 1000;
            case Tablespoon -> amount * 15; // 1 tbsp arpox 15ml
            case Teaspoon -> amount * 5; // 1 tsp aprox. 5 ml
            case Piece, Pinch -> Double.NaN;
        };
    }
    @Override
    public String toString() {
        return measurementUnit;
    }
}
