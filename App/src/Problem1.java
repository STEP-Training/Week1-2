import java.util.*;

public class Problem1 {
    private Map<String, Integer> users = new HashMap<>();
    private Map<String, Integer> attempts = new HashMap<>();

    // Check if username is available
    public boolean checkAvailability(String username) {
        attempts.put(username, attempts.getOrDefault(username, 0) + 1);
        return !users.containsKey(username);
    }

    // Register a new user
    public void registerUser(String username, int userId) {
        users.put(username, userId);
    }

    // Suggest alternatives if taken
    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        suggestions.add(username + "1");
        suggestions.add(username + "2");
        suggestions.add(username.replace("_", "."));
        return suggestions;
    }

    // Get most attempted username
    public String getMostAttempted() {
        return attempts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElse(null);
    }

    // Demo main method
    public static void main(String[] args) {
        Problem1 checker = new Problem1();

        // Register some users
        checker.registerUser("john_doe", 101);
        checker.registerUser("admin", 102);

        // Check availability
        System.out.println("john_doe available? " + checker.checkAvailability("john_doe")); // false
        System.out.println("jane_smith available? " + checker.checkAvailability("jane_smith")); // true

        // Suggest alternatives
        System.out.println("Suggestions for john_doe: " + checker.suggestAlternatives("john_doe"));

        // Attempt multiple times
        checker.checkAvailability("admin");
        checker.checkAvailability("admin");
        checker.checkAvailability("admin");

        // Most attempted
        System.out.println("Most attempted username: " + checker.getMostAttempted());
    }
}
