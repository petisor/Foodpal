package commons;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;
import java.util.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Locale;
import java.util.ResourceBundle;

@Entity
public class Recipe implements Serializable {

    public enum MealType {
        BREAKFAST, LUNCH, DINNER, SNACK, ANY
    }

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    private MealType mealType = MealType.ANY;
    //added this to enforce unique titles in the databse
    @Column(unique = true)
    private String title;

    // Server no longer persists favorites or receives them as boolean
    @Transient
    @com.fasterxml.jackson.annotation.JsonIgnore
    private boolean favorite;

    private String language;

    @Transient
    private double scaleFactor = 1.0;


    private int servings = 1;


    @ElementCollection
    @CollectionTable(
            name = "recipe_ingredients",
            joinColumns = @JoinColumn(name = "recipe_id")
    )
    private List<RecipeIngredient> ingredients = new ArrayList<>();


    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PreparationStep> steps = new ArrayList<>();

    @JsonIgnoreProperties(ignoreUnknown = true)
    public Recipe() {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public Recipe(String title) {
        this.title = title;
        this.favorite = false;
        this.language = "en";
    }


    public long getId() { return id; }

    public String getTitle() { return title; }

    public void setTitle(String title) { this.title = title; }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public boolean isFavorite() { return favorite; }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    public MealType getMealType() {
        return mealType == null ? MealType.ANY : mealType;
    }

    public void setMealType(MealType mealType) {
        this.mealType = mealType;
    }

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
            if (ri == null || ri.getUnit() == null) continue;

            if(ri.getUnit().isInformal()) continue;

            NutritionalValue nv = ri.getNutritionalValue();
            if (nv == null) continue;

            double grams = ri.getUnit().toGrams(ri.getAmount());
            if(Double.isNaN(grams)) continue;


            grams *= scaleFactor;
            double portion = grams / 100.0;

            fat += nv.getFat() * portion;
            protein += nv.getProtein() * portion;
            carbs += nv.getCarbohydrates() * portion;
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
    }


    public boolean saveToDownloads() {
        String userHome = System.getProperty("user.home");
        String safeName = (title == null ? "recipe" : title.replaceAll("[^a-zA-Z0-9\\-_ ]", "_"));
        String downloadsDir = userHome + "/Downloads";

        try {
            // Ensure folder exists
            java.nio.file.Files.createDirectories(java.nio.file.Paths.get(downloadsDir));

            String filePath = downloadsDir + "/" + safeName + ".txt";

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
                writer.write(this.toString());
            }

            return true;
        } catch (IOException e) {
            System.err.println("Error writing recipe to file: " + e.getMessage());
            return false;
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

    // the amount of time I spent to find the bug HERE like THIS is crazy
    public void setIngredients(List<RecipeIngredient> ingredients) {
        this.ingredients.clear();
        if (ingredients != null) {
            this.ingredients.addAll(ingredients);
        }
    }

    @JsonIgnore
    public double getTotalFormalGrams() {
        double total = 0;

        for (RecipeIngredient ri : ingredients) {
            if (ri == null || ri.getUnit() == null) continue;
            if (ri.getUnit().isInformal()) continue;

            double grams = ri.getUnit().toGrams(ri.getAmount());
            if(Double.isNaN(grams)) continue;

            total += grams;
        }
        return total;
    }

    @JsonIgnore
    public double getScaledServingSizeGrams() {
        if (servings <= 0) return 0;
        return (getTotalFormalGrams() * scaleFactor) / servings;
    }

    @JsonIgnore
    public double getKcalPer100gEstimate() {
        double totalGrams = getTotalFormalGrams();
        if (totalGrams <= 0) return 0;

        double totalKcal = 0;

        for (RecipeIngredient ri : ingredients) {
            if (ri == null || ri.getUnit() == null) continue;
            if (ri.getUnit().isInformal()) continue;

            NutritionalValue nv = ri.getNutritionalValue();
            if (nv == null) continue;

            double grams = ri.getUnit().toGrams(ri.getAmount());
            if (Double.isNaN(grams)) continue;

            totalKcal += (grams / 100) * nv.getKcal();
        }

        return (totalKcal / totalGrams) * 100;
    }

    @Override
    public String toString() {
        ResourceBundle bundle = null;
        try {
            bundle = ResourceBundle.getBundle("client.messages", Locale.getDefault());
        } catch (Exception ignored) {
            // fallback to English defaults below
        }

        String tTitle = (bundle != null && bundle.containsKey("file.recipe.title")) ? bundle.getString("file.recipe.title") : "Title";
        String tLanguage = (bundle != null && bundle.containsKey("file.recipe.language")) ? bundle.getString("file.recipe.language") : "Language";
        String tIngredients = (bundle != null && bundle.containsKey("file.recipe.ingredients")) ? bundle.getString("file.recipe.ingredients") : "Ingredients";
        String tNoIngredients = (bundle != null && bundle.containsKey("file.recipe.no_ingredients")) ? bundle.getString("file.recipe.no_ingredients") : "(No ingredients)";
        String tSteps = (bundle != null && bundle.containsKey("file.recipe.steps")) ? bundle.getString("file.recipe.steps") : "Preparation steps";
        String tNoSteps = (bundle != null && bundle.containsKey("file.recipe.no_steps")) ? bundle.getString("file.recipe.no_steps") : "(No preparation steps)";

        StringBuilder sb = new StringBuilder();

        sb.append(tTitle).append(": ").append(title == null ? "" : title).append("\n");

        if (language != null) {
            // Try to display translated language name using your existing language.* keys
            String code = language.trim().toLowerCase();
            String langKey = switch (code) {
                case "en", "english" -> "language.english";
                case "nl", "dutch" -> "language.dutch";
                case "ro", "romanian" -> "language.romanian";
                case "de", "german" -> "language.german";
                case "es", "spanish" -> "language.spanish";
                default -> null;
            };

            String langLabel = language;
            if (bundle != null && langKey != null && bundle.containsKey(langKey)) {
                langLabel = bundle.getString(langKey);
            }

            sb.append(tLanguage).append(": ").append(langLabel).append("\n");
        }

        sb.append("\n").append(tIngredients).append(":\n");
        if (ingredients == null || ingredients.isEmpty()) {
            sb.append(tNoIngredients).append("\n");
        } else {
            for (RecipeIngredient ri : ingredients) {
                if (ri == null || ri.getIngredient() == null) continue;

                String unitText = (ri.getUnit() == null) ? "" : ri.getUnit().toString();
                if (bundle != null && ri.getUnit() != null) {
                    String key = "unit." + ri.getUnit().name().toLowerCase();
                    if (bundle.containsKey(key)) unitText = bundle.getString(key);
                }

                sb.append("- ")
                        .append(ri.getAmount())
                        .append(" ")
                        .append(unitText)
                        .append(" ")
                        .append(ri.getIngredient().getName())
                        .append("\n");
            }
        }

        sb.append("\n").append(tSteps).append(":\n");
        if (steps == null || steps.isEmpty()) {
            sb.append(tNoSteps).append("\n");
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
