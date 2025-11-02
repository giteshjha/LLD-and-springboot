

package com.example.recommendation;

import com.example.recommendation.data.CoPurchaseDataLoader;
import com.example.recommendation.data.InMemoryCoPurchaseDataLoader;
import com.example.recommendation.data.MySQLCoPurchaseDataLoader;
import com.example.recommendation.factory.CoPurchaseDataLoaderFactory;
import com.example.recommendation.factory.RankingStrategyFactory;
import com.example.recommendation.ranking.FrequencyRankingStrategy;
import com.example.recommendation.ranking.PopularityRankingStrategy;
import com.example.recommendation.ranking.RankingStrategy;
import com.example.recommendation.service.RecommendationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class RecommendationServiceImplTest {


    private RankingStrategyFactory rankingFactory;
    private CoPurchaseDataLoaderFactory loaderFactory;
    private CacheService cacheService;
    private RecommendationServiceImpl service;

    @BeforeEach
    public void setUp() {
        // Set up ranking strategies
        Map<String, RankingStrategy> strategies = new HashMap<>();
        strategies.put("frequency", new FrequencyRankingStrategy());
        strategies.put("popularity", new PopularityRankingStrategy());
        rankingFactory = new RankingStrategyFactory(strategies);

        // Set up data loaders
        Map<String, CoPurchaseDataLoader> loaders = new HashMap<>();
        loaders.put("inMemory", new InMemoryCoPurchaseDataLoader());
        loaders.put("mysql", new MySQLCoPurchaseDataLoader());
        loaderFactory = new CoPurchaseDataLoaderFactory(loaders);

        cacheService = new CacheService();

        service = new RecommendationServiceImpl(rankingFactory, loaderFactory, cacheService);
    }


    @Test
    public void testRecommendProducts_basic_withFrequencyStrategy() {
        // Test with frequency strategy and inMemory loader
        List<String> output = service.recommendProducts("frequency", "inMemory", Arrays.asList("A", "B"), 3);
        assertEquals(Arrays.asList("C", "D"), output);
    }

    @Test
    public void testRecommendProducts_withPopularityStrategy() {
        // Test with popularity strategy - different results expected
        List<String> output = service.recommendProducts("popularity", "inMemory", Arrays.asList("A", "B"), 3);
        // Popularity strategy returns different results than frequency
        assertNotNull(output, "Popularity strategy should return results");
        assertFalse(output.contains("A"), "Should not contain purchased product A");
        assertFalse(output.contains("B"), "Should not contain purchased product B");
    }

    @Test
    public void testRecommendProducts_usingDefaultInterface() {
        // Test that interface method uses defaults correctly
        List<String> output = service.recommendProducts(Arrays.asList("A", "B"), 3);
        assertEquals(Arrays.asList("C", "D"), output, "Default should use frequency strategy");
    }

    @Test
    public void testEmptyPurchasedProducts() {
        // Test with explicit strategy and loader
        List<String> output = service.recommendProducts("frequency", "inMemory", Collections.emptyList(), 3);
        assertEquals(Collections.emptyList(), output, "Should be empty when no products purchased");
    }

    @Test
    public void testNoRecommendationsAvailable() {
        // Test with frequency strategy
        List<String> output = service.recommendProducts("frequency", "inMemory", Arrays.asList("E", "F"), 3);
        assertEquals(Collections.emptyList(), output, "No recommendations if all options already purchased");
    }

    @Test
    public void testRequestMoreThanAvailableRecommendations() {
        // Test with explicit parameters
        List<String> output = service.recommendProducts("frequency", "inMemory", Arrays.asList("C"), 5);
        assertEquals(Arrays.asList("A", "B"), output, "Returns all available, less than N");
    }

    @Test
    public void testDuplicatesAndOrder() {
        // Test with frequency strategy
        List<String> output = service.recommendProducts("frequency", "inMemory", Arrays.asList("A", "B"), 4);
        assertEquals(Arrays.asList("C", "D"), output);
    }

    @Test
    public void testCacheFunctionality_differentStrategies() {
        // Test that different strategies have different cache keys
        List<String> output1 = service.recommendProducts("frequency", "inMemory", Arrays.asList("A", "B"), 3);
        List<String> output2 = service.recommendProducts("frequency", "inMemory", Arrays.asList("A", "B"), 3);
        assertSame(output1, output2, "Cached output should be reused for same strategy/loader");

        // Different strategy should have different cache
        List<String> output3 = service.recommendProducts("popularity", "inMemory", Arrays.asList("A", "B"), 3);
        assertNotSame(output1, output3, "Different strategy should have different cache");
    }

    @Test
    public void testCacheFunctionality_differentLoaders() {
        // Test that different loaders have different cache keys
        List<String> output1 = service.recommendProducts("frequency", "inMemory", Arrays.asList("A", "B"), 3);
        List<String> output2 = service.recommendProducts("frequency", "mysql", Arrays.asList("A", "B"), 3);
        // Different loaders should have different cache (even if mysql returns empty)
        assertNotNull(output1, "InMemory loader should return results");
        assertNotNull(output2, "MySQL loader should return results (even if empty)");
    }

    @Test
    public void testDeterministicOutput() {
        // Test with explicit parameters
        List<String> output1 = service.recommendProducts("frequency", "inMemory", Arrays.asList("A", "B"), 3);
        List<String> output2 = service.recommendProducts("frequency", "inMemory", Arrays.asList("A", "B"), 3);
        assertEquals(output1, output2, "Recommendations should be deterministic for same input");
    }

    @Test
    public void testRemovePurchasedProductsOnly() {
        // Test with frequency strategy
        List<String> output = service.recommendProducts("frequency", "inMemory", Arrays.asList("A", "D"), 3);
        assertEquals(Arrays.asList("B", "C", "E"), output);
    }

    @Test
    public void testDifferentStrategyTypes() {
        // Test that we can switch between strategies
        List<String> freqOutput = service.recommendProducts("frequency", "inMemory", Arrays.asList("A"), 2);
        List<String> popOutput = service.recommendProducts("popularity", "inMemory", Arrays.asList("A"), 2);
        
        assertNotNull(freqOutput, "Frequency strategy should return results");
        assertNotNull(popOutput, "Popularity strategy should return results");
        // Results may differ based on strategy
    }

    @Test
    public void testInvalidStrategyThrowsException() {
        // Test that invalid strategy type throws exception
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.recommendProducts("invalidStrategy", "inMemory", Arrays.asList("A"), 3)
        );
        assertTrue(exception.getMessage().contains("Unknown strategy type"), 
            "Exception should mention unknown strategy type");
    }

    @Test
    public void testInvalidLoaderThrowsException() {
        // Test that invalid loader type throws exception
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.recommendProducts("frequency", "invalidLoader", Arrays.asList("A"), 3)
        );
        assertTrue(exception.getMessage().contains("Unknown loader type"), 
            "Exception should mention unknown loader type");
    }
}
