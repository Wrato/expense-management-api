package cl.rendiciones.expensemanagement.currency.repository;

import cl.rendiciones.expensemanagement.currency.entity.Currency;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CurrencyRepository
        extends JpaRepository<Currency, String> {

    List<Currency> findAllByOrderByCodeAsc();

    List<Currency> findByActiveOrderByCodeAsc(boolean active);
}
