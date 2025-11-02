package com.example.recommendation.service;

import java.util.*;
import com.example.recommendation.CacheService;
import com.example.recommendation.data.CoPurchaseDataLoader;
import com.example.recommendation.factory.CoPurchaseDataLoaderFactory;
import com.example.recommendation.ranking.RankingStrategy;
import com.example.recommendation.factory.RankingStrategyFactory;
import org.springframework.stereotype.Service;

/**
 * Recommendation service now using factory pattern for strategy and data loader.
 */
@Service
public class RecommendationServiceImpl implements RecommendationService {
    private final RankingStrategyFactory rankingFactory;
    private final CoPurchaseDataLoaderFactory loaderFactory;
    private final CacheService cacheService;

    // Uses factories for dynamic selection
    public RecommendationServiceImpl(
            RankingStrategyFactory rankingFactory,
            CoPurchaseDataLoaderFactory loaderFactory,
            CacheService cacheService) {
        this.rankingFactory = rankingFactory;
        this.loaderFactory = loaderFactory;
        this.cacheService = cacheService;
    }

    @Override
    public List<String> recommendProducts(List<String> purchasedProducts, int n) {
        // Use factory defaults - service layer provides defaults, factories are strict
        return recommendProducts(rankingFactory.getDefaultStrategyType(), loaderFactory.getDefaultLoaderType(), purchasedProducts, n);
    }

    @Override
    // Overloaded method for dynamic selection
    public List<String> recommendProducts(String strategyType, String loaderType, List<String> purchasedProducts, int n) {
        // Factories handle null/empty by using defaults
        // Normalize null/empty to defaults for consistent cache keys
        String actualStrategyType = (strategyType == null || strategyType.isEmpty()) 
            ? rankingFactory.getDefaultStrategyType() 
            : strategyType;
        String actualLoaderType = (loaderType == null || loaderType.isEmpty()) 
            ? loaderFactory.getDefaultLoaderType() 
            : loaderType;
        
        String cacheKey = actualStrategyType + "|" + actualLoaderType + "|" + purchasedProducts.toString() + "|" + n;
        if (cacheService.contains(cacheKey)) {
            return cacheService.get(cacheKey);
        }
        // Factories will use defaults if null/empty, or throw IllegalArgumentException if type is invalid
        RankingStrategy strategy = rankingFactory.getStrategy(strategyType);
        CoPurchaseDataLoader loader = loaderFactory.getLoader(loaderType);
        Map<String, List<String>> coPurchaseData = loader.getCoPurchaseData();

        List<String> recommended = strategy.rank(coPurchaseData, purchasedProducts, n);
        cacheService.put(cacheKey, recommended);
        return recommended;
    }
}
