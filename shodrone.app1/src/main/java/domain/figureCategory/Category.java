package domain.figureCategory;

import jakarta.persistence.*;

@Entity
public class Category {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private Designation designation;
    @Column
    @Enumerated(EnumType.STRING)
    private Status active;

    public Category() {
    }

    public Category(Designation designation) {
        this.designation = designation;
        this.active = Status.ACTIVE;
    }

    public void disableCategory() {
        this.active = Status.INACTIVE;
    }

    public void enableCategory() {
        this.active = Status.ACTIVE;
    }

    public void setDesignation(Designation designation) {
        this.designation = designation;
    }

    public Status isActive() {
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
