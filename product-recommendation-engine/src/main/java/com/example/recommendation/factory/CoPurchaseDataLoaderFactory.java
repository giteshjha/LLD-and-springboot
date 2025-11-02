package com.example.recommendation.factory;

import com.example.recommendation.data.CoPurchaseDataLoader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class CoPurchaseDataLoaderFactory {

    private static final String DEFAULT_LOADER = "inMemory";
    private final Map<String, CoPurchaseDataLoader> loaders;

    @Autowired
    public CoPurchaseDataLoaderFactory(Map<String, CoPurchaseDataLoader> loaders) {
        this.loaders = loaders;
    }

    public CoPurchaseDataLoader getLoader(String type) {
        // Use default if null or empty
        if (type == null || type.isEmpty()) {
            type = DEFAULT_LOADER;
        }
        CoPurchaseDataLoader loader = loaders.get(type);
        if (loader == null) {
            throw new IllegalArgumentException("Unknown loader type: '" + type + "'. Available types: " + loaders.keySet());
        }
        return loader;
    }
    
    public String getDefaultLoaderType() {
        return DEFAULT_LOADER;
    }
}

