import java.util.Arrays;

/**
 * Find the nearest-rank 95th percentile of one collection window's request latencies.
 * Run with: java RequestLatencyP95.java
 */
public class RequestLatencyP95 {
    public static long p95Millis(long... samplesMillis) {
        if (samplesMillis.length == 0) {
            throw new IllegalArgumentException("At least one request latency is required");
        }

        long[] sorted = samplesMillis.clone();
        Arrays.sort(sorted);
        if (sorted[0] < 0) {
            throw new IllegalArgumentException("Request latency must be nonnegative");
        }

        // Round 95% of the sample count up to a one-based rank.
        int rank = (int) ((95L * sorted.length + 99) / 100);
        return sorted[rank - 1];
    }

    public static void main(String[] args) {
        long[] requestMillis = {
            45, 38, 51, 44, 240, 36, 47, 39, 55, 50,
            42, 61, 58, 41, 48, 37, 53, 46, 40, 1800
        };

        // Of these 20 requests, 19 finished within 240 ms.
        System.out.println("p95 = " + p95Millis(requestMillis) + " ms");
    }
}
