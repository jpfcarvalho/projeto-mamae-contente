package com.projeto.mamaecontente.exception;

import com.projeto.mamaecontente.dto.ItemVendaRequestDTO;
import com.projeto.mamaecontente.dto.VendaDTO;
import com.projeto.mamaecontente.model.enums.FormaPagamento;
import com.projeto.mamaecontente.model.enums.StatusPagamento;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerAndVendaValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @BeforeAll
    static void initValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        if (validatorFactory != null) {
            validatorFactory.close();
        }
    }

    @Test
    void shouldReturn409ConflictOnDataIntegrityViolation() {
        DataIntegrityViolationException ex = new DataIntegrityViolationException("ORA-02292: child record found");

        ResponseEntity<Map<String, Object>> response = handler.handleDataIntegrity(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(409, response.getBody().get("status"));
        assertTrue(response.getBody().get("message").toString().contains("registros vinculados"));
    }

    @Test
    void shouldValidateNestedItemsInVendaDTO() {
        ItemVendaRequestDTO invalidItem = new ItemVendaRequestDTO(
                1L,
                "Tapete",
                0,
                new BigDecimal("-10.00")
        );
        VendaDTO venda = new VendaDTO(
                null,
                null,
                null,
                null,
                FormaPagamento.PIX,
                "Maria",
                StatusPagamento.PAGO,
                1L,
                null,
                List.of(invalidItem)
        );

        Set<ConstraintViolation<VendaDTO>> violations = validator.validate(venda);

        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().contains("quantidade")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().contains("precoPraticado")));
    }

    @Test
    void shouldRejectNullElementAndAllowZeroPriceInVendaDTO() {
        VendaDTO vendaComItemNulo = new VendaDTO(
                null, null, null, null, FormaPagamento.PIX, "Maria",
                StatusPagamento.PAGO, 1L, null, Collections.singletonList(null)
        );
        Set<ConstraintViolation<VendaDTO>> nullViolations = validator.validate(vendaComItemNulo);
        assertTrue(nullViolations.stream().anyMatch(v -> v.getMessage().contains("não pode ser nulo")));

        ItemVendaRequestDTO itemGratis = new ItemVendaRequestDTO(1L, "Brinde", 1, BigDecimal.ZERO);
        VendaDTO vendaValida = new VendaDTO(
                null, null, null, null, FormaPagamento.DINHEIRO, "Ana",
                StatusPagamento.PAGO, 1L, null, List.of(itemGratis)
        );
        assertTrue(validator.validate(vendaValida).isEmpty());
    }

    @Test
    void shouldReturn409ConflictOnConflitoNegocioException() {
        ConflitoNegocioException ex = new ConflitoNegocioException("Estoque insuficiente para o item: Bolsa");

        ResponseEntity<Map<String, Object>> response = handler.handleConflitoNegocio(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(409, response.getBody().get("status"));
        assertEquals("Estoque insuficiente para o item: Bolsa", response.getBody().get("message"));
    }

    @Test
    void shouldRejectClientRequestIdLongerThan36Chars() {
        ItemVendaRequestDTO item = new ItemVendaRequestDTO(1L, "Bolsa", 1, BigDecimal.TEN);
        VendaDTO venda = new VendaDTO(
                null, null, null, null, FormaPagamento.PIX, "Maria",
                StatusPagamento.PAGO, 1L, null, List.of(item),
                "1234567890123456789012345678901234567", null
        );

        Set<ConstraintViolation<VendaDTO>> violations = validator.validate(venda);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("clientRequestId")));
    }
}
