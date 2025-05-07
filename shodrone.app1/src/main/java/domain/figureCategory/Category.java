package domain.figureCategory;

import jakarta.persistence.*;

@Entity
public class Category {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column
    private Designation designation;
    @Column
    private Boolean active;

    public Category() {
    }

    public Category(Designation designation) {
        this.designation = designation;
        this.active = true;
    }

    public void disableCategory() {
        this.active = false;
    }

    public void enableCategory() {
        this.active = true;
    }

    public void setDesignation(Designation designation) {
        this.designation = designation;
    }

    public Boolean isActive() {
        return active;
    }

    public Designation getDesignation() {
        return designation;
    }

    public Long getId() {
        return id;
    }

    @Override
    public String toString() {
        return designation.getDesignation() + " - [" + active + "]";
    }
}
