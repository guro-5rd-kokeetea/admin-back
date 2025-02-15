package guro.spring.admin.dto.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockOrderReq(
        @JsonProperty("ingredient_id")
        @NotNull Long ingredientId, // 발주할 재료 ID
        @Min(1) int quantity        // 발주 수량 (최소 1 이상)
) {
}
