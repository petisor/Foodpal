package commons;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class Recipe {
    private int id;
    private String name;
    private PreparationSteps preparationSteps;
    private List<RecipeIngredient> ingredients;
    private boolean favorite;

    public Recipe(int id, List<RecipeIngredient> ingredients, String name, PreparationSteps preparationSteps) {
        this.id = id;
        this.ingredients = ingredients;
        this.name = name;
        this.preparationSteps = preparationSteps;
        this.favorite = false;
    }

    public int getId() {
        return id;
    }

    public List<RecipeIngredient> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<RecipeIngredient> ingredients) {
        this.ingredients = ingredients;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public PreparationSteps getPreparationSteps() {
        return preparationSteps;
    }

    public void setPreparationSteps(PreparationSteps preparationSteps) {
        this.preparationSteps = preparationSteps;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Recipe recipe = (Recipe) o;
        return id == recipe.id && favorite == recipe.favorite
                && Objects.equals(name, recipe.name)
                && Objects.equals(preparationSteps, recipe.preparationSteps)
                && Objects.equals(ingredients, recipe.ingredients);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, preparationSteps, ingredients, favorite);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Recipe: ").append(name).append("\n");
        sb.append("Favorite: ").append(favorite ? "Yes" : "No").append("\n\n");

        sb.append("Ingredients:\n");
        for (RecipeIngredient ingredient : ingredients) {
            sb.append(" - ").append(ingredient.toString()).append("\n");
        }

        sb.append("\nPreparation Steps:\n");
        List<String> steps = preparationSteps.getSteps();
        for (int i = 0; i < steps.size(); i++) {
            sb.append((i + 1)).append(". ").append(steps.get(i)).append("\n");
        }

        return sb.toString();
    }
    //method to createandsave a file to downloads folder on your pc
    public void saveToDownloads() {
        // Get the user's Desktop path using getProperty
        String userHome = System.getProperty("user.home");
        String safeName = name.replaceAll("[^a-zA-Z0-9\\-_ ]", "_");
        String filePath = userHome + "/Downloads/" + safeName + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(this.toString());
            System.out.println("Recipe saved to Downloads: " + filePath);
        } catch (IOException e) {
            System.err.println("Error writing recipe to file: " + e.getMessage());
        }
    }
}
