package guro.spring.admin.dto.repo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import guro.spring.admin.enums.StockOrderStatus;

import java.time.LocalDate;

public class StockOrderRepoDTO {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static record StockOrderStats (
            String branchName,       // 지점 이름(본사 조회 시 null)
            Long id,               // 발주 번호
            LocalDate createdAt,    // 발주일
            String ingredientName,  // 재료 이름
            int quantity,           // 신청 수량
            int payment,            // 총 금액
            StockOrderStatus status // 발주 상태
    ) {}
}
