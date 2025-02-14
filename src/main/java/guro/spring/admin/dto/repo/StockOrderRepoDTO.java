package guro.spring.admin.dto.repo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import guro.spring.admin.enums.StockOrderStatus;

import java.time.LocalDate;

public class StockOrderRepoDTO {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static record StockOrders(
            Long id,                 // 발주 번호
            LocalDate date,          // 발주 요청 날짜
            String ingredientName,   // 재료 이름
            int quantity,            // 신청 수량
            int price,               // 가격
            StockOrderStatus status, // 발주 상태
            String branchName        // 지점 이름(본사 조회 시 사용)
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static record QuarterlyStockOrderStats (
            String branchName,       // 지점 이름
            String quarter,          // 분기
            String ingredientName,  // 재료 이름
            Long totalQuantity     // 해당 재료의 총 발주 요청 수량
    ) {}
}
