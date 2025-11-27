package commons;

/**
 * This class represents the nutritional value of an ingredient per 100 grams
 * provides all the fat/protein/carbohydrate values and the calories per 100 grams
 */
public class NutritionalValue {

    private double fat;
    private double protein;
    private double carbohydrates;

    /** Constructs an object with the fat/protein/carbohydrate amounts inputted */
    public NutritionalValue(double fat, double protein, double carbohydrates) {
        this.fat = fat;
        this.protein = protein;
        this.carbohydrates = carbohydrates;
    }

    public double getFat() {
        return fat;
    }
    public double getProtein() {
        return protein;
    }
    public double getCarbohydrates() {
        return carbohydrates;
    }

    public void setFat(double fat) {
        this.fat = fat;
    }
    public void setProtein(double protein) {
        this.protein = protein;
    }
    public void setCarbohydrates(double carbohydrates) {
        this.carbohydrates = carbohydrates;
    }

    /** Gives the amount of calories per 100 grams */
    public double getKcal() {
        return fat * 9 + protein * 4 + carbohydrates * 4;
    }

    @Override
    public String toString() {
        return "fat: " + fat + "g, " + "protein: " + protein + "g, "
        + "carbohydrates: " + carbohydrates + "g, "+ "Kcal/100g: " + getKcal();
    }
}
