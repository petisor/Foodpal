package server.database;

import org.springframework.data.jpa.repository.JpaRepository;

import commons.Ingredient;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {}
// now we can do save, findById, delete, findAll and some more shit, wtf is this magic