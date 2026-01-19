package commons;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.util.Objects;

/**
 * Global ingredient definition (per 100g)
 */
@Entity
@JsonIgnoreProperties(ignoreUnknown = true)
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String name;

    @Embedded
    private NutritionalValue nutritionalValue;


    public Ingredient() {}

    public Ingredient(String name, NutritionalValue nutritionalValue) {
        this.name = name;
        this.nutritionalValue = nutritionalValue;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public NutritionalValue getNutritionalValue() {
        return nutritionalValue;
    }

    public void setNutritionalValue(NutritionalValue nutritionalValue) {
        this.nutritionalValue = nutritionalValue;
    }


    /**
     * Returns kcal per 100g derived from the nutritional value.
     */
    public double getKcal() {
        return nutritionalValue == null ? 0 : nutritionalValue.getKcal();
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ingredient)) return false;
        Ingredient that = (Ingredient) o;
        return Objects.equals(name, that.name) &&
                Objects.equals(id, that.id) &&
                Objects.equals(nutritionalValue, that.nutritionalValue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, nutritionalValue);
    }


    @Override
    public String toString() {
        return "Ingredient{name='" + name + "', nutritionalValue=" + nutritionalValue + '}';
    }
}
