package com.example.recommendation.data;

import java.util.List;
import java.util.Map;

// Extensible interface for co-purchase data loading
public interface CoPurchaseDataLoader {
    Map<String, List<String>> getCoPurchaseData();
}
