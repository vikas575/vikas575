import java.util.ArrayList;
import java.util.List;

/**
 * Split order IDs into batches for a service that limits IDs per request.
 * Run: java BatchOrderIds.java
 */
public class BatchOrderIds {
    public static List<List<String>> batch(List<String> orderIds, int maxIdsPerRequest) {
        if (maxIdsPerRequest < 1) {
            throw new IllegalArgumentException("Each request must allow at least one ID");
        }

        // Take one immutable snapshot so queued batches survive changes to the input list.
        List<String> ids = List.copyOf(orderIds);
        List<List<String>> batches = new ArrayList<>();
        int start = 0;
        while (start < ids.size()) {
            int count = Math.min(maxIdsPerRequest, ids.size() - start);
            int end = start + count;
            batches.add(ids.subList(start, end));
            start = end;
        }
        return List.copyOf(batches);
    }

    public static void main(String[] args) {
        var ids = new ArrayList<>(List.of("A", "B", "C", "D", "E"));
        var queued = batch(ids, 2);
        ids.clear();
        System.out.println(queued); // [[A, B], [C, D], [E]]
    }
}
