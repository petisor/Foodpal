/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client.utils;

import commons.Ingredient;
import commons.PreparationStep;
import commons.Recipe;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import org.glassfish.jersey.client.ClientConfig;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.net.ConnectException;
import java.util.ArrayList;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

public class ServerUtils {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ConfigService configService;

    @com.google.inject.Inject
    public ServerUtils(ConfigService configService) {
        this.configService = configService;
    }

    /**
     * No-arg constructor kept to avoid breaking existing tests that do: new ServerUtils() { ... }.
     */
    public ServerUtils() {
        this.configService = null;
    }

    private String baseUrl() {
        String url = (configService == null || configService.getConfig() == null)
                ? "http://localhost:8080"
                : configService.getConfig().getServerUrl();

        if (url == null) url = "http://localhost:8080";
        url = url.trim();
        if (url.isEmpty()) url = "http://localhost:8080";

        // Store without trailing slash
        if (url.endsWith("/")) url = url.substring(0, url.length() - 1);

        return url;
    }

    public String apiUrl(String path) {
        String p = (path == null) ? "" : path.trim();
        if (!p.startsWith("/")) p = "/" + p;
        return baseUrl() + p;
    }

    public String wsUrl() {
        String http = baseUrl();
        String ws = http.replaceFirst("^http", "ws");
        return ws + "/ws";
    }

    public Ingredient addIngredient(Ingredient ingredient) {
        // Correct endpoint for ingredients
        return restTemplate.postForObject(
                apiUrl("/api/ingredients"),
                ingredient,
                Ingredient.class
        );
    }

    public Ingredient addIngredientToDatabase(Ingredient ingredient) {
        var client = ClientBuilder.newClient();
        return client.target(apiUrl("/api/ingredients"))
                .request(APPLICATION_JSON)
                .post(Entity.entity(ingredient, MediaType.APPLICATION_JSON), Ingredient.class);
    }

    /**
     * this converts requests a JSON file and converts it into
     * java objects by using "GenericType".
     *
     * @return all the recipes in the database as an ArrayList
     */
    public ArrayList<Recipe> getAllRecipesFromDatabase() {
        return ClientBuilder.newClient(new ClientConfig())
                .target(apiUrl("/api/recipe/view_all"))
                .request(APPLICATION_JSON)
                .get(new GenericType<ArrayList<Recipe>>() {});
    }

    public ArrayList<Ingredient> getAllIngredientsFromDatabase() {
        return ClientBuilder.newClient(new ClientConfig())
                .target(apiUrl("/api/ingredients/"))
                .request(MediaType.APPLICATION_JSON)
                .get(new GenericType<ArrayList<Ingredient>>() {});
    }

    public boolean isServerAvailable() {
        try {
            ClientBuilder.newClient(new ClientConfig())
                    .target(baseUrl())
                    .request(APPLICATION_JSON)
                    .get();
        } catch (ProcessingException e) {
            if (e.getCause() instanceof ConnectException) {
                return false;
            }
            return false;
        }
        return true;
    }

    public void deleteIngredient(Long id) {
        restTemplate.delete(apiUrl("/api/ingredients/" + id));
    }

    public PreparationStep addPreparationStep(long recipeId, PreparationStep step) {
        return restTemplate.postForObject(
                apiUrl("/api/preparation/" + recipeId),
                step,
                PreparationStep.class
        );
    }

    /**
     * deletes a preparation step by id
     * @param id of the step that is deleted
     */
    public void deletePreparationStep(long id) {
        try {
            restTemplate.delete(apiUrl("/api/preparation/" + id));
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete step on server", e);
        }
    }

    public PreparationStep updatePreparationStep(long id, PreparationStep step) {
        try {
            restTemplate.put(apiUrl("/api/preparation/" + id), step);
            return step; // put doesn't return the object; return for UI usage
        } catch (Exception e) {
            throw new RuntimeException("Failed to update step on server", e);
        }
    }

    public Ingredient updateIngredient(long id, Ingredient ingredient) {
        return restTemplate
                .exchange(
                        apiUrl("/api/ingredients/" + id),
                        org.springframework.http.HttpMethod.PUT,
                        new org.springframework.http.HttpEntity<>(ingredient),
                        Ingredient.class
                )
                .getBody();
    }

    public int countRecipesUsingIngredient(long ingredientId) {
        // Server may return Long; convert safely
        Long count = restTemplate.getForObject(
                apiUrl("/api/ingredients/" + ingredientId + "/usage-count"),
                Long.class
        );
        return count == null ? 0 : Math.toIntExact(count);
    }

    public void deleteAllIngredients() {
        restTemplate.delete(apiUrl("/api/ingredients/all"));
    }

    public Recipe deleteRecipe(long id) {
        try {
            ArrayList<Recipe> allRecipes = getAllRecipesFromDatabase();
            Recipe toDelete = allRecipes.stream()
                    .filter(r -> r.getId() == id)
                    .findFirst()
                    .orElse(null);

            if (toDelete == null) {
                System.out.println("Recipe with id " + id + " does not exist. Skipping delete.");
                return null;
            }

            try {
                restTemplate.delete(apiUrl("/api/recipe/" + id));
            } catch (HttpClientErrorException.NotFound e) {
                System.out.println("Recipe with id " + id + " already deleted on server.");
            }

            return toDelete; // Return deleted recipe for notification
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete recipe with id: " + id, e);
        }
    }

    public ArrayList<Recipe> deleteAllRecipes() {
        try {
            ArrayList<Recipe> allRecipes = getAllRecipesFromDatabase();
            restTemplate.delete(apiUrl("/api/recipe/delete_all"));
            return allRecipes;
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete all recipes", e);
        }
    }
}
