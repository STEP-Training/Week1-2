import java.util.*;

class TrieNode {
    Map<Character, TrieNode> children = new HashMap<>();
    boolean isEndOfWord;
    int frequency; // frequency of the query
}

public class Problem7 {
    private TrieNode root;
    private Map<String, Integer> globalFrequency; // HashMap for quick frequency updates

    public Problem7() {
        root = new TrieNode();
        globalFrequency = new HashMap<>();
    }

    // Insert or update query frequency
    public void insert(String query) {
        TrieNode node = root;
        for (char c : query.toCharArray()) {
            node.children.putIfAbsent(c, new TrieNode());
            node = node.children.get(c);
        }
        node.isEndOfWord = true;
        node.frequency++;
        globalFrequency.put(query, globalFrequency.getOrDefault(query, 0) + 1);
    }

    // Get top 10 suggestions for a prefix
    public List<String> search(String prefix) {
        TrieNode node = root;
        for (char c : prefix.toCharArray()) {
            if (!node.children.containsKey(c)) {
                return Collections.emptyList();
            }
            node = node.children.get(c);
        }

        // DFS to collect all queries under this prefix
        List<String> results = new ArrayList<>();
        dfs(node, new StringBuilder(prefix), results);

        // Sort by frequency (descending)
        results.sort((a, b) -> globalFrequency.get(b) - globalFrequency.get(a));

        // Return top 10
        return results.size() > 10 ? results.subList(0, 10) : results;
    }

    private void dfs(TrieNode node, StringBuilder prefix, List<String> results) {
        if (node.isEndOfWord) {
            results.add(prefix.toString());
        }
        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            prefix.append(entry.getKey());
            dfs(entry.getValue(), prefix, results);
            prefix.deleteCharAt(prefix.length() - 1);
        }
    }

    // Update frequency when a query is searched again
    public void updateFrequency(String query) {
        insert(query);
        System.out.println("Updated frequency for \"" + query + "\": " + globalFrequency.get(query));
    }

    public static void main(String[] args) {
        Problem7 autocomplete = new Problem7();

        // Insert sample queries
        autocomplete.insert("java tutorial");
        autocomplete.insert("javascript");
        autocomplete.insert("java download");
        autocomplete.insert("java 21 features");
        autocomplete.insert("java 33 features");
        autocomplete.insert("java 21 features");

        // Search prefix
        System.out.println("Suggestions for prefix 'jav':");
        List<String> suggestions = autocomplete.search("jav");
        for (String s : suggestions) {
            System.out.println(s + " (" + autocomplete.globalFrequency.get(s) + " searches)");
        }

        // Update frequency
        autocomplete.updateFrequency("java 21 features");
    }
}
