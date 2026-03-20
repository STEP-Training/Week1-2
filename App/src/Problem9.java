import java.util.*;

class Transaction {
    int id;
    int amount;
    String merchant;
    String account;
    long timestamp; // in ms

    public Transaction(int id, int amount, String merchant, String account, String time) {
        this.id = id;
        this.amount = amount;
        this.merchant = merchant;
        this.account = account;
        this.timestamp = parseTime(time);
    }

    private long parseTime(String time) {
        String[] parts = time.split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);
        return (hours * 60L + minutes) * 60 * 1000;
    }
}

public class Problem9 {
    private List<Transaction> transactions = new ArrayList<>();

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    // Classic Two-Sum
    public List<int[]> findTwoSum(int target) {
        Map<Integer, Transaction> map = new HashMap<>();
        List<int[]> result = new ArrayList<>();
        for (Transaction t : transactions) {
            int complement = target - t.amount;
            if (map.containsKey(complement)) {
                result.add(new int[]{map.get(complement).id, t.id});
            }
            map.put(t.amount, t);
        }
        return result;
    }

    // Duplicate detection
    public List<Map<String, Object>> detectDuplicates() {
        Map<String, Map<Integer, Set<String>>> map = new HashMap<>();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Transaction t : transactions) {
            map.putIfAbsent(t.merchant, new HashMap<>());
            Map<Integer, Set<String>> amtMap = map.get(t.merchant);
            amtMap.putIfAbsent(t.amount, new HashSet<>());
            amtMap.get(t.amount).add(t.account);
        }
        for (String merchant : map.keySet()) {
            for (Map.Entry<Integer, Set<String>> entry : map.get(merchant).entrySet()) {
                if (entry.getValue().size() > 1) {
                    Map<String, Object> dup = new HashMap<>();
                    dup.put("amount", entry.getKey());
                    dup.put("merchant", merchant);
                    dup.put("accounts", entry.getValue());
                    result.add(dup);
                }
            }
        }
        return result;
    }

    // K-Sum
    public List<List<Integer>> findKSum(int k, int target) {
        List<List<Integer>> result = new ArrayList<>();
        backtrack(transactions, k, target, 0, new ArrayList<>(), result);
        return result;
    }

    private void backtrack(List<Transaction> trans, int k, int target, int start,
                           List<Integer> current, List<List<Integer>> result) {
        if (k == 0 && target == 0) {
            result.add(new ArrayList<>(current));
            return;
        }
        if (k == 0 || target < 0) return;
        for (int i = start; i < trans.size(); i++) {
            current.add(trans.get(i).id);
            backtrack(trans, k - 1, target - trans.get(i).amount, i + 1, current, result);
            current.remove(current.size() - 1);
        }
    }

    // Demo
    public static void main(String[] args) {
        Problem9 fraudDetector = new Problem9();

        fraudDetector.addTransaction(new Transaction(1, 500, "Store A", "acc1", "10:00"));
        fraudDetector.addTransaction(new Transaction(2, 300, "Store B", "acc2", "10:15"));
        fraudDetector.addTransaction(new Transaction(3, 200, "Store C", "acc3", "10:30"));
        fraudDetector.addTransaction(new Transaction(4, 500, "Store A", "acc2", "11:00"));

        System.out.println("findTwoSum(target=500) →");
        for (int[] pair : fraudDetector.findTwoSum(500)) {
            System.out.println("[(id:" + pair[0] + ", id:" + pair[1] + ")]");
        }

        System.out.println("\ndetectDuplicates() →");
        for (Map<String, Object> dup : fraudDetector.detectDuplicates()) {
            System.out.println(dup);
        }

        System.out.println("\nfindKSum(k=3, target=1000) →");
        for (List<Integer> combo : fraudDetector.findKSum(3, 1000)) {
            System.out.println(combo);
        }
    }
}
