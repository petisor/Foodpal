package commons;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

@Entity
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    private String title;
    private boolean favorite;
    private String createdBy;
    private String description;
    private String language;

    @Transient
    private double scaleFactor = 1.0;

    @Transient
    private int servings = 1;


    @ElementCollection
    @CollectionTable(
            name = "recipe_ingredients",
            joinColumns = @JoinColumn(name = "recipe_id")
    )
    private List<RecipeIngredient> ingredients = new ArrayList<>();


    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PreparationStep> steps = new ArrayList<>();

    public Recipe() {}

    public Recipe(String title, String description, String createdBy) {
        this.title = title;
        this.favorite = false;
        this.createdBy = createdBy;
        this.description = description;
        this.language = "English";
    }


    public long getId() { return id; }

    public String getTitle() { return title; }

    public void setTitle(String title) { this.title = title; }

    public boolean isFavorite() { return favorite; }

    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    public String getCreatedBy() { return createdBy; }

    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getDescription() { return description; }

    public void setDescription(String description) { this.description = description; }

    public String getLanguage() { return language; }

    public String setLanguage(String language) {
        return this.language = language;
    }

    public double getScaleFactor() { return scaleFactor; }

    public void setScaleFactor(double scaleFactor) {
        if (scaleFactor > 0) this.scaleFactor = scaleFactor;
    }

    public int getServings() { return servings; }

    public void setServings(int servings) {
        if (servings > 0) this.servings = servings;
    }

    public void setId(long id) {
        this.id = id;
    }

    public List<RecipeIngredient> getIngredients() {
        return ingredients;
    }

    public void addIngredient(Ingredient ingredient, double amount, Unit unit) {
        ingredients.add(new RecipeIngredient(amount, ingredient, unit));
    }

    public void removeIngredient(RecipeIngredient ingredient) {
        ingredients.remove(ingredient);
    }


    public List<PreparationStep> getSteps() {
        return steps;
    }

    public void addStep(PreparationStep step) {
        steps.add(step);
        step.setRecipe(this);
    }

    public void removeStep(PreparationStep step) {
        steps.remove(step);
        step.setRecipe(null);
    }


    @JsonIgnore
    public NutritionalValue getScaledNutritionalValue() {
        if (ingredients.isEmpty()) {
            return new NutritionalValue(0, 0, 0);
        }

        double fat = 0;
        double protein = 0;
        double carbs = 0;

        for (RecipeIngredient ri : ingredients) {
            NutritionalValue nv = ri.getNutritionalValue();
            if (nv == null) continue;

            double factor = (ri.getAmount() / 100.0) * scaleFactor;

            fat += nv.getFat() * factor;
            protein += nv.getProtein() * factor;
            carbs += nv.getCarbohydrates() * factor;
        }

        if (servings > 0) {
            fat /= servings;
            protein /= servings;
            carbs /= servings;
        }

        return new NutritionalValue(fat, protein, carbs);
    }

    public void resetScaling() {
        this.scaleFactor = 1.0;
        this.servings = 1;
    }


    public void saveToDownloads() {
        String userHome = System.getProperty("user.home");
        String safeName = title.replaceAll("[^a-zA-Z0-9\\-_ ]", "_");
        String filePath = userHome + "/Downloads/" + safeName + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(this.toString());
        } catch (IOException e) {
            System.err.println("Error writing recipe to file: " + e.getMessage());
        }
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Recipe)) return false;
        Recipe recipe = (Recipe) o;
        return id == recipe.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public void setIngredients(List<Ingredient> flour) {
        for (Ingredient ingredient : flour) {
            RecipeIngredient r=new RecipeIngredient(1,ingredient,Unit.Gram);
        }//only for testing purpouses
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("Title: ").append(title == null ? "" : title).append("\n");
        sb.append("Created by: ").append(createdBy == null ? "" : createdBy).append("\n");
        sb.append("Description: ").append(description == null ? "" : description).append("\n");

        if (language != null) {
            sb.append("Language: ").append(language).append("\n");
        }

        sb.append("\nIngredients:\n");
        if (ingredients == null || ingredients.isEmpty()) {
            sb.append("(No ingredients)\n");
        } else {
            for (RecipeIngredient ri : ingredients) {
                if (ri == null || ri.getIngredient() == null) continue;
                sb.append("- ")
                  .append(ri.getAmount())
                  .append(" ")
                  .append(ri.getUnit())
                  .append(" ")
                  .append(ri.getIngredient().getName())
                  .append("\n");  
            }
        }

        sb.append("\nPreparation steps:\n");
        if (steps == null || steps.isEmpty()) {
            sb.append("(No preparation steps)\n");
        } else {
            int i = 1;
            for (PreparationStep step : steps) {
                if (step == null) continue;
                String desc = step.getDescription() == null ? "" : step.getDescription();
                sb.append(i).append(". ").append(desc).append("\n");
                i++;
            }
        }
        return sb.toString();
    }
}
