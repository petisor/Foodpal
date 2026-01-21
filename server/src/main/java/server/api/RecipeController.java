package server.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import commons.Ingredient;
import commons.PreparationStep;
import commons.Recipe;
import commons.RecipeIngredient;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.RecipeRepository;
import server.config.WebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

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
     * if the title is a duplicate it returns 409
     * @param recipe the recipe
     * @return the server response
     */
    @PostMapping("/")
    public ResponseEntity<Recipe> addRecipe(@RequestBody Recipe recipe) {
        if (recipe.getTitle() == null || recipe.getTitle().isEmpty())
            return ResponseEntity.badRequest().build();

        boolean exists = db.findAll().stream()
                .anyMatch(r -> r.getTitle().equalsIgnoreCase(recipe.getTitle()));
        if (exists) {
            return ResponseEntity.status(409).build();
        }

        Recipe savedRecipe = db.save(recipe);

        JsonObject message = new JsonObject();
        message.addProperty("type", "refresh");
        webSocketHandler.broadcastRecipeList(message);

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
        System.out.println("Incoming ingredients count = " +
                (recipe.getIngredients() == null ? "null" : recipe.getIngredients().size()));

        Optional<Recipe> maybeExisting = db.findById(recipe.getId());
        if (maybeExisting.isEmpty()) {
            return ResponseEntity.status(404).body(null);
        }

        Recipe existing = maybeExisting.get();
        existing.setTitle(recipe.getTitle());
        existing.setFavorite(recipe.isFavorite());
        existing.setLanguage(recipe.getLanguage());
        existing.setMealType(recipe.getMealType());
        existing.setServings(recipe.getServings());

        existing.getIngredients().clear();
        if (recipe.getIngredients() != null) {
            existing.getIngredients().addAll(recipe.getIngredients());
        }

        if (recipe.getSteps() != null) {
            existing.getSteps().clear();
            existing.getSteps().addAll(recipe.getSteps());
            for (PreparationStep s : existing.getSteps()) {
                s.setRecipe(existing);
            }
        }

        Recipe updated = db.save(existing);

        JsonObject message = new JsonObject();
        message.addProperty("type", "refresh");
        webSocketHandler.broadcastRecipeList(message);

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
            StringBuilder ingredientsBuilder = new StringBuilder();
            if (recipe.getIngredients() != null) {
                for (RecipeIngredient ing : recipe.getIngredients()) {
                    if (ing != null && ing.getIngredient().getName() != null) {
                        ingredientsBuilder.append(ing.getIngredient().getName().toLowerCase()).append(" ");
                    }
                }
            }
            String ingredientsText = ingredientsBuilder.toString();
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
    @GetMapping("/filter")
    public List<Recipe> filterRecipes(
            @RequestParam(required = false) String language,
            @RequestParam(required = false) Boolean favorite,
            @RequestParam(required = false) String mealType) { // pass as String

        Recipe.MealType type = null;
        if (mealType != null) {
            try {
                type = Recipe.MealType.valueOf(mealType.toUpperCase());
            } catch (IllegalArgumentException ignored) {
            }
        }
        Recipe.MealType finalType = type;
        return db.findAll().stream()
                .filter(r -> language == null || r.getLanguage().equals(language))
                .filter(r -> favorite == null || r.isFavorite() == favorite)
                .filter(r -> finalType == null || r.getMealType() == finalType)
                .toList();
    }



    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecipe(@PathVariable long id) {
        Optional<Recipe> maybeRecipe = db.findById(id);
        if (maybeRecipe.isEmpty()) return ResponseEntity.notFound().build();

        Recipe recipe = maybeRecipe.get();
        db.deleteById(id);

        JsonObject message = new JsonObject();
        message.addProperty("type", "recipes_deleted"); // used same type as deleteAll
        JsonArray deletedArray = new JsonArray();

        JsonObject obj = new JsonObject();
        obj.addProperty("id", recipe.getId());
        obj.addProperty("title", recipe.getTitle());
        deletedArray.add(obj);

        message.add("data", deletedArray);

        webSocketHandler.broadcastRecipeList(message);

        return ResponseEntity.ok().build();
    }


    @DeleteMapping("/delete_all")
    public ResponseEntity<Void> deleteAllRecipes() {
        List<Recipe> allRecipes = db.findAll();
        db.deleteAll();

        JsonObject message = new JsonObject();
        message.addProperty("type", "recipes_deleted"); // same type
        JsonArray deletedArray = new JsonArray();

        for (Recipe r : allRecipes) {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", r.getId());
            obj.addProperty("title", r.getTitle());
            deletedArray.add(obj);
        }

        message.add("data", deletedArray);

        webSocketHandler.broadcastRecipeList(message);

        return ResponseEntity.ok().build();
    }



    /**
     * Clones an existing recipe and saves it to the database.
     *
     * @param id       the ID of the recipe to clone
     * @param newTitle the title of the cloned recipe
     * @return the cloned recipe saved in the database
     */
    @PostMapping("/clone/{id}")
    public ResponseEntity<Recipe> cloneRecipe(@PathVariable long id, @RequestParam String newTitle) {
        Recipe original = db.findById(id).orElseThrow(() -> new RuntimeException("Recipe not found"));

        Recipe clone = new Recipe();
        clone.setTitle(newTitle);
        clone.setFavorite(original.isFavorite());
        clone.setLanguage(original.getLanguage());

        if (original.getIngredients() != null) {
            for (RecipeIngredient ri : original.getIngredients()) {
                if (ri == null) continue;

                Ingredient ing = new Ingredient();
                ing.setId(ri.getIngredientId());
                ing.setName(ri.getIngredientName());
                ing.setNutritionalValue(ri.getNutritionalValue());

                clone.addIngredient(ing, ri.getAmount(), ri.getUnit());
            }
        }

        if (original.getSteps() != null) {
            for (PreparationStep step : original.getSteps()) {
                if (step != null) {
                    PreparationStep newStep = new PreparationStep(step.getDescription());
                    clone.addStep(newStep);
                }
            }
        }

        Recipe savedClone = db.save(clone);

        JsonObject message = new JsonObject();
        message.addProperty("type", "refresh");
        webSocketHandler.broadcastRecipeList(message);

        return ResponseEntity.ok(savedClone);
    }

    @GetMapping("/exists/{title}")
    public ResponseEntity<Boolean> recipeTitleExists(@PathVariable String title) {
        boolean exists = db.findAll().stream()
                .anyMatch(r -> r.getTitle().equalsIgnoreCase(title));
        return ResponseEntity.ok(exists);
    }


}
