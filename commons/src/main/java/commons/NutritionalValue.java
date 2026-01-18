package commons;

import jakarta.persistence.Embeddable;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonIgnore;


/**
 * This class represents the nutritional value of an ingredient per 100 grams
 * provides all the fat/protein/carbohydrate values and the calories per 100 grams
 */
// Embed basically means do not create a separate table in SQL for this class
@Embeddable
public class NutritionalValue {

    private double fat;
    private double protein;
    private double carbohydrates;

    /**
     * this needs to exist for the embed to work
     */
    public NutritionalValue() {
    }

    /**
     * Constructs an object with the fat/protein/carbohydrate amounts inputted
     */
    public NutritionalValue(double fat, double protein, double carbohydrates) {
        this.fat = fat;
        this.protein = protein;
        this.carbohydrates = carbohydrates;
    }


    public double getFat() {
        return fat;
    }

    public void setFat(double fat) {
        this.fat = fat;
    }

    public double getProtein() {
        return protein;
    }

    public void setProtein(double protein) {
        this.protein = protein;
    }

    public double getCarbohydrates() {
        return carbohydrates;
    }

    public void setCarbohydrates(double carbohydrates) {
        this.carbohydrates = carbohydrates;
    }

    /**
     * Gives the amount of calories per 100 grams
     */
    @JsonIgnore
    public double getKcal() {
        return fat * 9 + protein * 4 + carbohydrates * 4;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NutritionalValue)) return false;
        NutritionalValue that = (NutritionalValue) o;
        return Double.compare(that.fat, fat) == 0 &&
                Double.compare(that.protein, protein) == 0 &&
                Double.compare(that.carbohydrates, carbohydrates) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fat, protein, carbohydrates);
    }
    @Override
    public String toString() {
        return "fat: " + fat + "g, " + "protein: " + protein + "g, "
                + "carbohydrates: " + carbohydrates + "g, " + "Kcal/100g: " + getKcal();
    }
}
