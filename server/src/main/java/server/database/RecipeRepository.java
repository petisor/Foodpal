package server.database;

import commons.RecipeMock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * defines queries that interact with database
 */
public interface RecipeRepository extends JpaRepository<RecipeMock, Long> {
    @Query("SELECT r FROM RecipeMock r WHERE r.isPublic=true")
    List<RecipeMock> getAllPublicRecipes();
    @Query("SELECT r FROM RecipeMock r WHERE r.isPublic=false")
    List<RecipeMock> getAllPrivateRecipes();
}
