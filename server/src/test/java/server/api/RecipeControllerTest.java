package server.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import commons.Ingredient;
import commons.PreparationStep;
import commons.Recipe;
import commons.Unit;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import server.config.WebSocketHandler;
import server.database.RecipeRepository;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecipeController.class)
class RecipeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecipeRepository db;

    @MockitoBean
    private WebSocketHandler webSocketHandler;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void addRecipe_success() throws Exception {
        Recipe recipe = new Recipe("Pizza");

        Mockito.when(db.save(Mockito.any(Recipe.class))).thenReturn(recipe);

        mockMvc.perform(post("/api/recipe/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(recipe)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Pizza")));
    }

    @Test
    void addRecipe_badRequest() throws Exception {
        Recipe invalid = new Recipe(null);

        mockMvc.perform(post("/api/recipe/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllRecipes() throws Exception {
        Mockito.when(db.findAll()).thenReturn(List.of(
                new Recipe("Pizza"),
                new Recipe("Cake")
        ));

        mockMvc.perform(get("/api/recipe/view_all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is("Pizza")))
                .andExpect(jsonPath("$[1].title", is("Cake")));
    }

    @Test
    void updateRecipe_success() throws Exception {
        // Existing recipe in DB
        Recipe existing = new Recipe("Old");
        existing.setId(1);
        existing.addIngredient(new Ingredient(), 1.0, Unit.Gram);
        existing.addStep(new PreparationStep("Old Step"));

        // Recipe sent in request
        Recipe updated = new Recipe("New");
        updated.setId(1);
        updated.addIngredient(new Ingredient(), 2.0, Unit.Gram);
        updated.addStep(new PreparationStep("New Step"));

        Mockito.when(db.findById(1L)).thenReturn(Optional.of(existing));
        Mockito.when(db.save(Mockito.any(Recipe.class))).thenReturn(updated);

        mockMvc.perform(put("/api/recipe/edit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("New")));
    }

    @Test
    void updateRecipe_notFound() throws Exception {
        Recipe recipe = new Recipe("DoesNotExist");
        recipe.setId(999);
        recipe.addStep(new PreparationStep("Step"));

        Mockito.when(db.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/recipe/edit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(recipe)))
                .andExpect(status().isNotFound());
    }


    @Test
    void deleteRecipe_success() throws Exception {
        long id = 1L;
        Recipe recipe = new Recipe("ToDelete");
        recipe.setId(id);

        Mockito.when(db.findById(id)).thenReturn(Optional.of(recipe));

        mockMvc.perform(delete("/api/recipe/{id}", id))
                .andExpect(status().isOk());

        Mockito.verify(db).deleteById(id);
    }


    @Test
    void deleteRecipe_notFound() throws Exception {
        Mockito.when(db.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/recipe/{id}", 1L))
                .andExpect(status().isNotFound());
    }

    @Test
    void cloneRecipe_success() throws Exception {
        long id = 1L;
        Recipe original = new Recipe("Original");
        original.setId(id);
        original.addIngredient(new Ingredient(), 100, Unit.Gram);
        original.addStep(new PreparationStep("Step 1"));

        Recipe clone = new Recipe("Clone");
        clone.setId(2L);

        Mockito.when(db.findById(id)).thenReturn(Optional.of(original));
        Mockito.when(db.save(Mockito.any(Recipe.class))).thenReturn(clone);

        mockMvc.perform(post("/api/recipe/clone/{id}", id)
                        .param("newTitle", "Clone")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Clone")));
    }
}
