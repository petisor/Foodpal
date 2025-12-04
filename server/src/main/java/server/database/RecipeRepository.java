package server.database;

import commons.Recipe;
import commons.RecipeMock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * defines queries that interact with database
 */
public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    @Query("SELECT r FROM Recipe r WHERE r.isPublic=true")
    List<Recipe> getAllPublicRecipes();
    @Query("SELECT r FROM Recipe r WHERE r.isPublic=false")
    List<Recipe> getAllPrivateRecipes();
}
