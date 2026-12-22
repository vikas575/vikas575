//JAVA 17+
//DEPS org.springframework.boot:spring-boot-starter-web:3.5.16
//DEPS org.springframework.boot:spring-boot-starter-validation:3.5.16

package example.labels;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// Run: jbang ShippingLabelMediaTypes.java
// Try this in a second terminal:
// curl -i http://localhost:8080/labels/preview \
//   -H 'Content-Type: application/json' -H 'Accept: text/plain' \
//   -d '{"recipient":"Asha Rao","city":"Pune"}'
// The response is 200 with the recipient and city on separate lines.
// Change only Content-Type to text/plain to see 415 Unsupported Media Type.
// Change only Accept to application/json to see 406 Not Acceptable.
@SpringBootApplication(proxyBeanMethods = false)
@RestController
public class ShippingLabelMediaTypes {
    public record Destination(@NotBlank String recipient, @NotBlank String city) {}

    @PostMapping(path = "/labels/preview",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.TEXT_PLAIN_VALUE)
    public String preview(@Valid @RequestBody Destination destination) {
        return destination.recipient() + "\n" + destination.city() + "\n";
    }

    public static void main(String[] args) {
        SpringApplication.run(ShippingLabelMediaTypes.class, args);
    }
}
