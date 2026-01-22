package client.utils;

import java.util.HashSet;
import java.util.Set;

public class ClientConfig {
    // using a set makes sense since we want no duplicates
    // this uses long since ids are long
    // also this is stored in client side, we store the ids
    private String serverUrl = "http://localhost:8080";
    private Set<Long> favoriteRecipeIds = new HashSet<>();

    //the default is set to true, so the user can see all recipes in any languages at start
    private boolean showEnglish=true;
    private boolean showDutch=true;
    private boolean showRomanian=true;
    private boolean showGerman=true;
    private boolean showSpanish=true;

    //default language is English
    private String appLanguage ="en";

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

    //getter and setter for app language
    public String getAppLanguage(){
        return appLanguage;
    }
    public void setAppLanguage(String appLanguage){
        this.appLanguage = appLanguage;
    }
    //getters and setters for language filters
    public boolean isShowEnglish(){
        return showEnglish;
    }
    public void setShowEnglish(boolean showEnglish){
        this.showEnglish=showEnglish;
    }
    public boolean isShowDutch(){
        return showDutch;
    }
    public void setShowDutch(boolean showDutch){
        this.showDutch=showDutch;
    }
    public boolean isShowRomanian(){
        return showRomanian;
    }
    public void setShowRomanian(boolean showRomanian){
        this.showRomanian=showRomanian;
    }
    public void setShowSpanish(boolean showSpanish) {
        this.showSpanish = showSpanish;
    }
    public boolean isShowSpanish() {
        return showSpanish;
    }
    public void setShowGerman(boolean showGerman) {
        this.showGerman = showGerman;
    }
    public boolean isShowGerman() {
        return showGerman;
    }

    public String getServerUrl() {
        return serverUrl;
    }

    public void setServerUrl(String serverUrl) {
        if (serverUrl == null) return;
        String v = serverUrl.trim();
        if (v.isEmpty()) return;
        // store without trailing slash
        if (v.endsWith("/")) v = v.substring(0, v.length() - 1);
        this.serverUrl = v;
    }
}