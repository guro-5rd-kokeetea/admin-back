package guro.spring.admin.service;

import guro.spring.admin.dto.repo.StockOrderRepoDTO;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.repository.StockOrderRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StockOrderService {
    private final StockOrderRepo stockOrderRepo;

    /**
     * 발주 내역 조회 (특정 지점 or 전체 본사)
     * - 특정 지점이 주어지면 해당 지점의 발주 내역 반환
     * - 특정 지점이 NULL이면 전체 지점의 발주 내역 반환 (본사 기준)
     */
    @Transactional(readOnly = true)
    public Page<StockOrderRepoDTO.StockOrderStats> getStockOrders(Branch branch, Pageable pageable) {
        return (branch != null)
                ? stockOrderRepo.findStockOrdersByBranch(branch, pageable)  // 특정 지점 발주 내역 조회
                : stockOrderRepo.findAllStockOrders(pageable);             // 전체 지점 발주 내역 조회 (본사)
    }
}
