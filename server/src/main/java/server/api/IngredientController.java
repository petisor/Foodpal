package server.api;

import com.google.gson.JsonObject;
import commons.Ingredient;
import commons.Recipe;
import commons.RecipeIngredient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import server.config.WebSocketHandler;
import server.database.IngredientRepository;
import server.database.RecipeRepository;

import java.util.List;

@RestController
@RequestMapping("/api/ingredients")
public class IngredientController {

    private final RecipeRepository recipeDb;
    private final IngredientRepository repo;
    
    @Autowired
    private WebSocketHandler webSocketHandler;




    public IngredientController(IngredientRepository repo, RecipeRepository recipeDb) {
        this.repo = repo;
        this.recipeDb = recipeDb;
    }

    /**
     * basic getAll
     *
     * @return the list of all ingredients
     */
    @GetMapping(path = {"", "/"})
    public List<Ingredient> getAll() {
        return repo.findAll();
    }

    /**
     * basic find by id method
     *
     * @param id is the id of an instance
     * @return a response whether it was able to find it or not, if found it also return the found instance
     */
    @GetMapping("/{id}")
    public ResponseEntity<Ingredient> getById(@PathVariable("id") long id) {
        if (id < 0 || !repo.existsById(id)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(repo.findById(id).get());
    }

    /**
     * tries to add an ingredients to the database, only adds if it is a valid ingredient
     *
     * @param ingredient is the ingredient instance
     * @return a response entity with either fail or success with the last saved ingredient
     */
    @PostMapping(path = {"", "/"})
    public ResponseEntity<Ingredient> add(@RequestBody Ingredient ingredient) {
        if (ingredient.getName() == null || ingredient.getName().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        Ingredient saved = repo.save(ingredient);

        //send websocket refresh method
        JsonObject message = new JsonObject();
        message.addProperty("type", "refresh");
        webSocketHandler.broadcastIngredients(message);

        return ResponseEntity.ok(saved);
    }

    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable("id") long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build(); // return 404 if it does not exist
        }
        List<Recipe> affected = recipeDb.findAllByIngredientId(id);
        for (Recipe r : affected) {
            if (r.getIngredients() == null) continue;

            r.getIngredients().removeIf(ri ->
                    ri != null && ri.getIngredientId() != null && ri.getIngredientId().equals(id)
            );
        }
        recipeDb.saveAll(affected);

        if (webSocketHandler != null) {
            for (Recipe r : affected) {
                webSocketHandler.broadcast("UPDATE:" + r.getId() + ":" + r.getTitle());
            }
        }

        repo.deleteById(id);

        //send websocket refresh method
        JsonObject message = new JsonObject();
        message.addProperty("type", "refresh");
        webSocketHandler.broadcastIngredients(message);

        return ResponseEntity.ok("Successfully deleted"); // found and deleted

    }

    @PutMapping("/{id}")
    public ResponseEntity<Ingredient> update(
            @PathVariable long id,
            @RequestBody Ingredient ingredient) {

        return repo.findById(id).map(existing -> {
            existing.setName(ingredient.getName());
            existing.setNutritionalValue(ingredient.getNutritionalValue());

            Ingredient saved = repo.save(existing);

            List<Recipe> affected = recipeDb.findAllByIngredientId(id);

            for (Recipe r : affected) {
                if (r.getIngredients() == null) continue;

                for (RecipeIngredient ri : r.getIngredients()) {
                    if (ri != null && ri.getIngredientId() != null && ri.getIngredientId().equals(id)) {
                        ri.setIngredientName(saved.getName());
                        ri.setNutritionalValue(saved.getNutritionalValue());
                    }
                }
            }

            recipeDb.saveAll(affected);

            // send websocket refresh method
            JsonObject message = new JsonObject();
            message.addProperty("type", "refresh");
            webSocketHandler.broadcastIngredients(message);


            if (webSocketHandler != null) {
                for (Recipe r : affected) {
                    webSocketHandler.broadcast("UPDATE:" + r.getId() + ":" + r.getTitle());
                }
            }

            return ResponseEntity.ok(saved);

        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/usage-count")
    public ResponseEntity<Long> getUsageCount(@PathVariable long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        long count = repo.countRecipesUsingIngredient(id);
        return ResponseEntity.ok(count);
    }

}