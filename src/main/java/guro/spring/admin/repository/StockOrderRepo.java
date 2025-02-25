package guro.spring.admin.repository;

import guro.spring.admin.dto.repo.StockOrderRepoDTO;
import guro.spring.admin.entity.Branch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.StockOrder;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StockOrderRepo extends JpaRepository<StockOrder, Long> {
    /**
     * 특정 지점의 발주 내역 조회 (페이지네이션 적용)
     */
    @Query("""
        SELECT new guro.spring.admin.dto.repo.StockOrderRepoDTO$StockOrders(
            so.id, so.createdAt, so.ingredient.name, so.quantity, so.payment, so.stockOrderStatus, so.branch.name
        )
        FROM StockOrder so
        WHERE so.branch = :branch
        ORDER BY
            CASE so.stockOrderStatus
                WHEN '대기' THEN 0
                WHEN '승인' THEN 1
                WHEN '반려' THEN 2
            END, 
        so.createdAt DESC
        """)
    Page<StockOrderRepoDTO.StockOrders> findStockOrdersByBranch(@Param("branch") Branch branch, Pageable pageable);

    /**
     * 전체 지점의 발주 내역 조회 (페이지네이션 적용) 본사 전용
     */
    @Query("""
        SELECT new guro.spring.admin.dto.repo.StockOrderRepoDTO$StockOrders(
            so.id, so.createdAt, so.ingredient.name, so.quantity, so.payment, so.stockOrderStatus, so.branch.name
        )
        FROM StockOrder so
        ORDER BY 
            CASE so.stockOrderStatus
                WHEN '대기' THEN 0
                WHEN '승인' THEN 1
                WHEN '반려' THEN 2
            END,
        so.createdAt DESC
        """)
    Page<StockOrderRepoDTO.StockOrders> findAllStockOrders(Pageable pageable);
}
