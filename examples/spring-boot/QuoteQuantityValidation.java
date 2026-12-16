//JAVA 17+
//DEPS org.springframework.boot:spring-boot-starter-web:3.5.16
//DEPS org.springframework.boot:spring-boot-starter-validation:3.5.16

package example.quotes;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// Run: jbang QuoteQuantityValidation.java
// Try: curl -i -H 'Content-Type: application/json' -d '{"quantity":3}' http://localhost:8080/quotes
// Expected: HTTP 200 with {"quantity":3,"subtotalPaise":7500}.
// Send {"quantity":0}, {"quantity":101}, or {} to see HTTP 400.
@SpringBootApplication(proxyBeanMethods = false)
@RestController
public class QuoteQuantityValidation {
    private static final long UNIT_PRICE_PAISE = 2_500;

    // Integer preserves a missing or null field so @NotNull can report it.
    public record QuoteRequest(@NotNull @Min(1) @Max(100) Integer quantity) {}
    public record Quote(int quantity, long subtotalPaise) {}

    @PostMapping("/quotes")
    public Quote quote(@Valid @RequestBody QuoteRequest request) {
        int quantity = request.quantity();
        return new Quote(quantity, quantity * UNIT_PRICE_PAISE);
    }

    public static void main(String[] args) {
        SpringApplication.run(QuoteQuantityValidation.class, args);
    }
}
