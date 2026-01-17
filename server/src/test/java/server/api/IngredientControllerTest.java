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
    private IngredientRepository repo;

    @BeforeEach
    public void setup() {
        repo.deleteAll();
    }

    @Test
    public void testGetAllIngredients() throws Exception {
        Ingredient i1 = new Ingredient("Apple", new NutritionalValue(0, 0, 14));
        Ingredient i2 = new Ingredient("Egg", new NutritionalValue(10, 12, 1));
        repo.save(i1);
        repo.save(i2);

        // Act & Assert
        mockMvc.perform(get("/api/ingredients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("Apple")))
                .andExpect(jsonPath("$[1].name", is("Egg")));
    }
    @Test
    public void testGetByIdSuccess() throws Exception {
        Ingredient i = new Ingredient("Milk", new NutritionalValue(3, 3, 5));
        Ingredient saved = repo.save(i);
        mockMvc.perform(get("/api/ingredients/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Milk")));
    }
    @Test
    public void testGetByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/ingredients/9999"))
                .andExpect(status().isBadRequest());
    }
    @Test
    public void testAddIngredient() throws Exception {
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
                .andExpect(jsonPath("$.nutritionalValue.fat", is(81.0)));
    }
    @Test
    public void testAddInvalidIngredient() throws Exception {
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
    public void testDeleteSuccess() throws Exception {
        Ingredient i = new Ingredient("Bread", new NutritionalValue(1, 9, 49));
        Ingredient saved = repo.save(i);
        mockMvc.perform(delete("/api/ingredients/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("Successfully deleted"));
        mockMvc.perform(get("/api/ingredients"))
                .andExpect(jsonPath("$", hasSize(0)));
    }
    @Test
    public void testDeleteNotFound() throws Exception {
        mockMvc.perform(delete("/api/ingredients/9999"))
                .andExpect(status().isNotFound());
    }
}