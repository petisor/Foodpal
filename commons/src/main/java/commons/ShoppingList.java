package commons;

import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Represents a shopping list containing multiple shopping items
 */
public class ShoppingList {

    private ArrayList<ShoppingItem> items;

    /**
     * Creates an empty shopping list
     */
    public ShoppingList() {
        this.items = new ArrayList<>();
    }

    public ArrayList<ShoppingItem> getItems() {
        return items;
    }

    public void setItems(ArrayList<ShoppingItem> items) {
        this.items = items;
    }

    /**
     * Adds a new shopping item to the list
     */
    public void addItem(ShoppingItem item) {
        items.add(item);
    }

    /**
     * Removes a shopping item from the list.
     */
    public void removeItem(ShoppingItem item) {
        items.remove(item);
    }

    /**
     * Clears all items from the shopping list.
     */
    public void clear() {
        items.clear();
    }

    @Override
    public String toString() {
        ResourceBundle bundle = null;
        try {
            bundle = ResourceBundle.getBundle("client.messages", Locale.getDefault());
        } catch (Exception ignored) {
            // fallback to English defaults below
        }

        String title = (bundle != null && bundle.containsKey("file.shopping_list.title"))
                ? bundle.getString("file.shopping_list.title")
                : "Shopping List";

        String end = (bundle != null && bundle.containsKey("file.shopping_list.end"))
                ? bundle.getString("file.shopping_list.end")
                : "--- End of List ---";

        StringBuilder sb = new StringBuilder(title).append(":\n");
        for (ShoppingItem item : items) {
            sb.append("- ").append(item).append("\n");
        }
        sb.append(end).append("\n");
        return sb.toString();
    }

}
