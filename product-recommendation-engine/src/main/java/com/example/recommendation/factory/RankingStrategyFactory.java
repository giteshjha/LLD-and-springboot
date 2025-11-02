package com.example.recommendation.factory;


import com.example.recommendation.ranking.RankingStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class RankingStrategyFactory {

    private static final String DEFAULT_STRATEGY = "frequency";
    private final Map<String, RankingStrategy> strategies;

    @Autowired
    public RankingStrategyFactory(Map<String, RankingStrategy> strategies) {
        this.strategies = strategies;
    }

    public RankingStrategy getStrategy(String type) {
        // Use default if null or empty
        if (type == null || type.isEmpty()) {
            type = DEFAULT_STRATEGY;
        }
        RankingStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown strategy type: '" + type + "'. Available types: " + strategies.keySet());
        }
        return strategy;
    }
    
    public String getDefaultStrategyType() {
        return DEFAULT_STRATEGY;
    }
}
