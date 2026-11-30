//JAVA 17+
//DEPS org.springframework.boot:spring-boot-autoconfigure:3.5.16

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Run with: jbang OrderLabelAutoConfiguration.java
 * A starter supplies a default order label. An application can supply its own
 * formatter under any bean name because the condition checks the bean type.
 */
public class OrderLabelAutoConfiguration {
    interface OrderLabel {
        String format(long orderId);
    }

    @AutoConfiguration
    static class StarterDefaults {
        @Bean
        @ConditionalOnMissingBean(OrderLabel.class)
        OrderLabel defaultOrderLabel() {
            return id -> "Order #" + id;
        }
    }

    @Configuration(proxyBeanMethods = false)
    @ImportAutoConfiguration(StarterDefaults.class)
    static class Application {}

    @Configuration(proxyBeanMethods = false)
    static class ShopLabels {
        @Bean
        OrderLabel shopOrderLabel() {
            return id -> "ORD-" + id;
        }
    }

    public static void main(String[] args) {
        check("Order #42", Application.class);
        check("ORD-42", Application.class, ShopLabels.class);
    }

    private static void check(String expected, Class<?>... configurations) {
        try (var context = new AnnotationConfigApplicationContext(configurations)) {
            var labels = context.getBeansOfType(OrderLabel.class);
            if (labels.size() != 1) {
                throw new AssertionError("Expected one formatter, found " + labels.keySet());
            }
            String actual = context.getBean(OrderLabel.class).format(42);
            if (!expected.equals(actual)) {
                throw new AssertionError("Expected " + expected + ", got " + actual);
            }
            System.out.println(actual);
        }
    }
}
