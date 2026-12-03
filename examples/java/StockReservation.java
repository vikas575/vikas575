import java.util.concurrent.Executors;

/**
 * Reserve units of one SKU from a shared in-memory stock count.
 * All callers in this example use the same StockReservation instance in one JVM.
 * Run with Java 21+: java StockReservation.java
 */
public class StockReservation {
    private int available;

    public StockReservation(int initialUnits) {
        if (initialUnits < 0) {
            throw new IllegalArgumentException("Initial units must be non-negative");
        }
        available = initialUnits;
    }

    public synchronized boolean tryReserve(int units) {
        if (units <= 0) {
            throw new IllegalArgumentException("Reservation units must be positive");
        }
        // Hold the same lock from the availability check through the deduction.
        if (units > available) {
            return false;
        }
        available -= units;
        return true;
    }

    public synchronized int availableUnits() {
        return available;
    }

    public static void main(String[] args) throws Exception {
        var stock = new StockReservation(5);
        try (var orders = Executors.newFixedThreadPool(2)) {
            var first = orders.submit(() -> stock.tryReserve(4));
            var second = orders.submit(() -> stock.tryReserve(4));
            int accepted = (first.get() ? 1 : 0) + (second.get() ? 1 : 0);
            System.out.printf("Orders accepted: %d of 2. Units remaining: %d.%n",
                    accepted, stock.availableUnits());
        }
    }
}
