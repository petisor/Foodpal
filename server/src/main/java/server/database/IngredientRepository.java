package server.database;

import commons.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
}
// now we can do save, findById, delete, findAll and some more shit, wtf is this magic