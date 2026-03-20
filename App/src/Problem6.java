import java.util.concurrent.ConcurrentHashMap;

class TokenBucket {
    private int tokens;
    private long lastRefillTime;
    private final int maxTokens;
    private final double refillRate; // tokens per millisecond

    public TokenBucket(int maxTokens, int refillIntervalMs) {
        this.maxTokens = maxTokens;
        this.tokens = maxTokens;
        this.lastRefillTime = System.currentTimeMillis();
        this.refillRate = (double) maxTokens / refillIntervalMs;
    }

    public synchronized boolean allowRequest() {
        refill();
        if (tokens > 0) {
            tokens--;
            return true;
        }
        return false;
    }

    private void refill() {
        long now = System.currentTimeMillis();
        long elapsed = now - lastRefillTime;
        int refillTokens = (int) (elapsed * refillRate);
        if (refillTokens > 0) {
            tokens = Math.min(maxTokens, tokens + refillTokens);
            lastRefillTime = now;
        }
    }

    public int getRemainingTokens() {
        refill();
        return tokens;
    }
}

public class Problem6 {
    private final ConcurrentHashMap<String, TokenBucket> clientBuckets = new ConcurrentHashMap<>();
    private final int maxTokens = 1000;
    private final int refillIntervalMs = 3600 * 1000; // 1 hour

    public boolean checkRateLimit(String clientId) {
        clientBuckets.putIfAbsent(clientId, new TokenBucket(maxTokens, refillIntervalMs));
        TokenBucket bucket = clientBuckets.get(clientId);
        boolean allowed = bucket.allowRequest();
        if (allowed) {
            System.out.println("Allowed (" + bucket.getRemainingTokens() + " requests remaining)");
        } else {
            long retryAfter = refillIntervalMs / maxTokens; // average ms per token
            System.out.println("Denied (0 requests remaining, retry after " + retryAfter / 1000 + "s)");
        }
        return allowed;
    }

    public void getRateLimitStatus(String clientId) {
        TokenBucket bucket = clientBuckets.get(clientId);
        if (bucket == null) {
            System.out.println("Client not found");
            return;
        }
        int used = maxTokens - bucket.getRemainingTokens();
        long resetTime = System.currentTimeMillis() + refillIntervalMs;
        System.out.println("{used: " + used + ", limit: " + maxTokens + ", reset: " + resetTime + "}");
    }

    public static void main(String[] args) {
        Problem6 limiter = new Problem6();

        // Simulate 20 requests
        for (int i = 0; i < 1005; i++) {
            boolean allowed = limiter.checkRateLimit("abc123");
            if (!allowed) {
                System.out.println("Request " + (i+1) + " denied.");
            }
        }

        limiter.getRateLimitStatus("abc123");
    }


}
