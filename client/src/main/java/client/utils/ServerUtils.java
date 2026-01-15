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
import commons.Recipe;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import org.glassfish.jersey.client.ClientConfig;
import org.springframework.web.client.RestTemplate;

import java.net.ConnectException;
import java.util.ArrayList;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;


public class ServerUtils {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String SERVER = "http://localhost:8080/";

    public Ingredient addIngredient(Ingredient ingredient) {
        return restTemplate.postForObject(
                SERVER + "/api/ingredients",
                ingredient,
                Ingredient.class
        );
    }

    /**
     * this converts requests a JSON file and converts it into
     * java objects by using "GenericType".
     *
     * @return all the recipes in the database as an ArrayList
     */
    public ArrayList<Recipe> getAllRecipesFromDatabase() {
        return ClientBuilder.newClient(new ClientConfig())
                .target(SERVER + "api/recipe/view_all")
                .request(APPLICATION_JSON)
                .get(new GenericType<ArrayList<Recipe>>() {
                });
    }

    public ArrayList<Ingredient> getAllIngredientsFromDatabase() {
        return ClientBuilder.newClient(new ClientConfig())
                .target(SERVER + "api/ingredients")
                .request(MediaType.APPLICATION_JSON)
                .get(new GenericType<ArrayList<Ingredient>>() {
                });
    }


    public boolean isServerAvailable() {
        try {
            ClientBuilder.newClient(new ClientConfig()) //
                    .target(SERVER) //
                    .request(APPLICATION_JSON) //
                    .get();
        } catch (ProcessingException e) {
            if (e.getCause() instanceof ConnectException) {
                return false;
            }
        }
        return true;
    }

    public void deleteIngredient(Long id) {
        restTemplate.delete(SERVER + "/api/ingredients/" + id);
    }

    public Ingredient updateIngredient(long id, Ingredient ingredient) {
        return restTemplate
                .exchange(
                        SERVER + "api/ingredients/" + id,
                        org.springframework.http.HttpMethod.PUT,
                        new org.springframework.http.HttpEntity<>(ingredient),
                        Ingredient.class
                )
                .getBody();
    }


}