
package com.example.recommendation;
import org.springframework.stereotype.Component;
import java.util.*;
@Component
public class CacheService {
    private final Map<String, List<String>> cache = new HashMap<>();
    public boolean contains(String key) { return cache.containsKey(key); }
    public List<String> get(String key) { return cache.get(key); }
    public void put(String key, List<String> value) { cache.put(key, value); }
    public void clear() { cache.clear(); }
}
