package guro.spring.admin.service;

import guro.spring.admin.dto.repo.StockOrderRepoDTO;
import guro.spring.admin.dto.resp.StockOrderResp;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.Ingredient;
import guro.spring.admin.entity.StockOrder;
import guro.spring.admin.enums.StockOrderStatus;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.exception.ErrorEnum;
import guro.spring.admin.repository.StockOrderRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
    public StockOrderResp getStockOrders(Branch branch, Pageable pageable) {
        // 발주 내역 조회
        Page<StockOrderRepoDTO.StockOrders> stockOrdersPage = (branch != null)
                ? stockOrderRepo.findStockOrdersByBranch(branch, pageable)  // 특정 지점 발주 내역 조회
                : stockOrderRepo.findAllStockOrders(pageable);              // 전체 지점 발주 내역 조회 (본사)

        // 응답 DTO 변환
        return new StockOrderResp(
                stockOrdersPage.getContent(),  // 발주 내역 리스트
                stockOrdersPage.getTotalPages() // 총 페이지 수
        );
    }

    /**
     * 특정 지점에서 발주 요청
     */
    @Transactional
    public void requestStockOrder(Branch branch, Ingredient ingredient, int quantity) {
        StockOrder stockOrder = StockOrder.builder()
                .quantity(quantity)
                .payment(ingredient.getPrice() * quantity)
                .ingredient(ingredient)
                .branch(branch)
                .build();

        stockOrderRepo.save(stockOrder);
    }

    /**
     * 15번
     * 발주 승인 (본사만 가능)
     */
    @Transactional
    public void approveStockOrder(Long id) {
        StockOrder stockOrder = stockOrderRepo.findById(id)
                .orElseThrow(() -> new CustomException(ErrorEnum.STOCK_ORDER_NOT_FOUND));

        if (stockOrder.getStockOrderStatus() != StockOrderStatus.대기) { // 발주 상태가 대기일 때만 승인 가능
            throw new CustomException(ErrorEnum.INVALID_STOCK_ORDER_STATUS);
        }

        stockOrder.updateStatus(StockOrderStatus.승인);
        stockOrderRepo.save(stockOrder);
    }

    /**
     * 16번
     * 발주 반려 (본사만 가능)
     */
    @Transactional
    public void rejectStockOrder(Long id) {
        StockOrder stockOrder = stockOrderRepo.findById(id)
                .orElseThrow(() -> new CustomException(ErrorEnum.STOCK_ORDER_NOT_FOUND));

        if (stockOrder.getStockOrderStatus() != StockOrderStatus.대기) { // 발주 상태가 대기일 때만 반려 가능
            throw new CustomException(ErrorEnum.INVALID_STOCK_ORDER_STATUS);
        }

        stockOrder.updateStatus(StockOrderStatus.반려);
        stockOrderRepo.save(stockOrder);
    }

    /**
     * 36번
     * 전체 지점의 분기별 발주 요청 재고 수량 조회
     */
    @Transactional(readOnly = true)
    public List<StockOrderRepoDTO.QuarterlyStockOrderStats> findQuarterlyStockOrdersForAllBranches() {
        return stockOrderRepo.findQuarterlyStockOrdersForAllBranches();
    }

}
