package server.api;

import commons.Recipe;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.RecipeRepository;

import java.util.ArrayList;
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
        /** test recipes to test search functionality, will be removed later*/
        db.save(new Recipe("Pizza", "tomato pizza",  "me"));
        db.save(new Recipe("Chocolate Cake", "chocolate dessert","me"));
        db.save(new Recipe("Pancake", "breakfast treat", "me"));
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

    @PutMapping("/edit")
    public ResponseEntity<Recipe> updateRecipe(@RequestBody Recipe recipe) {
        Recipe existing = db.findById(recipe.getId())
                .orElseThrow(() -> new RuntimeException("Recipe not found"));

        existing.setTitle(recipe.getTitle());
        existing.setDescription(recipe.getDescription());
        existing.setCreatedBy(recipe.getCreatedBy());
        existing.setFavorite(recipe.isFavorite());

        db.save(existing);
        return ResponseEntity.ok(existing);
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

    @GetMapping("/search")
    public List<Recipe> SearchRecipes(@RequestParam String search) {
        /**  Whilst the search bar is empty, all the recipes will be returned */
        if (search == null || search.isEmpty())
            return db.findAll();
        /** Formatting the search into separate words and lowercase */
        String lowerCaseSearch = search.toLowerCase();
        String[] words = lowerCaseSearch.split(" ");

        /** Creates a list with all recipes and a list to store the results in */
        List<Recipe> allRecipes = db.findAll();
        List<Recipe> results = new ArrayList<>();

        /** Goes through every recipe */
        for (Recipe recipe : allRecipes) {
            /* gets the recipe title **/
            String title = recipe.getTitle();
            if (title == null) {
                title = "";
            } else {
                title = title.toLowerCase();
            }
            /* gets the recipe description **/
            String description = recipe.getDescription();
            if (description == null) {
                description = "";
            } else {
                description = description.toLowerCase();
            }

            /**
             * This section is for getting the ingredient names from the recipe
             * it is hardcoded for now because I do not see a getIngredients method in the recipe class
             * This part should be replaced will be replaced with the proper method after recipe class has been fixed
             */
            String ingredientText = "";
            if (title.contains("cake")) {
                ingredientText = "flour sugar egg butter";
            } else if (title.contains("pizza")) {
                ingredientText = "flour tomato cheese";
            } else if (title.contains("pancake")) {
                ingredientText = "milk flour egg";
            }

            /** assumes all words match until proven otherwise */
            boolean wordMatch = true;

            /* goes through every word **/
            for (String word : words) {
                boolean foundInTitle = title.contains(word);
                boolean foundInDescription = description.contains(word);
                boolean foundInIngredients = ingredientText.contains(word);
                /**
                 * if the word was not found in either the title or the description then there is no match
                 */
                if (!foundInTitle && !foundInDescription && !foundInIngredients) {
                    wordMatch = false;
                }
            }
            /** Add recipe to results if the words match */
            if (wordMatch) {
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

        db.deleteById(id);
        return ResponseEntity.ok().build();
    }
}