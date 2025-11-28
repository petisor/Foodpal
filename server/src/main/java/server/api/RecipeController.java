package server.api;

import commons.RecipeMock;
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
     * @param recipeMock the recipe
     * @return the server response
     */
    @PostMapping("/")
    public ResponseEntity<RecipeMock> addRecipe(@RequestBody RecipeMock recipeMock) {
        if(recipeMock.title==null || recipeMock.description==null || recipeMock.createdBy==null)
            return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(db.save(recipeMock));
    }

    /**
     * lists all the recipes
     * @return a list of recipe objects
     */
    @GetMapping("/view_all")
    public List<RecipeMock> getAllRecipes() {
        return db.findAll();
    }

    /**
     * returns recipes that are public
     * @return response entity
     */
    @GetMapping("/view_public")
    public ResponseEntity<List<RecipeMock>> getPublicRecipes() {
        List<RecipeMock> recipeMocks = db.getAllPublicRecipes();
        if(recipeMocks.isEmpty())
            return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(recipeMocks);
    }

    /**
     * returns recipes that are private
     * @return response entity
     */
    @GetMapping("/view_private")
    public ResponseEntity<List<RecipeMock>> getPrivateRecipes() {
        List<RecipeMock> recipeMocks = db.getAllPrivateRecipes();
        if(recipeMocks.isEmpty())
            return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(recipeMocks);
    }
}