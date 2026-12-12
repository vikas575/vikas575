//JAVA 17+
//DEPS org.springframework.boot:spring-boot-autoconfigure:3.5.16
//DEPS org.springframework:spring-jdbc:6.2.19
//DEPS com.h2database:h2:2.3.232

import java.util.List;

import org.springframework.boot.Banner;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Run: jbang WalletTransferRollback.java
 * Uses an in-memory H2 database. Amounts and balances are in paise.
 */
@SpringBootConfiguration
@EnableAutoConfiguration
public class WalletTransferRollback {
    static void transfer(JdbcTemplate db, TransactionTemplate tx, int from, int to, long paise) {
        if (paise <= 0 || from == to) {
            throw new IllegalArgumentException("Use a positive amount and two different wallets");
        }
        tx.executeWithoutResult(status -> {
            int debited = db.update("""
                    UPDATE wallet SET balance = balance - ?
                    WHERE id = ? AND balance >= ?
                    """, paise, from, paise);
            if (debited != 1) {
                throw new IllegalStateException("Sender missing or balance too low");
            }
            int credited = db.update("UPDATE wallet SET balance = balance + ? WHERE id = ?", paise, to);
            if (credited != 1) {
                // Throw inside the callback so Spring also rolls back the earlier debit.
                throw new IllegalStateException("Recipient missing");
            }
        });
    }

    public static void main(String[] args) {
        try (var app = new SpringApplicationBuilder(WalletTransferRollback.class)
                .web(WebApplicationType.NONE).bannerMode(Banner.Mode.OFF)
                .logStartupInfo(false).run(args)) {
            var db = app.getBean(JdbcTemplate.class);
            var tx = app.getBean(TransactionTemplate.class);
            db.execute("CREATE TABLE wallet (id INTEGER PRIMARY KEY, balance BIGINT NOT NULL CHECK (balance >= 0))");
            db.update("INSERT INTO wallet (id, balance) VALUES (1, 10000), (2, 0)");

            transfer(db, tx, 1, 2, 2500);
            System.out.println("After commit: " + balances(db)); // [7500, 2500]
            try {
                transfer(db, tx, 1, 99, 1000);
            } catch (IllegalStateException expected) {
                System.out.println(expected.getMessage()); // Recipient missing
            }
            System.out.println("After failed transfer: " + balances(db)); // [7500, 2500]
        }
    }

    private static List<Long> balances(JdbcTemplate db) {
        return db.queryForList("SELECT balance FROM wallet ORDER BY id", Long.class);
    }
}
