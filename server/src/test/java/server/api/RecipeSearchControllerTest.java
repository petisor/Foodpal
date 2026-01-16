package server.api;

import commons.Ingredient;
import commons.NutritionalValue;
import commons.PreparationStep;
import commons.Recipe;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import server.database.RecipeRepository;

import java.util.*;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecipeSearchController.class)
public class RecipeSearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecipeRepository db;

    @Test
    void SearchNoQueryReturnsAll() throws Exception {
        Mockito.when(db.findAll()).thenReturn(List.of(
                new Recipe("Pizza", "Humus", "tester"),
                new Recipe("Cake", "Cheese cake", "tester")
        ));

        mockMvc.perform(get("/api/search/recipes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void searchMatchesTitle() throws Exception {
        Mockito.when(db.findAll()).thenReturn(List.of(
                new Recipe("Pizza", "Meat pizza", "tester"),
                new Recipe("Cake", "Carrot cake", "tester")
        ));

        mockMvc.perform(get("/api/search/recipes")
                .param("q", "pizza")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Pizza")));

    }

    @Test
    void searchMultiTermAndMatchesAcrossIngredientAndStep() throws Exception {
        Recipe hummus = new Recipe("Hummus", "Tasty Hummus", "lebanese tester");
        hummus.getIngredients().add(new Ingredient("Chickpeas", new NutritionalValue(0,0,0)));
        hummus.getSteps().add(new PreparationStep("Grind chickpeas"));

        Recipe salad = new Recipe("Chickpea Salad", "delicious salad", "lebanese tester");
        salad.getIngredients().add(new Ingredient("Chickpeas", new NutritionalValue(0,0,0)));
        salad.getSteps().add(new PreparationStep("mix it in the bowl"));

        Mockito.when(db.findAll()).thenReturn(List.of(hummus, salad));

        mockMvc.perform(get("/api/search/recipes")
                .param("q", "Chickpeas Grind"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Hummus")));
    }
}
