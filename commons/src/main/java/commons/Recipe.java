package commons;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.*;

@Entity
public class Recipe {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;private String title;
    private boolean favorite;
    private String createdBy;
    private String description;

    @Transient
    private double scaleFactor = 1.0;

    @Transient
    private int servings = 1;

    private String language;

    @ManyToMany
    @JoinTable(
            name = "recipe_ingredient",
            joinColumns = @JoinColumn(name = "recipe_id"),
            inverseJoinColumns = @JoinColumn(name = "ingredient_id")
    )
    private Set<Ingredient> ingredients = new HashSet<>();

    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PreparationStep> steps = new ArrayList<>();

    public Recipe() {
        // JAX-RS / Jackson needs this
    }

    public Recipe(String title, String description, String createdBy) {
        this.title = title;
        this.favorite = false;
        this.createdBy = createdBy;
        this.description = description;
        this.language="English"; //set the default for english
        this.favorite=false;
    }

    public double getScaleFactor() {
        return scaleFactor;
    }

    public void setScaleFactor(double scaleFactor) {
        if(scaleFactor > 0) {
            this.scaleFactor = scaleFactor;
        }
    }

    public int getServings() {
        return servings;
    }

    public void setServings(int servings) {
        if(servings > 0) {
            this.servings = servings;
        }
    }

    public long getId() { return id; }
    public void setId(long id) {
        this.id = id;
    }

    public String getLanguage(){
        return language;
    }
    public String setLanguage(String language){
        return this.language=language;
    }
    public void setIngredients(List<Ingredient> ingredients) {
        for(int i=0;i<ingredients.size();i++) {
            addIngredient(ingredients.get(i));
        }
    }

    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }


    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }


    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<Ingredient> getIngredients() {
        return ingredients;
    }

    public List<PreparationStep> getSteps() {
        return steps;
    }

    public void addIngredient(Ingredient ingredient) {
        ingredients.add(ingredient);
        ingredient.getRecipes().add(this);
    }


    public void removeIngredient(Ingredient ingredient) {
        ingredients.remove(ingredient);
        ingredient.setRecipes(null);
    }
    public void addStep(PreparationStep step){
        steps.add(step);
        step.setRecipe(this);
    }
    public void removeStep(PreparationStep step) {
        steps.remove(step);
        step.setRecipe(null);
    }
    @JsonIgnore
    public NutritionalValue getScaledNutritionalValue() {
        if(ingredients == null || ingredients.isEmpty()) {
            return new NutritionalValue(0,0,0);
        }

        double totalFat = 0;
        double totalProtein = 0;
        double totalCarbs = 0;

        for (Ingredient ing : ingredients) {
            if (ing == null || ing.getNutritionalValue() == null) continue;
            NutritionalValue nv = ing.getScaledNutritionalValue(scaleFactor);
            totalFat += nv.getFat();
            totalProtein += nv.getProtein();
            totalCarbs += nv.getCarbohydrates();
        }

        if (servings > 0) {
            totalFat /= servings;
            totalProtein /= servings;
            totalCarbs /= servings;
        }

        return new NutritionalValue(totalFat, totalProtein, totalCarbs);
    }

    public void resetScaling() {
        this.scaleFactor = 1.0;
        this.servings = 1;
    }

    public void saveToDownloads() {
        // Get the user's Desktop path using getProperty
        String userHome = System.getProperty("user.home");
        String safeName = title.replaceAll("[^a-zA-Z0-9\\-_ ]", "_");
        String filePath = userHome + "/Downloads/" + safeName + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(this.toString());
            System.out.println("Recipe saved to Downloads: " + filePath);
        } catch (IOException e) {
            System.err.println("Error writing recipe to file: " + e.getMessage());
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Recipe recipe = (Recipe) o;
        return id == recipe.id && favorite == recipe.favorite && Objects.equals(title, recipe.title) && Objects.equals(createdBy, recipe.createdBy) && Objects.equals(description, recipe.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, favorite, createdBy, description);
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
            for (Ingredient ing : ingredients) {
                if (ing == null) continue;
                String name = ing.getName() == null ? "" : ing.getName();
                sb.append("- ").append(name).append("\n");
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
