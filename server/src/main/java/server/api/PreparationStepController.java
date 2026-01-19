package server.api;

import com.google.gson.JsonObject;
import commons.PreparationStep;
import commons.Recipe;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.config.WebSocketHandler;
import server.database.PreparationStepRepository;
import server.database.RecipeRepository;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/preparation")
public class PreparationStepController {
    private final PreparationStepRepository repo;
    private final RecipeRepository recipeRepository;
    @Autowired
    private WebSocketHandler webSocketHandler;

    public PreparationStepController(PreparationStepRepository repo, RecipeRepository recipeRepository){
        this.repo=repo;
        this.recipeRepository=recipeRepository;
    }

    /**
     * basic get all
     * @return the list of preparation steps
     */
    @GetMapping(path ={"", "/"})
    public List<PreparationStep> getAll(){
        return repo.findAll();
    }

    /**
     * access a specific step by its id
     * @param id of the prep step
     * @return the step if the given id exists
     */
    @GetMapping("/{id}")
    public ResponseEntity<PreparationStep> getById(@PathVariable("id") long id){
        if(id<0 || !repo.existsById(id)){
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(repo.findById(id).get());
    }

    /**
     * tries to add an preparation step linked to a recipe, only does it if its a valid prep step
     * @param preparationStep is the prep step instance
     * @return a response entity with either fail or success with the last saved prep step
     */
    @PostMapping("/{recipeId}")
    public ResponseEntity<PreparationStep> add (@PathVariable("recipeId") long recipeId,
            @RequestBody PreparationStep preparationStep){
        if(preparationStep.getDescription()==null || preparationStep.getDescription().isEmpty()){
            return ResponseEntity.badRequest().build();
        }
        //find the recipe
        Optional<Recipe> recipeOptional=recipeRepository.findById(recipeId);
        if(recipeOptional.isEmpty()){
            return ResponseEntity.notFound().build(); //couldnt find recipe
        }

        //setting the foreign key
        Recipe recipe=recipeOptional.get();
        preparationStep.setRecipe(recipe);

        //send websocket refresh method
        JsonObject message = new JsonObject();
        message.addProperty("type", "refresh");
        webSocketHandler.broadcastSteps(message);

        return ResponseEntity.ok(repo.save(preparationStep));
    }

    /**
     * updates an existing preparation step
     * @param id of the step to update
     * @param preparationStep with the new data
     * @return the updated version of the prep step
     */
    @PutMapping("/{id}")
    public ResponseEntity<PreparationStep> update(@PathVariable("id") long id,
                                                  @RequestBody PreparationStep preparationStep){
        if(!repo.existsById(id)){
            return ResponseEntity.notFound().build();
        }
        PreparationStep existing=repo.findById(id).get();
        existing.setDescription(preparationStep.getDescription());
        // updating the recipe link is done by the RecipeController

        //send websocket refresh method
        JsonObject message = new JsonObject();
        message.addProperty("type", "refresh");
        webSocketHandler.broadcastSteps(message);

        return ResponseEntity.ok(repo.save(existing));
    }

    /**
     * deletes a preparation step by id
     * @param id of the step that we want to delete
     * @return response entity status
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete (@PathVariable("id") long id){
        if(!repo.existsById(id)){
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);

        //send websocket refresh method
        JsonObject message = new JsonObject();
        message.addProperty("type", "refresh");
        webSocketHandler.broadcastSteps(message);

        return ResponseEntity.ok("Successfully deleted");
    }
}
