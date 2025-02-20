package guro.spring.admin.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import guro.spring.admin.dto.repo.StockOrderRepoDTO.StockOrders;
import guro.spring.admin.dto.resp.StockOrdersResponse;
import guro.spring.admin.entity.Branch;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderManagementService {
    private final StockOrderService stockOrderService;
    private final BranchService branchService;

    /**
     * 14번
     * 지점의 발주 내역 조회
     * 
     * @param branchId 조회할 지점의 ID
     * @param pageable 페이지네이션 정보를 담은 객체
     * @return 지점의 발주 내역
     */
    public StockOrdersResponse getStockOrders(long branchId, Pageable pageable) {
        Branch branch = branchService.findBranchIdOrException(branchId);
        Page<StockOrders> stockOrderPage = stockOrderService.getStockOrders(branch, pageable);
        List<StockOrders> stockOrders = stockOrderPage.getContent();
        return StockOrdersResponse.builder()
                .stockOrders(stockOrders)
                .totalPage(stockOrderPage.getTotalPages())
                .build();
    }
}
