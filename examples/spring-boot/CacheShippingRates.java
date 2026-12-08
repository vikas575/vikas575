//JAVA 17+
//DEPS org.springframework.boot:spring-boot:3.5.16

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.boot.Banner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Run: jbang CacheShippingRates.java
 * Each zone is loaded once. Updating its rate also replaces its cached value.
 * Both the rate store and the cache live in this application instance.
 */
@Configuration(proxyBeanMethods = false)
@EnableCaching
public class CacheShippingRates {
    @Bean
    CacheManager cacheManager() {
        return new ConcurrentMapCacheManager("shippingRates");
    }

    @Bean
    ShippingRates shippingRates() {
        return new ShippingRates();
    }

    public static class ShippingRates {
        private final Map<String, Integer> rates = new ConcurrentHashMap<>(
                Map.of("local", 5000, "national", 9000));

        @Cacheable("shippingRates")
        public int lookup(String zone) {
            System.out.println("Reading rate store for " + zone);
            Integer paise = rates.get(zone);
            if (paise == null) {
                throw new IllegalArgumentException("Unknown zone: " + zone);
            }
            return paise;
        }

        // Use the zone alone as the key, matching lookup's single argument.
        @CachePut(value = "shippingRates", key = "#p0")
        public int update(String zone, int paise) {
            if (paise < 0) {
                throw new IllegalArgumentException("Rate must be non-negative");
            }
            rates.put(zone, paise);
            return paise;
        }
    }

    public static void main(String[] args) {
        try (var context = new SpringApplicationBuilder(CacheShippingRates.class)
                .web(WebApplicationType.NONE).bannerMode(Banner.Mode.OFF)
                .logStartupInfo(false).run(args)) {
            var rates = context.getBean(ShippingRates.class);
            System.out.println(rates.lookup("local"));     // 5000, loads the store
            System.out.println(rates.lookup("local"));     // 5000, cache hit
            System.out.println(rates.lookup("national"));  // 9000, loads the store
            rates.update("local", 6500);
            System.out.println(rates.lookup("local"));     // 6500, updated cache entry
            System.out.println(rates.lookup("national"));  // 9000, cache hit
        }
    }
}
