package commons;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
public class    PreparationStep {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;


    private String description;

    @ManyToOne
    @JoinColumn(name = "recipe_id")
    private Recipe recipe;

    public PreparationStep() {
    }

    public PreparationStep(String description) {
        this.description = description;
    }

    public long getId() {
        return id;
    }


    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
    @JsonIgnore
    public Recipe getRecipe() {
        return recipe;
    }

    public void setRecipe(Recipe recipe) {
        this.recipe = recipe;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PreparationStep)) return false;
        PreparationStep that = (PreparationStep) o;
        return description.equals(that.description);
    }

    @Override
    public int hashCode() {
        return 31 * description.hashCode();
    }

    @Override
    public String toString() {
        return description;
    }
}

