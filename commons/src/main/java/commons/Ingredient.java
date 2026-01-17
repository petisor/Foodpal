package commons;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;


/**
 * An ingredient with a name and nutritional value/100g
 */
// this time entity means do create a table named Ingredient in the database
@Entity
@JsonIgnoreProperties(ignoreUnknown = true)
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;
    private double amount;
    private Unit unit;

    @ManyToMany(mappedBy = "ingredients", fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<Recipe> recipes = new HashSet<>();


    private String name;

    // with the embed, this creates columns with nutritionalValue's attributes
    @Embedded
    private NutritionalValue nutritionalValue;

    /**
     * Creates a new ingredient with a name and nutritional
     */
    public Ingredient(String name, NutritionalValue nutritionalValue) {
        this.name = name;
        this.nutritionalValue = nutritionalValue;
    }

    public Ingredient() {
    }

    public void setUnit(Unit unit) {
        this.unit = unit;
    }
    public Unit getUnit()
    {
        return unit;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Set<Recipe> getRecipes() {
        return recipes;
    }

    public void setRecipes(Set<Recipe> recipes) {
        this.recipes = recipes;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public NutritionalValue getNutritionalValue() {
        return this.nutritionalValue;
    }

    public void setNutritionalValue(NutritionalValue nutritionalValue) {
        this.nutritionalValue = nutritionalValue;
    }

    /**
     * Returns kcal per 100g derived from the nutritional value.
     */
    public double getKcal() {
        if (nutritionalValue == null) {
            return 0;
        }
        return nutritionalValue.getKcal();
    }

    public NutritionalValue getScaledNutritionalValue(double scaleFactor) {
        if (nutritionalValue == null) {
            return new NutritionalValue(0,0,0);
        }
        return new NutritionalValue(
                nutritionalValue.getFat() * scaleFactor,
                nutritionalValue.getProtein() * scaleFactor,
                nutritionalValue.getCarbohydrates() * scaleFactor
        );
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Ingredient that = (Ingredient) o;
        return id == that.id && Objects.equals(name, that.name) &&
                nutritionalValue.equals(that.nutritionalValue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, nutritionalValue);
    }

    @Override
    public String toString() {
        return "Ingredient{" + "name: " + name + ", nutritionalValue: " + nutritionalValue + '}';
    }

}

