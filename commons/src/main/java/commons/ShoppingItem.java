package commons;

import java.util.Objects;

/**
 * Represents a single entry in a shopping list
 * Said entry contains an ingredient, amount and its measurement unit
 */

public class ShoppingItem {

    private Ingredient ingredient;
    private double amount;
    private Unit unit;
    private String Rname="";

    public ShoppingItem(Ingredient ingredient, double amount, Unit unit) {
        this.ingredient = ingredient;
        this.amount = amount;
        this.unit = unit;
    }
    public String getRName() {
        return Rname;
    }
    public void setRName(String name) {
        this.Rname = name;
    }
    public Ingredient getIngredient() {
        return ingredient;
    }

    public void setIngredient(Ingredient ingredient) {
        this.ingredient = ingredient;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Unit getUnit() {
        return unit;
    }

    public void setUnit(Unit unit) {
        this.unit = unit;
    }

    @Override
    public String toString() {
        if (unit == null) {
            return ingredient.getName() + " " + amount;
        }
        return ingredient.getName() + " " + amount + " " + unit.getDisplayUnit(amount);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ShoppingItem)) return false;
        ShoppingItem shoppingItem = (ShoppingItem) o;
        return Double.compare(shoppingItem.amount, amount) == 0 &&
                unit == shoppingItem.unit &&
                Objects.equals(ingredient, shoppingItem.ingredient);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ingredient, amount, unit);
    }
}
