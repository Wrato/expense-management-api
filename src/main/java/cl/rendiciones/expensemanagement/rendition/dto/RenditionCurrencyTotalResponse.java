package cl.rendiciones.expensemanagement.rendition.dto;

import java.math.BigDecimal;

public record RenditionCurrencyTotalResponse(String currencyCode, long documentCount, BigDecimal totalAmount) { }
