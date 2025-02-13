package guro.spring.admin.repository;

import guro.spring.admin.dto.repo.StockOrderRepoDTO;
import guro.spring.admin.entity.Branch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.StockOrder;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StockOrderRepo extends JpaRepository<StockOrder, Long> {
    /**
     * 특정 지점의 발주 내역 조회 (페이지네이션 적용)
     */
    @Query("""
        SELECT new guro.spring.admin.dto.repo.StockOrderRepoDTO$StockOrderStats(
            NULL, so.id, so.createdAt, so.ingredient.name, so.quantity, so.payment, so.stockOrderStatus
        )
        FROM StockOrder so
        WHERE so.branch = :branch
        """)
    Page<StockOrderRepoDTO.StockOrderStats> findStockOrdersByBranch(@Param("branch") Branch branch, Pageable pageable);

    /**
     * 전체 지점의 발주 내역 조회 (페이지네이션 적용) 본사 전용
     */
    @Query("""
        SELECT new guro.spring.admin.dto.repo.StockOrderRepoDTO$StockOrderStats(
            so.branch.name, so.id, so.createdAt, so.ingredient.name, so.quantity, so.payment, so.stockOrderStatus
        )
        FROM StockOrder so
        """)
    Page<StockOrderRepoDTO.StockOrderStats> findAllStockOrders(Pageable pageable);

    /**
     * 전체 지점의 분기별 발주 요청 재고 수량 조회 본사 전용
     */
    @Query("""
        SELECT new guro.spring.admin.dto.repo.StockOrderRepoDTO$QuarterlyStockOrderStats(
            so.branch.name,
            CASE 
                WHEN FUNCTION('MONTH', so.createdAt) BETWEEN 1 AND 3 THEN 'Q1'
                WHEN FUNCTION('MONTH', so.createdAt) BETWEEN 4 AND 6 THEN 'Q2'
                WHEN FUNCTION('MONTH', so.createdAt) BETWEEN 7 AND 9 THEN 'Q3'
                WHEN FUNCTION('MONTH', so.createdAt) BETWEEN 10 AND 12 THEN 'Q4'
            END,
            so.ingredient.name,
            SUM(so.quantity)
        )
        FROM StockOrder so
        GROUP BY so.ingredient.name, 
                 CASE 
                    WHEN FUNCTION('MONTH', so.createdAt) BETWEEN 1 AND 3 THEN 'Q1'
                    WHEN FUNCTION('MONTH', so.createdAt) BETWEEN 4 AND 6 THEN 'Q2'
                    WHEN FUNCTION('MONTH', so.createdAt) BETWEEN 7 AND 9 THEN 'Q3'
                    WHEN FUNCTION('MONTH', so.createdAt) BETWEEN 10 AND 12 THEN 'Q4'
                 END
        ORDER BY CASE 
                    WHEN FUNCTION('MONTH', so.createdAt) BETWEEN 1 AND 3 THEN 'Q1'
                    WHEN FUNCTION('MONTH', so.createdAt) BETWEEN 4 AND 6 THEN 'Q2'
                    WHEN FUNCTION('MONTH', so.createdAt) BETWEEN 7 AND 9 THEN 'Q3'
                    WHEN FUNCTION('MONTH', so.createdAt) BETWEEN 10 AND 12 THEN 'Q4'
                 END
        """)
    List<StockOrderRepoDTO.QuarterlyStockOrderStats> findQuarterlyStockOrdersForAllBranches();
}
