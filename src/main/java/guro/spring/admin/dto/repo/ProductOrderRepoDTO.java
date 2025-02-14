package guro.spring.admin.dto.repo;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

public class ProductOrderRepoDTO {
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static record BestsellerStats(
            String productName, // 제품 이름
            Long orderedAmount // 총 판매량
    ) {
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static record QuarterlyIngredientUsageStats(
            String ingredientName, // 재료 이름
            String quarter, // 분기 (Q1, Q2, Q3, Q4)
            Long totalUsage // 해당 분기의 총 사용량
    ) {
    }
}