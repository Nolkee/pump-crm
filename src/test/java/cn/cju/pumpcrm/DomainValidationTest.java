package cn.cju.pumpcrm;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static cn.cju.pumpcrm.DomainTypes.Department.SALES;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DomainValidationTest {
    @Test
    void rejectsNegativePriceAndUnsafePrecision() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var price = new PriceEntry();
            price.productId = 1L;
            price.department = SALES;
            price.unitPrice = new BigDecimal("-1.079");
            assertEquals(2, validator.validate(price).size());

            price.unitPrice = new BigDecimal("0.00");
            assertTrue(validator.validate(price).isEmpty());
        }
    }

    @Test
    void editRejectsAStaleVersionBeforeWriting() {
        @SuppressWarnings("unchecked")
        JpaRepository<Region, Long> repository = mock(JpaRepository.class);
        var existing = new Region();
        existing.id = 1L;
        existing.version = 2L;
        var input = new Region();
        input.version = 1L;
        var error = assertThrows(ResponseStatusException.class, () -> Crud.update(repository, existing, input));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verifyNoInteractions(repository);
    }

    @Test
    void emptyInputDoesNotCallOllama() {
        var assistant = new WeeklyAssistant(new ObjectMapper(), "http://127.0.0.1:1", "gemma3:4b");
        var request = new DailyController.DraftRequest(LocalDate.of(2026, 11, 30), "  ", null);
        var error = assertThrows(ResponseStatusException.class, () -> assistant.generate(request, List.of()));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }
}
