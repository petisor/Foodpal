package client;

import commons.Recipe;
import commons.RecipeMock;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;

public class RecipeClient {

    public static void main(String[] args){
        var recipe=new Recipe("pizza","you put dough you put cheese you get pizza", true, "Giovanni");
        var requestBody = Entity.entity(recipe, MediaType.APPLICATION_JSON);
        var response = ClientBuilder.newClient()
                .target("http://localhost:8080/api/recipe/")
                .request(MediaType.APPLICATION_JSON)
                .post(requestBody);
        if(response.getStatus()==200){
            Recipe recipeMock2 =response.readEntity(Recipe.class);
            System.out.println(recipeMock2);
        }
        else
        {
           
            System.out.println(response.getStatusInfo().getReasonPhrase());
        }
    }
}
