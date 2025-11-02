package com.example.recommendation.data;

import com.example.recommendation.data.CoPurchaseDataLoader;
import org.springframework.stereotype.Component;
import java.util.*;

@Component("inMemory")
public class InMemoryCoPurchaseDataLoader implements CoPurchaseDataLoader {
    @Override
    public Map<String, List<String>> getCoPurchaseData() {
        // In-memory hardcoded data for demonstration/test
        Map<String, List<String>> coPurchaseData = new HashMap<>();
        coPurchaseData.put("A", Arrays.asList("B", "C"));
        coPurchaseData.put("B", Arrays.asList("A", "C", "D"));
        coPurchaseData.put("C", Arrays.asList("A", "B"));
        coPurchaseData.put("D", Arrays.asList("B", "E"));
        coPurchaseData.put("E", Arrays.asList("F"));
        coPurchaseData.put("F", Arrays.asList("E"));
        return coPurchaseData;
    }
}
