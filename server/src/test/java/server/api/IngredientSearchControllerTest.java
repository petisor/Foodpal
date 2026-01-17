package server.api;

import commons.Ingredient;
import commons.NutritionalValue;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import server.database.IngredientRepository;

import java.util.*;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IngredientSearchController.class)

public class IngredientSearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IngredientRepository repo;

    @Test
    void searchNoQueryReturnsAll() throws Exception {
        Mockito.when(repo.findAll()).thenReturn(List.of(
                new Ingredient("Chickpeas", new NutritionalValue(0,0,0)),
                new Ingredient("Olive oil", new NutritionalValue(0,0,0))
        ));

        mockMvc.perform(get("/api/search/ingredients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void searchMatchesNameCaseInsensitive() throws Exception {
        Mockito.when(repo.findAll()).thenReturn(List.of(
                new Ingredient("Roasted Chickpea", new NutritionalValue(0,0,0)),
                new Ingredient("Olive oil", new NutritionalValue(0,0,0))
        ));

        mockMvc.perform(get("/api/search/ingredients")
                .param("q", "Roasted"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Roasted Chickpea")));
    }

    @Test
    void searchMultiTermRequiresAllWords() throws Exception {
        Mockito.when(repo.findAll()).thenReturn(List.of(
                new Ingredient("Roasted Chickpea", new NutritionalValue(0,0,0)),
                new Ingredient("Chickpea powder", new NutritionalValue(0,0,0)),
                new Ingredient("Roasted liver", new NutritionalValue(0,0,0))
        ));

        mockMvc.perform(get("/api/search/ingredients")
                .param("q", "roasted chickpea"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Roasted Chickpea")));
    }
}
