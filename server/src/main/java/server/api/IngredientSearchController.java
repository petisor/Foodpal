package server.api;

import commons.Ingredient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import server.database.IngredientRepository;

import java.util.*;

/**
 * Separate controller for searching ingredients
 */
@RestController
@RequestMapping("/api/search/ingredients")
public class IngredientSearchController {

    private final IngredientRepository repo;

    public IngredientSearchController(IngredientRepository repo) {
        this.repo = repo;
    }

    /**
     * Searches ingredients by multiple words in the ingredient name
     * Case insensitive and all the words must appear in the name
     */
    @GetMapping(path = {"", "/"})
    public List<Ingredient> search(@RequestParam(name = "q", required = false) String q) {
        if (q == null || q.trim().isEmpty()) {
            return repo.findAll();
        }

        String[] words = q.toLowerCase().trim().split("\\s+");
        List<Ingredient> allIngredients = repo.findAll();
        List<Ingredient> results = new ArrayList<>();

        for (Ingredient ingredient : allIngredients) {
            if (ingredient == null) {
                continue;
            }
            if (matchesIngredient(ingredient, words)) {
                results.add(ingredient);
            }
        }

        return results;
    }

    private boolean matchesIngredient(Ingredient ingredient, String[] words) {
        String name = ingredient.getName() == null ? "" : ingredient.getName().toLowerCase();

        for (String word : words) {
            if (word == null || word.isBlank()) {
                continue;
            }
            if (!name.contains(word)) {
                return false;
            }
        }

        return true;
    }
}
