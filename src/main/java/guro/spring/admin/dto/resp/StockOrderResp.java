package guro.spring.admin.dto.resp;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import guro.spring.admin.dto.repo.StockOrderRepoDTO;
import java.util.List;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record StockOrderResp(
        List<StockOrderRepoDTO.StockOrders> stockOrders, // 발주 내역 리스트
        int totalPage // 총 페이지 수
) {
}
