
package com.example.recommendation.ranking;
import org.springframework.stereotype.Component;
import java.util.*;
@Component("frequency")
public class FrequencyRankingStrategy implements RankingStrategy {
    // Frequency-based Ranking Implementation:
    // 1. For each purchased product, collect its list of co-purchased products.
    // 2. Count the occurrence of each candidate recommendation.
    // 3. Remove all products already purchased by the user.
    // 4. Sort remaining items by descending frequency and alphabetically if tied.
    // 5. Return top N recommendations.
    // (Implementation to be added)
    @Override
    public List<String> rank(Map<String, List<String>> coPurchaseData, List<String> purchasedProducts, int n) {
        Map<String, Integer> freqMap = new HashMap<>();
        for (String product : purchasedProducts) {
            List<String> coPurchased = coPurchaseData.getOrDefault(product, Collections.emptyList());
            for (String item : coPurchased) {
                freqMap.put(item, freqMap.getOrDefault(item, 0) + 1);
            }
        }
        for (String product : purchasedProducts) {
            freqMap.remove(product);
        }
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(freqMap.entrySet());
        sorted.sort((a, b) -> {
            int comp = b.getValue().compareTo(a.getValue());
            if (comp == 0) {
                return a.getKey().compareTo(b.getKey());
            }
            return comp;
        });
        List<String> result = new ArrayList<>();
        for (int i = 0; i < Math.min(n, sorted.size()); i++) {
            result.add(sorted.get(i).getKey());
        }
        return result;
    }
}
