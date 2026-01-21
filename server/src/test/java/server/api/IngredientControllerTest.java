package server.api;

import commons.Ingredient;
import commons.NutritionalValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import server.database.IngredientRepository;
import server.database.RecipeRepository;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class IngredientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private IngredientRepository ingredientRepo;

    @Autowired
    private RecipeRepository recipeRepo;

    @BeforeEach
    void setup() {
        // Clear ingredients and recipes to make tests independent
        recipeRepo.deleteAll();
        ingredientRepo.deleteAll();
    }

    @Test
    void testGetAllIngredients() throws Exception {
        Ingredient i1 = new Ingredient("Apple", new NutritionalValue(0, 0, 14));
        Ingredient i2 = new Ingredient("Egg", new NutritionalValue(10, 12, 1));
        ingredientRepo.save(i1);
        ingredientRepo.save(i2);

        mockMvc.perform(get("/api/ingredients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("Apple")))
                .andExpect(jsonPath("$[1].name", is("Egg")));
    }

    @Test
    void testAddIngredient() throws Exception {
        String json = "{"
                + "\"name\": \"Butter\","
                + "\"nutritionalValue\": {"
                + "  \"fat\": 81.0,"
                + "  \"protein\": 1.0,"
                + "  \"carbohydrates\": 0.0"
                + "}"
                + "}";

        mockMvc.perform(post("/api/ingredients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Butter")))
                .andExpect(jsonPath("$.nutritionalValue.fat", is(81.0)))
                .andExpect(jsonPath("$.nutritionalValue.protein", is(1.0)))
                .andExpect(jsonPath("$.nutritionalValue.carbohydrates", is(0.0)));
    }

    @Test
    void testAddInvalidIngredient() throws Exception {
        String json = "{"
                + "\"name\": \"\","
                + "\"nutritionalValue\": { \"fat\": 0, \"protein\": 0, \"carbohydrates\": 0 }"
                + "}";

        mockMvc.perform(post("/api/ingredients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDeleteSuccess() throws Exception {
        Ingredient i = new Ingredient("Bread", new NutritionalValue(1, 9, 49));
        Ingredient saved = ingredientRepo.save(i);

        mockMvc.perform(delete("/api/ingredients/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("Successfully deleted"));

        mockMvc.perform(get("/api/ingredients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void testDeleteNotFound() throws Exception {
        mockMvc.perform(delete("/api/ingredients/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateIngredient() throws Exception {
        Ingredient i = new Ingredient("Milk", new NutritionalValue(3, 3, 5));
        Ingredient saved = ingredientRepo.save(i);

        String updateJson = "{"
                + "\"name\": \"Almond Milk\","
                + "\"nutritionalValue\": {\"fat\": 2.5, \"protein\": 1.0, \"carbohydrates\": 6.0}"
                + "}";

        mockMvc.perform(put("/api/ingredients/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Almond Milk")))
                .andExpect(jsonPath("$.nutritionalValue.fat", is(2.5)))
                .andExpect(jsonPath("$.nutritionalValue.protein", is(1.0)))
                .andExpect(jsonPath("$.nutritionalValue.carbohydrates", is(6.0)));
    }

    @Test
    void testUpdateIngredientNotFound() throws Exception {
        String updateJson = "{"
                + "\"name\": \"Nonexistent\","
                + "\"nutritionalValue\": {\"fat\": 0, \"protein\": 0, \"carbohydrates\": 0}"
                + "}";

        mockMvc.perform(put("/api/ingredients/9999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetUsageCount() throws Exception {
        Ingredient i = new Ingredient("Cheese", new NutritionalValue(33, 25, 1));
        Ingredient saved = ingredientRepo.save(i);

        mockMvc.perform(get("/api/ingredients/" + saved.getId() + "/usage-count"))
                .andExpect(status().isOk())
                .andExpect(content().string("0")); // initially 0 usage
    }
}