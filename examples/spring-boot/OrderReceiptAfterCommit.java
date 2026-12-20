//JAVA 17+
//DEPS org.springframework.boot:spring-boot-autoconfigure:3.5.16
//DEPS org.springframework:spring-jdbc:6.2.19
//DEPS com.h2database:h2:2.3.232

import org.springframework.boot.Banner;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Run: jbang OrderReceiptAfterCommit.java
 * Two transactions publish an OrderPlaced event. Only order 101 commits.
 */
@SpringBootConfiguration(proxyBeanMethods = false)
@EnableAutoConfiguration
public class OrderReceiptAfterCommit {
    record OrderPlaced(int orderId) {}

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void requestReceipt(OrderPlaced order) {
        System.out.println("Receipt requested for order " + order.orderId());
    }

    static void placeOrder(JdbcTemplate db, ApplicationEventPublisher events, int id) {
        db.update("INSERT INTO orders (id) VALUES (?)", id);
        events.publishEvent(new OrderPlaced(id));
        System.out.println("Event published for order " + id);
    }

    public static void main(String[] args) {
        try (var app = new SpringApplicationBuilder(OrderReceiptAfterCommit.class)
                .web(WebApplicationType.NONE).bannerMode(Banner.Mode.OFF)
                .logStartupInfo(false).run(args)) {
            var db = app.getBean(JdbcTemplate.class);
            var tx = app.getBean(TransactionTemplate.class);
            db.execute("CREATE TABLE orders (id INTEGER PRIMARY KEY)");

            tx.executeWithoutResult(status -> placeOrder(db, app, 101));
            tx.executeWithoutResult(status -> {
                placeOrder(db, app, 102);
                status.setRollbackOnly(); // Simulate a cancellation before commit.
            });

            System.out.println("Stored orders: " + db.queryForList(
                    "SELECT id FROM orders ORDER BY id", Integer.class));
            // Expected: one receipt for 101 and stored orders [101].
        }
    }
}
