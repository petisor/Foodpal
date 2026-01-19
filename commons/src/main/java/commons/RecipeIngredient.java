package commons;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonIgnore;


@Embeddable
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecipeIngredient {


    private Long ingredientId;          // reference only
    private String ingredientName;      // cached snapshot

    @Embedded
    private NutritionalValue nutritionalValue; // cached snapshot

    private double amount;

    @Enumerated(EnumType.STRING)
    private Unit unit;


    public RecipeIngredient() {
        // required by JPA
    }

    public RecipeIngredient(double amount, Ingredient ingredient, Unit unit) {
        this.amount = amount;
        this.unit = unit;

        this.ingredientId = ingredient.getId();
        this.ingredientName = ingredient.getName();
        this.nutritionalValue = ingredient.getNutritionalValue();
    }


    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
    @JsonIgnore
    public Ingredient getIngredient() {
        Ingredient ingredient=new Ingredient(this.getIngredientName(),this.getNutritionalValue());
        if (this.ingredientId != null) {
            ingredient.setId(this.ingredientId);
        }
        return ingredient;
    }

    public Unit getUnit() {
        return unit;
    }
    public void setNutritionalValue(NutritionalValue nutritionalValue) {
        this.nutritionalValue = nutritionalValue;
    }

    public void setUnit(Unit unit) {
        this.unit = unit;
    }

    public Long getIngredientId() {
        return ingredientId;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public NutritionalValue getNutritionalValue() {
        return nutritionalValue;
    }
    public void setIngredientName(String ingredientName1)
    {
        this.ingredientName = ingredientName1;
    }



    public double getKcalPer100g() {
        return nutritionalValue == null ? 0 : nutritionalValue.getKcal();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RecipeIngredient)) return false;
        RecipeIngredient that = (RecipeIngredient) o;
        return amount == that.amount
                && Objects.equals(ingredientId, that.ingredientId)
                && unit == that.unit;
    }

    @Override
    public int hashCode() {
        return Objects.hash(ingredientId, amount, unit);
    }



    @Override
    public String toString() {
        return amount + " " + unit + " " + ingredientName +
                " (" + getKcalPer100g() + " kcal/100g)";
    }
}
