package commons;

import java.util.Objects;

public class RecipeIngredient {
    private Ingredient ingredient;
    private int amount;
    private Unit unit;

    public RecipeIngredient(int amount, Ingredient ingredient, Unit unit) {
        this.amount = amount;
        this.ingredient = ingredient;
        this.unit = unit;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public void setIngredient(Ingredient ingredient) {
        this.ingredient = ingredient;
    }

    public Unit getUnit() {
        return unit;
    }

    public void setUnit(Unit unit) {
        this.unit = unit;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RecipeIngredient that = (RecipeIngredient) o;
        return amount == that.amount && Objects.equals(ingredient, that.ingredient)
                && Objects.equals(unit, that.unit);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ingredient, amount, unit);
    }

    @Override
    public String toString() {
        String ingredientName = ingredient.getName();
        double kcal = ingredient.getKcal(); // kcal per 100g
        return amount + " " + unit + " " + ingredientName + " (" + kcal + " kcal/100g)";
    }
}
