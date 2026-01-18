package server.api;


import commons.PreparationStep;
import commons.Recipe;
import commons.RecipeIngredient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import server.database.RecipeRepository;

import java.util.*;

/**
 * Separate controller for searching recipes.
 */
@RestController
@RequestMapping("/api/search/recipes")
public class RecipeSearchController {

    private final RecipeRepository db;

    public RecipeSearchController(RecipeRepository db) {
        this.db = db;
    }

    /**
     * Search recipes by multiple words
     * Case insensitive, multi-term(all words must match somewhere)
     * It searches across the title, description, createdBy, ingredient names and preparation steps
     */
    @GetMapping(path = {"", "/"})
    public List<Recipe> search(@RequestParam(name = "q", required = false) String q) {
        if (q == null || q.trim().isEmpty()) {
            return db.findAll();
        }

        String[] words = q.toLowerCase().trim().split("\\s+");
        List<Recipe> allRecipes = db.findAll();
        List<Recipe> results = new ArrayList<>();

        for (Recipe recipe : allRecipes) {
            if (recipe == null) {
                continue;
            }

            if(matchesRecipe(recipe, words)) {
                results.add(recipe);
            }
        }

        return results;
    }

    private boolean matchesRecipe(Recipe recipe, String[] words) {
        String title = safeLower(recipe.getTitle());
        String description = safeLower(recipe.getDescription());
        String createdBy = safeLower(recipe.getCreatedBy());

        String ingredientsText = buildIngredientsText(recipe);
        String stepsText = buildStepsText(recipe);

        for (String word: words) {
            if (word == null || word.isBlank()) {
                continue;
            }

            boolean found = title.contains(word)
                    || description.contains(word)
                    || createdBy.contains(word)
                    || ingredientsText.contains(word)
                    || stepsText.contains(word);

            if(!found) {
                return false;
            }
        }

        return true;
    }

    private String buildIngredientsText(Recipe recipe) {
        StringBuilder sb = new StringBuilder();
        if (recipe.getIngredients() == null) {
            return "";
        }
        for(RecipeIngredient ing : recipe.getIngredients()) {
            if (ing != null && ing.getIngredientName() != null) {
                sb.append(ing.getIngredientName().toLowerCase()).append(" ");
            }
        }
        return sb.toString();
    }

    private String buildStepsText(Recipe recipe) {
        StringBuilder sb = new StringBuilder();
        if (recipe.getSteps() == null) {
            return"";
        }
        for (PreparationStep step : recipe.getSteps()) {
            if (step != null && step.getDescription() != null) {
                sb.append(step.getDescription().toLowerCase()).append(" ");
            }
        }
        return sb.toString();
    }

    private String safeLower(String s) {
        return s == null ? "" : s.toLowerCase();
    }
}
