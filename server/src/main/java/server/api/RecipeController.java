package server.api;

import commons.Ingredient;
import commons.PreparationStep;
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
            /* Gathers all ingredient names into a single searchable string */
            StringBuilder ingredientBuilder = new StringBuilder();
            if (recipe.getIngredients() != null) {
                for (Ingredient ingredient : recipe.getIngredients()) {
                    if (ingredient != null && ingredient.getName() != null) {
                        ingredientBuilder.append(ingredient.getName().toLowerCase()).append(" ");
                    }
                }
            }
            String ingredientText = ingredientBuilder.toString();
            StringBuilder stepBuilder = new StringBuilder();
            if (recipe.getSteps() != null) {
                for (PreparationStep step : recipe.getSteps()) {
                    if (step != null && step.getDescription() != null) {
                        stepBuilder.append(step.getDescription().toLowerCase()).append(" ");
                    }
                }
            }
            String stepText = stepBuilder.toString();



            /** assumes all words match until proven otherwise */
            boolean wordMatch = true;

            /* goes through every word **/
            for (String word : words) {
                boolean foundInTitle = title.contains(word);
                boolean foundInDescription = description.contains(word);
                boolean foundInIngredients = ingredientText.contains(word);
                boolean foundInSteps = stepText.contains(word);
                /**
                 * if the word was not found in either the title or the description then there is no match
                 */
                if (!foundInTitle && !foundInDescription && !foundInIngredients &&!foundInSteps) {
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