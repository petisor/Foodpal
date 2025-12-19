package server.database;

import commons.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * defines queries that interact with database
 */
public interface RecipeRepository extends JpaRepository<Recipe, Long> {

}
