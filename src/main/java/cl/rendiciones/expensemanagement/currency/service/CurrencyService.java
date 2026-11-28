package cl.rendiciones.expensemanagement.currency.service;

import cl.rendiciones.expensemanagement.common.exception.ResourceConflictException;
import cl.rendiciones.expensemanagement.common.exception.ResourceNotFoundException;
import cl.rendiciones.expensemanagement.currency.entity.Currency;
import cl.rendiciones.expensemanagement.currency.repository.CurrencyRepository;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class CurrencyService {

    private final CurrencyRepository currencyRepository;
    private final EntityManager entityManager;

    public CurrencyService(
            CurrencyRepository currencyRepository,
            EntityManager entityManager
    ) {
        this.currencyRepository = currencyRepository;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public Currency findByCode(String code) {
        String normalizedCode = normalizeCode(code);

        return currencyRepository.findById(normalizedCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Moneda no encontrada: " + normalizedCode
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<Currency> findAll(Boolean active) {
        if (active == null) {
            return currencyRepository.findAllByOrderByCodeAsc();
        }

        return currencyRepository
                .findByActiveOrderByCodeAsc(active);
    }

    @Transactional
    public Currency create(String code, String name) {
        String normalizedCode = normalizeCode(code);
        String normalizedName = normalizeName(name);

        if (currencyRepository.existsById(normalizedCode)) {
            throw new ResourceConflictException(
                    "Ya existe una moneda con el código: "
                            + normalizedCode
            );
        }

        Currency currency = new Currency(
                normalizedCode,
                normalizedName
        );

        entityManager.persist(currency);

        return currency;
    }

    @Transactional
    public Currency update(String code, String name) {
        Currency currency = findByCode(code);

        currency.update(normalizeName(name));

        return currency;
    }

    @Transactional
    public Currency changeStatus(String code, boolean active) {
        Currency currency = findByCode(code);

        currency.changeStatus(active);

        return currency;
    }

    private String normalizeCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "El código de moneda es obligatorio"
            );
        }

        String normalized = code.trim()
                .toUpperCase(Locale.ROOT);

        if (!normalized.matches("^[A-Z]{2,3}$")) {
            throw new IllegalArgumentException(
                    "El código debe contener entre 2 y 3 letras"
            );
        }

        return normalized;
    }

    private String normalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la moneda es obligatorio"
            );
        }

        String normalized = name.trim();

        if (normalized.length() > 80) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 80 caracteres"
            );
        }

        return normalized;
    }
}
