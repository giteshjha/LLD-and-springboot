package com.example.recommendation.ranking;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Popularity-based ranking strategy (Dummy Implementation).
 * In a real-world scenario, it can rank products by overall popularity
 * (e.g. products most frequently bought by all users).
 */
@Component("popularity")
public class PopularityRankingStrategy implements RankingStrategy {

    @Override
    public List<String> rank(Map<String, List<String>> coPurchaseData, List<String> purchasedProducts, int n) {
        // Dummy implementation: Returns the first N products (excluding user's purchases)
        // In production, calculate global popularity across all items.
        // Use for demonstration/testing strategy extensibility.
        for (String purchased : purchasedProducts) {
            coPurchaseData.remove(purchased);
        }
        List<String> result = new java.util.ArrayList<>();
        for (String key : coPurchaseData.keySet()) {
            if (result.size() < n) {
                result.add(key);
            }
        }
        return result;
    }
}
