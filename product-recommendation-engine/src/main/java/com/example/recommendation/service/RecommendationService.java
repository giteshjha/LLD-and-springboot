
package com.example.recommendation.service;
import java.util.List;

public interface RecommendationService {
    /**
     * Get product recommendations using default strategy and loader.
     * @param purchasedProducts list of purchased products
     * @param n number of recommendations to return
     * @return list of recommended products
     */
    List<String> recommendProducts(List<String> purchasedProducts, int n);
    
    /**
     * Get product recommendations with configurable strategy and loader.
     * @param strategyType strategy type ("frequency", "popularity", etc.)
     * @param loaderType loader type ("inMemory", "mysql", etc.)
     * @param purchasedProducts list of purchased products
     * @param n number of recommendations to return
     * @return list of recommended products
     */
    List<String> recommendProducts(String strategyType, String loaderType, List<String> purchasedProducts, int n);
}
