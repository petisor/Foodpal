package commons;

import jakarta.persistence.*;
import jakarta.persistence.criteria.CriteriaBuilder;

import java.util.List;
@Entity
public class Recipe {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;
    private String title;
    private boolean favorite;
    private boolean isPublic;
    private String createdBy;
    private String description;


    public Recipe() {
        // JAX-RS / Jackson needs this
    }

    public Recipe( String title, String description, boolean isPublic, String createdBy) {
        this.title = title;
        this.favorite = false;
        this.isPublic = isPublic;
        this.createdBy = createdBy;
        this.description = description;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    public boolean isPublic() { return isPublic; }
    public void setPublic(boolean aPublic) { this.isPublic = aPublic; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }


    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

}
