package server.database;

import commons.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * defines queries that interact with database
 */
public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    @Query("select distinct r from Recipe r join r.ingredients ri where ri.ingredientId = :ingredientId")
    List<Recipe> findAllByIngredientId(@Param("ingredientId") long ingredientId);
}
