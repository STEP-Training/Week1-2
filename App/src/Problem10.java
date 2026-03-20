import java.util.*;

class VideoData {
    String videoId;
    String content;

    public VideoData(String videoId, String content) {
        this.videoId = videoId;
        this.content = content;
    }
}

// LRU Cache using LinkedHashMap
class LRUCache<K, V> extends LinkedHashMap<K, V> {
    private final int capacity;

    public LRUCache(int capacity) {
        super(capacity, 0.75f, true); // access-order
        this.capacity = capacity;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > capacity;
    }
}

public class Problem10 {
    private LRUCache<String, VideoData> L1;
    private LRUCache<String, VideoData> L2;
    private Map<String, VideoData> L3; // Database

    // Stats
    private int L1Hits = 0, L1Miss = 0;
    private int L2Hits = 0, L2Miss = 0;
    private int L3Hits = 0;
    private double L1Time = 0.5, L2Time = 5, L3Time = 150; // ms

    public Problem10() {
        L1 = new LRUCache<>(10000);
        L2 = new LRUCache<>(100000);
        L3 = new HashMap<>();
    }

    // Simulate database load
    public void loadDatabase(List<VideoData> videos) {
        for (VideoData v : videos) {
            L3.put(v.videoId, v);
        }
    }

    public VideoData getVideo(String videoId) {
        // L1 Cache
        if (L1.containsKey(videoId)) {
            L1Hits++;
            System.out.println("→ L1 Cache HIT (" + L1Time + "ms)");
            return L1.get(videoId);
        } else {
            L1Miss++;
            System.out.println("→ L1 Cache MISS (" + L1Time + "ms)");
        }

        // L2 Cache
        if (L2.containsKey(videoId)) {
            L2Hits++;
            System.out.println("→ L2 Cache HIT (" + L2Time + "ms)");
            VideoData data = L2.get(videoId);
            // Promote to L1
            L1.put(videoId, data);
            System.out.println("→ Promoted to L1");
            return data;
        } else {
            L2Miss++;
            System.out.println("→ L2 Cache MISS (" + L2Time + "ms)");
        }

        // L3 Database
        if (L3.containsKey(videoId)) {
            L3Hits++;
            System.out.println("→ L3 Database HIT (" + L3Time + "ms)");
            VideoData data = L3.get(videoId);
            // Add to L2
            L2.put(videoId, data);
            System.out.println("→ Added to L2 (access count: 1)");
            return data;
        }

        System.out.println("Video not found!");
        return null;
    }

    public void getStatistics() {
        int totalRequests = L1Hits + L1Miss;
        double L1HitRate = totalRequests == 0 ? 0 : (L1Hits * 100.0 / totalRequests);
        double L2HitRate = (L2Hits * 100.0 / (L2Hits + L2Miss));
        double L3HitRate = (L3Hits * 100.0 / (L1Hits + L1Miss));

        double overallHitRate = (L1Hits + L2Hits + L3Hits) * 100.0 / (L1Hits + L1Miss);
        double avgTime = (L1Hits * L1Time + L2Hits * L2Time + L3Hits * L3Time) /
                (double)(L1Hits + L2Hits + L3Hits);

        System.out.println("getStatistics() →");
        System.out.println("L1: Hit Rate " + String.format("%.1f", L1HitRate) + "%, Avg Time: " + L1Time + "ms");
        System.out.println("L2: Hit Rate " + String.format("%.1f", L2HitRate) + "%, Avg Time: " + L2Time + "ms");
        System.out.println("L3: Hit Rate " + String.format("%.1f", L3HitRate) + "%, Avg Time: " + L3Time + "ms");
        System.out.println("Overall: Hit Rate " + String.format("%.1f", overallHitRate) + "%, Avg Time: " + String.format("%.1f", avgTime) + "ms");
    }

    // Demo
    public static void main(String[] args) {
        Problem10 cacheSystem = new Problem10();

        // Load database
        cacheSystem.loadDatabase(Arrays.asList(
                new VideoData("video_123", "Popular video content"),
                new VideoData("video_999", "Rare video content")
        ));

        System.out.println("getVideo(\"video_123\")");
        cacheSystem.getVideo("video_123"); // L1 miss, L2 miss, L3 hit → added to L2

        System.out.println("\ngetVideo(\"video_123\") [second request]");
        cacheSystem.getVideo("video_123"); // L1 miss, L2 hit → promoted to L1

        System.out.println("\ngetVideo(\"video_123\") [third request]");
        cacheSystem.getVideo("video_123"); // L1 hit

        System.out.println("\ngetVideo(\"video_999\")");
        cacheSystem.getVideo("video_999"); // L1 miss, L2 miss, L3 hit → added to L2

        System.out.println();
        cacheSystem.getStatistics();
    }
}
