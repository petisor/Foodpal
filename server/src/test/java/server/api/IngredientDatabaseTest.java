package server.api;

import commons.Ingredient;
import commons.NutritionalValue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import server.database.IngredientRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * A basic test unit for both the controller and the repository's functionality
 */
@DataJpaTest
public class IngredientDatabaseTest {
    //autowired automatically creates the instance (from spring)
    @Autowired
    private IngredientRepository repo;

    @Test
    public void testForRepo() {
        NutritionalValue nutriVal = new NutritionalValue(5, 3.0, 7.0);
        Ingredient ingr = new Ingredient("CoolIngredient", nutriVal);

        Ingredient savedIngr = repo.save(ingr);
        // this ensures that the save was successful
        assertNotNull(savedIngr);

        /*
         * tries to find the saved instance by id, if it is not found
         * the value is null which shouldn't happen, hence the assertNotNull
         * and assertEquals makes sure that both the equals method work and
         * the saved and the found are actually the same object (no attribute gets lost)
         */
        Ingredient foundIngr = repo.findById(savedIngr.getId()).orElse(null);
        assertNotNull(foundIngr);
        assertEquals(savedIngr, foundIngr);
    }

}
