package client.utils;

import java.util.HashSet;
import java.util.Set;

public class ClientConfig {
    // using a set makes sense since we want no duplicates
    // this uses long since ids are long
    // also this is stored in client side, we store the ids
    private Set<Long> favoriteRecipeIds = new HashSet<>();

    public Set<Long> getFavoriteRecipeIds() {
        return favoriteRecipeIds;
    }

    public void setFavoriteRecipeIds(Set<Long> favoriteRecipeIds) {
        this.favoriteRecipeIds = favoriteRecipeIds;
    }

    public void addFavorite(long id) {
        this.favoriteRecipeIds.add(id);
    }

    public void removeFavorite(long id) {
        this.favoriteRecipeIds.remove(id);
    }

    public boolean isFavorite(long id) {
        return this.favoriteRecipeIds.contains(id);
    }
}