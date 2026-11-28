package cl.rendiciones.expensemanagement.currency.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "currencies")
public class Currency {

    @Id
    @Column(name = "code", length = 3, nullable = false)
    private String code;

    @Column(name = "name", length = 80, nullable = false)
    private String name;

    @Column(name = "active", nullable = false)
    private boolean active;

    protected Currency() {
    }

    public Currency(String code, String name) {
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
