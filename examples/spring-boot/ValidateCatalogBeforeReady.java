//JAVA 17+
//DEPS org.springframework.boot:spring-boot:3.5.16

import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.Banner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring Boot runs ApplicationRunner beans before publishing ApplicationReadyEvent.
 * This example requires a UTF-8 catalog with at least one nonblank SKU line.
 *
 * Try: echo SKU-101 > catalog.txt
 * Run: jbang ValidateCatalogBeforeReady.java catalog.txt
 * Expected output includes "Catalog entries: 1" followed by "Application ready".
 */
@Configuration(proxyBeanMethods = false)
public class ValidateCatalogBeforeReady {
    @Bean
    ApplicationRunner validateCatalog() {
        return args -> {
            var files = args.getNonOptionArgs();
            if (files.size() != 1) {
                throw new IllegalArgumentException("Pass one catalog file path");
            }
            try (var lines = Files.lines(Path.of(files.get(0)))) {
                long entries = lines.filter(line -> !line.isBlank()).count();
                if (entries == 0) {
                    throw new IllegalArgumentException("Catalog needs at least one SKU");
                }
                System.out.println("Catalog entries: " + entries);
            }
        };
    }

    @Bean
    ApplicationListener<ApplicationReadyEvent> announceReady() {
        return event -> System.out.println("Application ready");
    }

    public static void main(String[] args) {
        // Run the startup lifecycle once as a command-line example.
        new SpringApplicationBuilder(ValidateCatalogBeforeReady.class)
                .web(WebApplicationType.NONE)
                .bannerMode(Banner.Mode.OFF)
                .logStartupInfo(false)
                .run(args)
                .close();
    }
}
