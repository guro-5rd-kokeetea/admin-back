package guro.spring.admin.dto.resp;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import lombok.Builder;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Builder
public record ProductDetailsResponse(
    long productId, // 제품 ID
    String productName, // 제품 이름
    String imageUrl, // 사진 경로
    boolean unavailable // 품절 여부
) {
    
}
