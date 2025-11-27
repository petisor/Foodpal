package commons;

/**
 * An ingredient with a name and nutritional value/100g
 */
public class Ingredient {

    private String name;
    private NutritionalValue nutritionalValue;

    /** Creates a new ingredient with a name and nutritional */
    public Ingredient(String name, NutritionalValue nutritionalValue) {
        this.name = name;
        this.nutritionalValue = nutritionalValue;
    }

    public String getName() {

        return this.name;
    }

    public NutritionalValue getNutritionalValue() {
        return this.nutritionalValue;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setNutritionalValue(NutritionalValue nutritionalValue) {
        this.nutritionalValue = nutritionalValue;
    }

    /** Returns kcal per 100g derived from the nutritional value. */
    public double getKcal() {
        if (nutritionalValue == null) {
            return 0;
        }
        return nutritionalValue.getKcal();
    }

    @Override
    public String toString() {
        return "Ingredient{" + "name: " + name + ", nutritionalValue: " + nutritionalValue + '}';
    }

}

