package server.api;

import com.google.gson.JsonObject;
import commons.Ingredient;
import commons.Recipe;
import commons.RecipeIngredient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.config.WebSocketHandler;
import server.database.IngredientRepository;
import server.database.RecipeRepository;

import java.util.List;

@RestController
@RequestMapping("/api/ingredients")
public class IngredientController {

    private final IngredientRepository repo;
    private final RecipeRepository recipeDb;
    private final WebSocketHandler webSocketHandler;

    public IngredientController(IngredientRepository repo, RecipeRepository recipeDb, WebSocketHandler webSocketHandler) {
        this.repo = repo;
        this.recipeDb = recipeDb;
        this.webSocketHandler = webSocketHandler;
    }

    @GetMapping(path = {"", "/"})
    public List<Ingredient> getAll() {
        return repo.findAll();
    }

    @PostMapping(path = {"", "/"})
    public ResponseEntity<Ingredient> add(@RequestBody Ingredient ingredient) {
        if (ingredient.getName() == null || ingredient.getName().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        Ingredient saved = repo.save(ingredient);

        JsonObject payload = new JsonObject();
        payload.addProperty("event", "added");
        payload.addProperty("ingredientId", saved.getId());
        payload.addProperty("name", saved.getName());

        webSocketHandler.broadcastIngredients(payload);

        return ResponseEntity.ok(saved);
    }


    @PutMapping("/{id}")
    public ResponseEntity<Ingredient> update(
            @PathVariable long id,
            @RequestBody Ingredient ingredient) {

        return repo.findById(id).map(existing -> {

            existing.setName(ingredient.getName());
            existing.setNutritionalValue(ingredient.getNutritionalValue());

            Ingredient saved = repo.save(existing);

            // Propagate into all recipes that reference this ingredientId
            List<Recipe> affected = recipeDb.findAllByIngredientId(id);
            for (Recipe r : affected) {
                if (r.getIngredients() == null) continue;

                for (RecipeIngredient ri : r.getIngredients()) {
                    if (ri == null) continue;

                    if (ri.getIngredientId() != null && ri.getIngredientId() == id) {
                        ri.setIngredientName(saved.getName());
                        ri.setNutritionalValue(saved.getNutritionalValue());
                    }
                }
            }

            recipeDb.saveAll(affected);

            JsonObject payload = new JsonObject();
            payload.addProperty("event", "updated");
            payload.addProperty("ingredientId", id);
            payload.addProperty("name", saved.getName());

            webSocketHandler.broadcastIngredients(payload);
            webSocketHandler.broadcastRecipeList(new JsonObject()); // force recipe refresh too

            return ResponseEntity.ok(saved);

        }).orElseGet(() -> ResponseEntity.notFound().build());
    }



    @GetMapping("/{id}/usage-count")
    public ResponseEntity<Long> getUsageCount(@PathVariable("id") long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        long count = recipeDb.countRecipesUsingIngredient(id);
        return ResponseEntity.ok(count);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable("id") long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        // Remove ingredient from all recipes
        List<Recipe> affected = recipeDb.findAllByIngredientId(id);
        for (Recipe r : affected) {
            if (r.getIngredients() != null) {
                r.getIngredients().removeIf(ri -> ri != null && ri.getIngredientId() == id);
            }
        }
        recipeDb.saveAll(affected);

        // Delete ingredient
        repo.deleteById(id);

        // Broadcast both ingredient + recipe change
        JsonObject payload = new JsonObject();
        payload.addProperty("ingredientId", id);

        webSocketHandler.broadcastIngredients(payload);
        webSocketHandler.broadcastRecipeList(new JsonObject());

        return ResponseEntity.ok("Successfully deleted");
    }

    @DeleteMapping("/all")
    public ResponseEntity<String> deleteAllIngredients() {

        List<Recipe> recipes = recipeDb.findAll();
        for (Recipe r : recipes) {
            if (r.getIngredients() != null) {
                r.getIngredients().clear();
            }
        }
        recipeDb.saveAll(recipes);

        repo.deleteAll();

        webSocketHandler.broadcastIngredients(new JsonObject());
        webSocketHandler.broadcastRecipeList(new JsonObject());

        return ResponseEntity.ok("All ingredients deleted");
    }


}