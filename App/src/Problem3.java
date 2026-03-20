import java.util.*;

class DNSEntry {
    String ip;
    long expiryTime;

    DNSEntry(String ip, long ttlSeconds) {
        this.ip = ip;
        this.expiryTime = System.currentTimeMillis() + ttlSeconds * 1000;
    }

    boolean isExpired() {
        return System.currentTimeMillis() > expiryTime;
    }
}

public class Problem3 {
    private Map<String, DNSEntry> cache = new HashMap<>();
    private int hits = 0;
    private int misses = 0;
    private long totalLookupTime = 0;
    private int lookups = 0;

    // Resolve domain with TTL-based cache
    public String resolve(String domain) {
        long start = System.nanoTime();
        DNSEntry entry = cache.get(domain);

        if (entry != null && !entry.isExpired()) {
            hits++;
            long duration = (System.nanoTime() - start) / 1_000_000; // ms
            totalLookupTime += duration;
            lookups++;
            return "resolve(\"" + domain + "\") → Cache HIT → " + entry.ip + " (retrieved in " + duration + "ms)";
        } else {
            misses++;
            String ip = queryUpstream(domain);
            cache.put(domain, new DNSEntry(ip, 300)); // TTL = 300s
            long duration = (System.nanoTime() - start) / 1_000_000; // ms
            totalLookupTime += duration;
            lookups++;
            return "resolve(\"" + domain + "\") → Cache MISS → Query upstream → " + ip + " (TTL: 300s)";
        }
    }

    // Simulate upstream DNS query
    private String queryUpstream(String domain) {
        return "172.217.14." + new Random().nextInt(255);
    }

    // Report cache statistics
    public String getCacheStats() {
        double hitRate = lookups == 0 ? 0 : (hits * 100.0 / lookups);
        double avgTime = lookups == 0 ? 0 : (totalLookupTime * 1.0 / lookups);
        return "getCacheStats() → Hit Rate: " + hitRate + "%, Avg Lookup Time: " + avgTime + "ms";
    }

    // Demo main method
    public static void main(String[] args) throws InterruptedException {
        Problem3 dnsCache = new Problem3();

        // First lookup → MISS
        System.out.println(dnsCache.resolve("google.com"));

        // Immediate second lookup → HIT
        System.out.println(dnsCache.resolve("google.com"));

        // Wait for TTL to expire (simulate 301 seconds)
        System.out.println("...waiting for TTL to expire...");
        Thread.sleep(2000); // shorten for demo, replace with 301000 for real TTL

        // Lookup again → EXPIRED → MISS
        System.out.println(dnsCache.resolve("google.com"));

        // Show stats
        System.out.println(dnsCache.getCacheStats());
    }
}
