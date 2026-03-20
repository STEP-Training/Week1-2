import java.util.*;

public class Problem4 {
    // Map of n-gram -> set of document IDs containing that n-gram
    private Map<String, Set<String>> nGramIndex = new HashMap<>();
    private Map<String, List<String>> documents = new HashMap<>();

    // Break text into n-grams (sequence of n words)
    public List<String> extractNGrams(String text, int n) {
        String[] words = text.split("\\s+");
        List<String> nGrams = new ArrayList<>();
        for (int i = 0; i <= words.length - n; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < n; j++) {
                sb.append(words[i + j]).append(" ");
            }
            nGrams.add(sb.toString().trim());
        }
        return nGrams;
    }

    // Index a document into the n-gram table
    public void indexDocument(String docId, String text, int n) {
        List<String> nGrams = extractNGrams(text, n);
        documents.put(docId, nGrams);
        for (String gram : nGrams) {
            nGramIndex.computeIfAbsent(gram, k -> new HashSet<>()).add(docId);
        }
    }

    // Analyze similarity of a new document against indexed ones
    public void analyzeDocument(String docId, String text, int n) {
        List<String> nGrams = extractNGrams(text, n);
        System.out.println("analyzeDocument(\"" + docId + "\")");
        System.out.println("→ Extracted " + nGrams.size() + " n-grams");

        Map<String, Integer> matches = new HashMap<>();
        for (String gram : nGrams) {
            for (String otherDoc : nGramIndex.getOrDefault(gram, Set.of())) {
                if (!otherDoc.equals(docId)) {
                    matches.put(otherDoc, matches.getOrDefault(otherDoc, 0) + 1);
                }
            }
        }

        for (Map.Entry<String, Integer> entry : matches.entrySet()) {
            int matchCount = entry.getValue();
            double similarity = (matchCount * 100.0) / nGrams.size();
            System.out.println("→ Found " + matchCount + " matching n-grams with \"" + entry.getKey() + "\"");

            if (similarity >= 80) {
                System.out.println("→ Similarity: " + String.format("%.1f", similarity) + "% (PLAGIARISM DETECTED)");
            } else if (similarity >= 10) {
                System.out.println("→ Similarity: " + String.format("%.1f", similarity) + "% (suspicious)");
            } else {
                System.out.println("→ Similarity: " + String.format("%.1f", similarity) + "%");
            }
        }
    }

    public static void main(String[] args) {
        Problem4 detector = new Problem4();

        // Index existing documents with 7-grams
        detector.indexDocument("essay_089.txt",
                "This is a sample essay with some unique content repeated several times for testing plagiarism detection system",
                7);
        detector.indexDocument("essay_092.txt",
                "This essay contains a lot of repeated text and plagiarism detection example repeated multiple times for similarity check",
                7);

        // Analyze a new document with 7-grams
        String newDoc = "Contains a lot of repeated text and plagiarism detection example repeated multiple times for similarity";
        detector.analyzeDocument("essay_123.txt", newDoc, 7);
    }

}
