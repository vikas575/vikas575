import java.util.Arrays;

/**
 * Split a bill in whole paise. Each share differs from the others by at most
 * one paisa. The first participants in the caller's order get the remainder.
 *
 * Run: java SplitBillInPaise.java
 */
public class SplitBillInPaise {
    public static long[] split(long totalPaise, int participants) {
        if (totalPaise < 0) {
            throw new IllegalArgumentException("Bill total must be non-negative");
        }
        if (participants < 1) {
            throw new IllegalArgumentException("At least one participant is required");
        }

        long[] shares = new long[participants];
        Arrays.fill(shares, totalPaise / participants);
        int extraPaise = (int) (totalPaise % participants);
        for (int i = 0; i < extraPaise; i++) {
            shares[i]++;
        }
        return shares;
    }

    public static void main(String[] args) {
        // Rs 100.00 across three people: Rs 33.34, Rs 33.33, Rs 33.33.
        System.out.println(Arrays.toString(split(10_000, 3)));
        // With two paise across three people, the last participant owes zero.
        System.out.println(Arrays.toString(split(2, 3)));
    }
}
