package server.database;

import commons.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    @Query("""
        SELECT COUNT(r)
        FROM Recipe r
        JOIN r.ingredients ri
        WHERE ri.ingredientId = :ingredientId
    """)
    long countRecipesUsingIngredient(@Param("ingredientId") long ingredientId);
}
// now we can do save, findById, delete, findAll and some more things