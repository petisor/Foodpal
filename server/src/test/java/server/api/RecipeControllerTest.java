package server.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import commons.Recipe;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import server.config.WebSocketHandler;
import org.springframework.test.web.servlet.MockMvc;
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
        Recipe recipe = new Recipe("Pizza", "Nice pizza", "me");

        Mockito.when(db.save(Mockito.any(Recipe.class)))
                .thenReturn(recipe);

        mockMvc.perform(post("/api/recipe/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(recipe)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Pizza")));
    }

    @Test
    void addRecipe_badRequest() throws Exception {
        Recipe invalid = new Recipe(null, null, null);

        mockMvc.perform(post("/api/recipe/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }


    @Test
    void getAllRecipes() throws Exception {
        Mockito.when(db.findAll()).thenReturn(List.of(
                new Recipe("Pizza", "Desc", "me"),
                new Recipe("Cake", "Desc", "me")
        ));

        mockMvc.perform(get("/api/recipe/view_all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }


    @Test
    void searchRecipes() throws Exception {
        Mockito.when(db.findAll()).thenReturn(List.of(
                new Recipe("Pizza", "Tomato pizza", "me"),
                new Recipe("Cake", "Chocolate cake", "me")
        ));

        mockMvc.perform(get("/api/recipe/search")
                        .param("search", "pizza"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title", is("Pizza")));
    }


    @Test
    void updateRecipe_success() throws Exception {
        Recipe existing = new Recipe("Old", "Old desc", "me");
        existing.setId(1);

        Recipe updated = new Recipe("New", "New desc", "me");
        updated.setId(1);

        Mockito.when(db.findById(1L)).thenReturn(Optional.of(existing));
        Mockito.when(db.save(Mockito.any(Recipe.class))).thenReturn(updated);

        mockMvc.perform(put("/api/recipe/edit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("New")));
    }


    @Test
    void deleteRecipe_success() throws Exception {
        Mockito.when(db.existsById(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/recipe/1/delete"))
                .andExpect(status().isOk());

        Mockito.verify(db).deleteById(1L);
    }

    @Test
    void deleteRecipe_notFound() throws Exception {
        Mockito.when(db.existsById(1L)).thenReturn(false);

        mockMvc.perform(delete("/api/recipe/1/delete"))
                .andExpect(status().isNotFound());
    }
}
