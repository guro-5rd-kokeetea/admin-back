package guro.spring.admin.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import guro.spring.admin.dto.repo.StockOrderRepoDTO;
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
    public Page<StockOrderRepoDTO.StockOrders> getStockOrders(long branchId, Pageable pageable) {
        Branch branch = branchService.findBranchIdOrException(branchId);
        return stockOrderService.getStockOrders(branch, pageable);
    }
}
