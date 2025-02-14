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
}