package cl.rendiciones.expensemanagement.currency.controller;

import cl.rendiciones.expensemanagement.currency.dto.*;
import cl.rendiciones.expensemanagement.currency.service.CurrencyService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/currencies")
public class CurrencyController {

    private final CurrencyService currencyService;

    public CurrencyController(
            CurrencyService currencyService
    ) {
        this.currencyService = currencyService;
    }

    @PostMapping
    public ResponseEntity<CurrencyResponse> create(
            @Valid @RequestBody CreateCurrencyRequest request
    ) {
        var currency = currencyService.create(
                request.code(),
                request.name()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(CurrencyResponse.from(currency));
    }

    @GetMapping
    public ResponseEntity<List<CurrencyResponse>> findAll(
            @RequestParam(required = false) Boolean active
    ) {
        var currencies = currencyService.findAll(active)
                .stream()
                .map(CurrencyResponse::from)
                .toList();

        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/{code}")
    public ResponseEntity<CurrencyResponse> findByCode(
            @PathVariable String code
    ) {
        return ResponseEntity.ok(
                CurrencyResponse.from(
                        currencyService.findByCode(code)
                )
        );
    }

    @PutMapping("/{code}")
    public ResponseEntity<CurrencyResponse> update(
            @PathVariable String code,
            @Valid @RequestBody UpdateCurrencyRequest request
    ) {
        var currency = currencyService.update(
                code,
                request.name()
        );

        return ResponseEntity.ok(
                CurrencyResponse.from(currency)
        );
    }

    @PatchMapping("/{code}/status")
    public ResponseEntity<CurrencyResponse> changeStatus(
            @PathVariable String code,
            @Valid @RequestBody ChangeCurrencyStatusRequest request
    ) {
        var currency = currencyService.changeStatus(
                code,
                request.active()
        );

        return ResponseEntity.ok(
                CurrencyResponse.from(currency)
        );
    }
}
