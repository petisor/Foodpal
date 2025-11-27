package commons;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    public Long id;
    public String title;
    public String description;
    public boolean isPublic;
    public String createdBy;


    public Recipe() {
        // JAX-RS / Jackson needs this
    }

    /**
     * constructor
     * @param title recipe title
     * @param description descriptiion of recipe
     * @param isPublic if the recipe is public
     * @param createdBy owner
     */
    public Recipe( String title, String description, boolean isPublic, String createdBy) {
        this.title = title;
        this.description = description;
        this.isPublic = isPublic;
        this.createdBy = createdBy;
    }
}