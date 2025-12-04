package server.api;

import commons.Recipe;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.RecipeRepository;

import java.util.List;

@RestController
@RequestMapping("/api/recipe")
public class RecipeController {

    private RecipeRepository db;

    /**
     * constructor
     * @param db the database
     */
    public RecipeController (RecipeRepository db ) {
        this.db = db;
    }

    /**
     * endpoint for adding a recipe to database
     * @param recipe the recipe
     * @return the server response
     */
    @PostMapping("/")
    public ResponseEntity<Recipe> addRecipe(@RequestBody Recipe recipe) {
        if(recipe.getTitle()==null || recipe.getDescription()==null || recipe.getCreatedBy()==null)
            return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(db.save(recipe));
    }

    /**
     * lists all the recipes
     * @return a list of recipe objects
     */
    @GetMapping("/view_all")
    public List<Recipe> getAllRecipes() {
        return db.findAll();
    }

    /**
     * returns recipes that are public
     * @return response entity
     */
    @GetMapping("/view_public")
    public ResponseEntity<List<Recipe>> getPublicRecipes() {
        List<Recipe> recipe = db.getAllPublicRecipes();
        if(recipe.isEmpty())
            return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(recipe);
    }

    /**
     * returns recipes that are private
     *
     * @return response entity
     */
    @GetMapping("/view_private")
    public ResponseEntity<List<Recipe>> getPrivateRecipes() {
        List<Recipe> recipe = db.getAllPrivateRecipes();
        if(recipe.isEmpty())
            return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(recipe);
    }
    @DeleteMapping("/{id}/delete")
    public ResponseEntity<Recipe> deleteRecipe(@PathVariable long id) {
        if (!db.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        db.deleteById(id);
        return ResponseEntity.ok().build();
    }
}