package client.utils;

import com.fasterxml.jackson.databind.ObjectMapper;


import java.io.File;
import java.io.IOException;


public class ConfigService {
    // client_config.json is a json file where we store the ids
    // this class will store this thing on the json file
    private static final String CONFIG_FILE = "client_config.json";
    private final ObjectMapper mapper = new ObjectMapper();
    // this is the object that has ids and stuff
    private ClientConfig config;

    public ConfigService() {
        loadConfig();
    }

    private void loadConfig() {
        File file = new File(CONFIG_FILE);
        if (file.exists()) {
            try {
                config = mapper.readValue(file, ClientConfig.class);
            } // there is a decent chance that IOException might occur
            // since we are dealing with n input/output file
            catch (IOException e) {
                e.printStackTrace();
                config = new ClientConfig();
            }
        } else {
            config = new ClientConfig();
        }
    }

    public void saveConfig() {
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(new File(CONFIG_FILE), config);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public ClientConfig getConfig() {
        return config;
    }

    public void clearFavorites() {
        if (config != null) {
            config.getFavoriteRecipeIds().clear();
            saveConfig();
        }
    }

    // this adds and deletes favorites to the config file
    // return !isFav because when user clicks, they will
    // change the state of favorite
    public boolean toggleFavorite(long recipeId) {
        boolean isFav = config.isFavorite(recipeId);
        if (isFav) {
            config.removeFavorite(recipeId);
        } else {
            config.addFavorite(recipeId);
        }
        saveConfig();
        return !isFav;
    }
    //inside the following methods they call the methods in Client Config
    public void setShowEnglish(boolean showEnglish){
        config.setShowEnglish(showEnglish);
        saveConfig();
    }
    public void setShowDutch(boolean showDutch){
        config.setShowDutch(showDutch);
        saveConfig();
    }
    public void setShowRomanian(boolean showRomanian){
        config.setShowRomanian(showRomanian);
        saveConfig();
    }
    public void setShowGerman(boolean showGerman){
        config.setShowGerman(showGerman);
        saveConfig();
    }
    public void setShowSpanish(boolean showSpanish){
        config.setShowSpanish(showSpanish);
        saveConfig();
    }
    public void setAppLanguage(String language){
        config.setAppLanguage(language);
        saveConfig();
    }

}