package commons;

import java.util.ArrayList;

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
        StringBuilder sb = new StringBuilder("ShoppingList:\n");
        for (ShoppingItem item : items) {
            sb.append("- ").append(item).append("\n");
        }
        return sb.toString();
    }
}
