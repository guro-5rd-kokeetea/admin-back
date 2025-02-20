package guro.spring.admin.service;

import guro.spring.admin.dto.repo.StockOrderRepoDTO;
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
    public Page<StockOrderRepoDTO.StockOrders> getStockOrders(Branch branch, Pageable pageable) {
        return (branch != null)
                ? stockOrderRepo.findStockOrdersByBranch(branch, pageable) // 특정 지점 발주 내역 조회
                : stockOrderRepo.findAllStockOrders(pageable); // 전체 지점 발주 내역 조회 (본사)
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
     * 16번
     * 발주 반려 (본사만 가능)
     */
    @Transactional
    public void rejectStockOrder(Long id) {
        StockOrder stockOrder = getStockOrderById(id);

        if (stockOrder.getStockOrderStatus() != StockOrderStatus.대기) { // 발주 상태가 대기일 때만 반려 가능
            throw new CustomException(ErrorEnum.INVALID_STOCK_ORDER_STATUS);
        }

        stockOrder.updateStatus(StockOrderStatus.반려);
        stockOrderRepo.save(stockOrder);
    }

    /**
     * 발주 승인 (본사만 가능)
     * 
     * @param stockOrder 승인할 발주 내역
     * @throws CustomException 발주 상태가 대기가 아닌 경우
     */
    @Transactional
    public void approveStockOrder(StockOrder stockOrder) {
        if (stockOrder.getStockOrderStatus() != StockOrderStatus.대기) { // 발주 상태가 대기일 때만 승인 가능
            throw new CustomException(ErrorEnum.INVALID_STOCK_ORDER_STATUS);
        }

        stockOrder.updateStatus(StockOrderStatus.승인);
        stockOrderRepo.save(stockOrder);
    }

    /**
     * ID로 발주 내역을 조회합니다.
     *
     * @param id 조회할 발주 내역의 ID
     * @return 지정된 ID를 가진 발주 내역
     * @throws CustomException 지정된 ID를 가진 발주 내역을 찾을 수 없는 경우
     */
    public StockOrder getStockOrderById(long id) {
        return stockOrderRepo.findById(id)
                .orElseThrow(() -> new CustomException(ErrorEnum.STOCK_ORDER_NOT_FOUND));
    }

    /**
     * 주어진 ID를 사용하여 재고 주문을 삭제합니다.
     *
     * @param id 삭제할 재고 주문의 ID
     */
    @Transactional
    public void deleteStockOrderById(long id) {
        StockOrder stockOrder = getStockOrderById(id);
        stockOrderRepo.delete(stockOrder);
    }
}
