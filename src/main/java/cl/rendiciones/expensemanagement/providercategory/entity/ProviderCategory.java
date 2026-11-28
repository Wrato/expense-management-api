package cl.rendiciones.expensemanagement.providercategory.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "provider_categories")
public class ProviderCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, length = 40)
    private String code;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "active", nullable = false)
    private boolean active;

    protected ProviderCategory() {
    }

    public ProviderCategory(String code, String name) {
        this.code = code;
        this.name = name;
        this.active = true;
    }

    public void update(String name) {
        this.name = name;
    }

    public void changeStatus(boolean active) {
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }
}
