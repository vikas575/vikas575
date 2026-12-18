//JAVA 17+
//DEPS org.springframework.boot:spring-boot-starter-web:3.5.16

package example.catalog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.filter.ShallowEtagHeaderFilter;

// Run: jbang RevalidateCatalogItem.java
// In another terminal, save the ETag from the first GET, then send it back.
// curl -i --etag-save item.etag http://localhost:8080/catalog/items/42
// curl -i --etag-compare item.etag http://localhost:8080/catalog/items/42
// The first GET returns 200 with JSON. The second returns 304 with an empty body.
@SpringBootApplication(proxyBeanMethods = false)
@RestController
public class RevalidateCatalogItem {
    public record CatalogItem(int id, String name, int pricePaise) {}

    // The filter computes the ETag from the rendered body. A matching tag saves
    // response bandwidth, though the controller still runs on each request.
    @Bean
    ShallowEtagHeaderFilter etagFilter() {
        return new ShallowEtagHeaderFilter();
    }

    @GetMapping("/catalog/items/42")
    public ResponseEntity<CatalogItem> item() {
        // A cache may store this response and must revalidate it before reuse.
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .body(new CatalogItem(42, "Notebook", 12500));
    }

    public static void main(String[] args) {
        SpringApplication.run(RevalidateCatalogItem.class, args);
    }
}
