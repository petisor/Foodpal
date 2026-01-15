package server.api;

import commons.PreparationStep;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.PreparationStepRepository;

import java.util.List;

@RestController
@RequestMapping("/api/preparation")
public class PreparationStepController {
    private final PreparationStepRepository repo;

    public PreparationStepController(PreparationStepRepository repo){
        this.repo=repo;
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
     * tries to add an preparation step to the database, only does it if its a valid prep step
     * @param preparationStep is the prep step instance
     * @return a response entity with either fail or success with the last saved prep step
     */
    @PostMapping(path ={"", "/"})
    public ResponseEntity<PreparationStep> add(@RequestBody PreparationStep preparationStep){
        if(preparationStep.getDescription()==null || preparationStep.getDescription().isEmpty()){
            return ResponseEntity.badRequest().build();
        }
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
        return ResponseEntity.ok("Successfully deleted");
    }


}
