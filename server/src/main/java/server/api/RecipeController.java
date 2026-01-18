package server.api;

import commons.PreparationStep;
import commons.Recipe;
import commons.RecipeIngredient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.RecipeRepository;
import server.config.WebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/recipe")
public class RecipeController {

    private final RecipeRepository db;
    @Autowired
    private WebSocketHandler webSocketHandler;
    /**
     * Constructor
     *
     * @param db the recipe repository
     */
    public RecipeController(RecipeRepository db) {
        this.db = db;
    }

    /**
     * Endpoint for adding a recipe to the database.
     *
     * @param recipe the recipe
     * @return the server response
     */
    @PostMapping("/")
    public ResponseEntity<Recipe> addRecipe(@RequestBody Recipe recipe) {
        if (recipe.getTitle() == null || recipe.getDescription() == null || recipe.getCreatedBy() == null)
            return ResponseEntity.badRequest().build();
        Recipe savedRecipe = db.save(recipe);

        // Send WebSocket notification to all clients
        webSocketHandler.broadcast("ADD:" + savedRecipe.getId() + ":" + savedRecipe.getTitle());
        System.out.println("WebSocket broadcast: Recipe added");

        return ResponseEntity.ok(savedRecipe);
    }

    /**
     * Lists all recipes.
     *
     * @return a list of recipe objects
     */
    @GetMapping("/view_all")
    public List<Recipe> getAllRecipes() {
        return db.findAll();
    }

    @PutMapping("/edit")
    public ResponseEntity<Recipe> updateRecipe(@RequestBody Recipe recipe) {
        Recipe existing = db.findById(recipe.getId())
                .orElseThrow(() -> new RuntimeException("Recipe not found"));

        existing.setTitle(recipe.getTitle());
        existing.setDescription(recipe.getDescription());
        existing.setCreatedBy(recipe.getCreatedBy());
        existing.setFavorite(recipe.isFavorite());

        if(recipe.getSteps()!=null){
            existing.getSteps().clear();
            existing.getSteps().addAll(recipe.getSteps());
        }

        for(PreparationStep s: existing.getSteps()){
            s.setRecipe(existing);
        }
        Recipe updated = db.save(existing);
        // Send WebSocket notification to all clients
        webSocketHandler.broadcast("UPDATE:" + updated.getId() + ":" + updated.getTitle());
        System.out.println("WebSocket broadcast: Recipe updated");

        return ResponseEntity.ok(updated);
    }

    /**
     * Search endpoint that filters recipes by title, description, ingredients, and preparation steps.
     */
    @GetMapping("/search")
    public List<Recipe> searchRecipes(@RequestParam String search) {
        // If search is empty, return all
        if (search == null || search.isEmpty()) {
            return db.findAll();
        }

        String[] words = search.toLowerCase().split(" ");
        List<Recipe> allRecipes = db.findAll();
        List<Recipe> results = new ArrayList<>();

        for (Recipe recipe : allRecipes) {
            String title = recipe.getTitle() == null ? "" : recipe.getTitle().toLowerCase();
            String description = recipe.getDescription() == null ? "" : recipe.getDescription().toLowerCase();

            // Combine all ingredients
            StringBuilder ingredientsBuilder = new StringBuilder();
            if (recipe.getIngredients() != null) {
                for (RecipeIngredient ing : recipe.getIngredients()) {
                    if (ing != null && ing.getIngredientName() != null) {
                        ingredientsBuilder.append(ing.getIngredientName().toLowerCase()).append(" ");
                    }
                }
            }
            String ingredientsText = ingredientsBuilder.toString();

            // Combine all preparation steps
            StringBuilder stepsBuilder = new StringBuilder();
            if (recipe.getSteps() != null) {
                for (PreparationStep step : recipe.getSteps()) {
                    if (step != null && step.getDescription() != null) {
                        stepsBuilder.append(step.getDescription().toLowerCase()).append(" ");
                    }
                }
            }
            String stepsText = stepsBuilder.toString();

            boolean match = true;
            for (String word : words) {
                if (!(title.contains(word) ||
                        description.contains(word) ||
                        ingredientsText.contains(word) ||
                        stepsText.contains(word))) {
                    match = false;
                    break;
                }
            }

            if (match) {
                results.add(recipe);
            }
        }

        return results;
    }

    @DeleteMapping("/{id}/delete")
    public ResponseEntity<Recipe> deleteRecipe(@PathVariable long id) {
        if (!db.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        // Get the recipe before deleting (to send title in notification)
        Recipe recipe = db.findById(id).orElse(null);

        db.deleteById(id);
        // Send WebSocket notification to all clients
        if (recipe != null) {
            webSocketHandler.broadcast("DELETE:" + id + ":" + recipe.getTitle());
            System.out.println("WebSocket broadcast: Recipe deleted");
        }
        return ResponseEntity.ok().build();
    }
}
