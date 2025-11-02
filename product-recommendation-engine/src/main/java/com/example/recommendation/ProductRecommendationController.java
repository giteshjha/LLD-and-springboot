
package com.example.recommendation;
import com.example.recommendation.service.RecommendationService;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;
@RestController
@RequestMapping("/api/recommend")
public class ProductRecommendationController {
    private final RecommendationService recommendationService;
    @Autowired
    public ProductRecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }
    @PostMapping
    public List<String> getRecommendations(@RequestBody RecommendationRequest request) {
        // If strategy and loader are provided, use them; otherwise use defaults
        if (request.getStrategyType() != null && request.getLoaderType() != null) {
            return recommendationService.recommendProducts(
                request.getStrategyType(),
                request.getLoaderType(),
                request.getPurchasedProducts(),
                request.getN()
            );
        }
        return recommendationService.recommendProducts(request.getPurchasedProducts(), request.getN());
    }
}
class RecommendationRequest {
    private List<String> purchasedProducts;
    private int n;
    private String strategyType;  // Optional: "frequency", "popularity", etc.
    private String loaderType;   // Optional: "inMemory", "mysql", etc.
    
    public List<String> getPurchasedProducts() { return purchasedProducts; }
    public void setPurchasedProducts(List<String> products) { this.purchasedProducts = products; }
    public int getN() { return n; }
    public void setN(int n) { this.n = n; }
    public String getStrategyType() { return strategyType; }
    public void setStrategyType(String strategyType) { this.strategyType = strategyType; }
    public String getLoaderType() { return loaderType; }
    public void setLoaderType(String loaderType) { this.loaderType = loaderType; }
}
