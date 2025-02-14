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
     * @return 주문량이 가장 많은 시간대(0-23)를 나타내는 Integer의 Optional.
     *         데이터가 없는 경우 Optional.empty()를 반환합니다.
     */
    @Query("""
        SELECT EXTRACT(HOUR FROM p.date)
        FROM ProductOrder p
        GROUP BY EXTRACT(HOUR FROM p.date)
        ORDER BY COUNT(p) DESC
        LIMIT 1
    """)
    Optional<Integer> getPeakTime();

    /**
     * 특정 지점에서 주어진 날짜의 월에 대한 쿠폰 사용률을 계산합니다.
     *
     * @param date   쿠폰 사용률을 계산할 월을 포함하는 날짜.
     * @param branch 쿠폰 사용률을 계산할 지점.
     * @return 지정된 월 및 지점에 대한 쿠폰 사용률(백분율)을 나타내는 Double의 Optional.
     *         해당 월에 데이터가 없거나 지점에 대한 데이터가 없으면 Optional.empty()를 반환합니다.
     */
    @Query("""
        SELECT CAST(COUNT(CASE WHEN p.coupon IS NOT NULL THEN 1 END) AS double) / COUNT(p) * 100
        FROM ProductOrder p
        WHERE EXTRACT(MONTH FROM p.date) = EXTRACT(MONTH FROM :date)
        AND EXTRACT(YEAR FROM p.date) = EXTRACT(YEAR FROM :date)
        AND p.branch = :branch
    """)
    Optional<Double> getCouponUsageRateForMonth(@Param("date") LocalDate date, @Param("branch") Branch branch);

    /**
     * 특정 지점에서 주어진 날짜의 월에 대한 총 매출액을 계산합니다.
     *
     * @param date   총 매출을 계산할 월을 포함하는 날짜.
     * @param branch 총 매출을 계산할 지점.
     * @return 지정된 월 및 지점에 대한 총 매출액을 나타내는 Long의 Optional.
     *         해당 월에 데이터가 없거나 지점에 대한 데이터가 없으면 Optional.empty()를 반환합니다.
     */
    @Query("""
        SELECT SUM(p.billedAmount)
        FROM ProductOrder p
        WHERE EXTRACT(MONTH FROM p.date) = EXTRACT(MONTH FROM :date)
        AND EXTRACT(YEAR FROM p.date) = EXTRACT(YEAR FROM :date)
        AND p.branch = :branch
    """)
    Optional<Long> getTotalSalesForMonth(@Param("date") LocalDate date, @Param("branch") Branch branch);
}
