package guro.spring.admin.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import guro.spring.admin.entity.StockOrder;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StockOrderManagementService {
    private final StockOrderService stockOrderService;
    private final BranchInventoryService biService;
    /**
     * 15번
     * 발주 승인 (본사만 가능)
     */
    @Transactional
    public void approveStockOrder(Long id) {
        StockOrder stockOrder = stockOrderService.getStockOrderById(id);
        stockOrderService.approveStockOrder(stockOrder);
        // 재고 업데이트
        biService.updateBranchInventory(stockOrder);
    }
}
