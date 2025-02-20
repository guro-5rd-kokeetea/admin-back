package guro.spring.admin.dto.resp;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import guro.spring.admin.dto.repo.StockOrderRepoDTO.StockOrders;
import lombok.Builder;

@Builder
public record StockOrdersResponse(
    @JsonProperty("stock_orders")
    List<StockOrders> stockOrders,
    @JsonProperty("total_page")
    int totalPage
) {
    
}
