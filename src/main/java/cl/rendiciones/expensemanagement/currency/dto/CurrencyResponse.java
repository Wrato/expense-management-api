package cl.rendiciones.expensemanagement.currency.dto;

import cl.rendiciones.expensemanagement.currency.entity.Currency;

public record CurrencyResponse(
        String code,
        String name,
        boolean active
) {

    public static CurrencyResponse from(Currency currency) {
        return new CurrencyResponse(
                currency.getCode(),
                currency.getName(),
                currency.isActive()
        );
    }
}
