package server.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import commons.PreparationStep;
import commons.Recipe;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import server.config.WebSocketHandler;
import server.database.PreparationStepRepository;
import server.database.RecipeRepository;

import java.util.Optional;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PreparationStepController.class)
public class PreparationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PreparationStepRepository repo;

    @MockitoBean
    private RecipeRepository recipeRepository;

    @MockitoBean
    private WebSocketHandler webSocketHandler;
    @Autowired
    private ObjectMapper objectMapper;

    /*
  other tests that should be implemented:
  1. getAllSteps
  2. getById_success
  3.getById_notFound
  4.addStep_RecipeNotFound
   */
    @Test
    void addStep_success() throws Exception{
        long recipeId=10L;
        Recipe recipe=new Recipe("Baklava");
        recipe.setId(recipeId);

        PreparationStep addedStep=new PreparationStep("make it");

        Mockito.when(recipeRepository.findById(recipeId)).thenReturn(Optional.of(recipe));
        Mockito.when(repo.save(Mockito.any(PreparationStep.class))).thenReturn(addedStep);

        mockMvc.perform(post("/api/preparation/"+recipeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addedStep)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description", is("make it")));
    }

    @Test
    void addStep_badRequest() throws Exception{
        //even if we refer to an existing recipe in the database,
        // if the step is empty it should not be added
        PreparationStep invalid=new PreparationStep("");

        mockMvc.perform(post("/api/preparation/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

    }

    @Test
    void updateStep_success() throws Exception{
        PreparationStep existing=new PreparationStep("initial description");
        PreparationStep updated=new PreparationStep("new description");

        Mockito.when(repo.existsById(1L)).thenReturn(true);
        Mockito.when(repo.findById(1L)).thenReturn(Optional.of(existing));
        Mockito.when(repo.save(Mockito.any(PreparationStep.class))).thenReturn(existing);

        mockMvc.perform(put("/api/preparation/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description", is("new description")));
    }

    @Test
    void updateStep_notFound() throws Exception{
        PreparationStep updated=new PreparationStep("new descript");
        Mockito.when(repo.existsById(99L)).thenReturn(false);
        mockMvc.perform(put("/api/preparation/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteStep_success() throws Exception {
        Mockito.when(repo.existsById(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/preparation/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", is("Successfully deleted")));
        Mockito.verify(repo).deleteById(1L);
    }

    @Test
    void deleteStep_notFound() throws Exception{
        Mockito.when(repo.existsById(99L)).thenReturn(false);
        mockMvc.perform(delete("/api/preparation/99"))
                .andExpect(status().isNotFound());
    }
}
