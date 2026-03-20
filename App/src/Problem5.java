import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

class Problem5 {
    private Map<String, Integer> pageViews = new ConcurrentHashMap<>();
    private Map<String, Set<String>> uniqueVisitors = new ConcurrentHashMap<>();
    private Map<String, Integer> trafficSources = new ConcurrentHashMap<>();

    public void processEvent(Map<String, String> event) {
        String url = event.get("url");
        String userId = event.get("userId");
        String source = event.get("source");

        pageViews.put(url, pageViews.getOrDefault(url, 0) + 1);

        uniqueVisitors.putIfAbsent(url, new HashSet<>());
        uniqueVisitors.get(url).add(userId);

        trafficSources.put(source, trafficSources.getOrDefault(source, 0) + 1);
    }

    public List<String> getTopPages(int n) {
        PriorityQueue<Map.Entry<String, Integer>> pq =
                new PriorityQueue<>(Map.Entry.comparingByValue());

        for (Map.Entry<String, Integer> entry : pageViews.entrySet()) {
            pq.offer(entry);
            if (pq.size() > n) pq.poll();
        }

        List<String> result = new ArrayList<>();
        while (!pq.isEmpty()) {
            Map.Entry<String, Integer> entry = pq.poll();
            String url = entry.getKey();
            int views = entry.getValue();
            int uniques = uniqueVisitors.getOrDefault(url, Collections.emptySet()).size();
            result.add(url + " - " + views + " views (" + uniques + " unique)");
        }
        Collections.reverse(result);
        return result;
    }

    public Map<String, String> getTrafficSourcePercentages() {
        Map<String, String> percentages = new LinkedHashMap<>();
        int total = trafficSources.values().stream().mapToInt(Integer::intValue).sum();
        for (Map.Entry<String, Integer> entry : trafficSources.entrySet()) {
            double percent = (total == 0) ? 0.0 : (100.0 * entry.getValue() / total);
            percentages.put(entry.getKey(), String.format("%.1f%%", percent));
        }
        return percentages;
    }

    public void getDashboard() {
        System.out.println("Top Pages:");
        int rank = 1;
        for (String page : getTopPages(10)) {
            System.out.println(rank++ + ". " + page);
        }

        System.out.println("\nTraffic Sources:");
        for (Map.Entry<String, String> entry : getTrafficSourcePercentages().entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
    }

    public static void main(String[] args) {
        Problem5 analytics = new Problem5();

        // Sample input events
        analytics.processEvent(Map.of("url", "/article/breaking-news", "userId", "user_123", "source", "google"));
        analytics.processEvent(Map.of("url", "/article/breaking-news", "userId", "user_456", "source", "facebook"));
        analytics.processEvent(Map.of("url", "/sports/championship", "userId", "user_123", "source", "direct"));
        analytics.processEvent(Map.of("url", "/sports/championship", "userId", "user_789", "source", "google"));
        analytics.processEvent(Map.of("url", "/article/breaking-news", "userId", "user_999", "source", "google"));

        // Dashboard snapshot
        analytics.getDashboard();
    }
}
