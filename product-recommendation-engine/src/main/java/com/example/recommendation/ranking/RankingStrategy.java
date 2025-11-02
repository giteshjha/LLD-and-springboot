
package com.example.recommendation.ranking;
import java.util.List;
import java.util.Map;
public interface RankingStrategy {
    List<String> rank(Map<String, List<String>> coPurchaseData, List<String> purchasedProducts, int n);
}
