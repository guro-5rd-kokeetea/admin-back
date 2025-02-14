package guro.spring.admin.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.ProductOrder;

public interface ProductOrderRepo extends JpaRepository<ProductOrder, Long> {
    @Query("SELECT SUM(p.billedAmount) FROM ProductOrder p WHERE p.orderDate = :date AND p.branch = :branch")
    public long getBranchSalesFromDate(@Param("date") LocalDate date, @Param("branch") Branch branch);

    @Query("SELECT SUM(p.billedAmount) FROM ProductOrder p WHERE p.orderDate = :date")
    public long getSalesFromDate(@Param("date") LocalDate date);

    @Query("SELECT SUM(p.billedAmount) FROM ProductOrder p WHERE p.branch = :branch AND p.orderDate BETWEEN :startDate AND :endDate")
    public long getBranchSalesBetweenDates(@Param("branch") Branch branch, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(p.billedAmount) FROM ProductOrder p WHERE p.orderDate BETWEEN :startDate AND :endDate")
    public long getSalesBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    public Page<ProductOrder> findAllByBranch(Branch branch, Pageable pageable);
    
    public Page<ProductOrder> findAllByBranchAndDateBetween(Branch branch, LocalDate startDate, LocalDate endDate, Pageable pageable);

    @SuppressWarnings("null")
    public Page<ProductOrder> findAll(Pageable pageable);

    public Page<ProductOrder> findAllByDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);

    /**
     * 주문량이 가장 많은 시간대(피크 타임)를 조회합니다.
     * 전체 주문 데이터에서 시간대별로 주문 건수를 집계하여,
     * 가장 주문이 많이 발생한 시간을 반환합니다.
     * 
     * @return 주문량이 가장 많은 시간대(0-23)를 나타내는 Integer 값.
     *         데이터가 없는 경우 null을 반환할 수 있습니다.
     */
    @Query("""
        SELECT FUNCTION('HOUR', p.date) as hour, COUNT(p) as orderCount  
        FROM ProductOrder p  
        GROUP BY FUNCTION('HOUR', p.date)  
        ORDER BY orderCount DESC 
        LIMIT 1
    """)
    Optional<Integer> getPeakTime();
}
