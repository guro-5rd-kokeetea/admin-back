package guro.spring.admin.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import guro.spring.admin.dto.repo.ProductOrderRepoDTO;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.ProductOrder;

public interface ProductOrderRepo extends JpaRepository<ProductOrder, Long> {
    @Query("SELECT COALESCE(SUM(p.billedAmount), 0) FROM ProductOrder p WHERE CAST(p.date as LocalDate) = :date AND p.branch = :branch")
    public long getBranchSalesFromDate(@Param("date") LocalDate date, @Param("branch") Branch branch);

    @Query("SELECT COALESCE(SUM(p.billedAmount), 0) FROM ProductOrder p WHERE CAST(p.date as LocalDate) = :date")
    public long getSalesFromDate(@Param("date") LocalDate date);

    @Query("SELECT COALESCE(SUM(p.billedAmount), 0) FROM ProductOrder p WHERE p.branch = :branch AND CAST(p.date as LocalDate) BETWEEN :startDate AND :endDate")
    public long getBranchSalesBetweenDates(@Param("branch") Branch branch, @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(p.billedAmount), 0) FROM ProductOrder p WHERE CAST(p.date as LocalDate) BETWEEN :startDate AND :endDate")
    public long getSalesBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    public Page<ProductOrder> findAllByBranch(Branch branch, Pageable pageable);

    public Page<ProductOrder> findAllByBranchAndDateBetween(Branch branch, LocalDateTime startDate, LocalDateTime endDate,
            Pageable pageable);

    @SuppressWarnings("null")
    public Page<ProductOrder> findAll(Pageable pageable);

    public Page<ProductOrder> findAllByDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * 주문량이 가장 많은 시간대(피크 타임)를 조회합니다.
     * 전체 주문 데이터에서 시간대별로 주문 건수를 집계하여,
     * 가장 주문이 많이 발생한 시간을 반환합니다.
     * 
     * @return 주문량이 가장 많은 시간대(0-23)를 나타내는 Integer의 Optional.
     *         데이터가 없는 경우 Optional.empty()를 반환합니다.
     */
    @Query("""
                SELECT HOUR(p.date)
                FROM ProductOrder p
                GROUP BY HOUR(p.date)
                ORDER BY COUNT(p) DESC
                LIMIT 1
            """)
    Optional<Integer> getPeakTime();

    /**
     * 특정 지점에서 주어진 날짜의 월에 대한 쿠폰 사용 금액 총합을 계산합니다.
     *
     * @param date   쿠폰 사용 금액을 계산할 월을 포함하는 날짜
     * @param branch 쿠폰 사용 금액을 계산할 지점
     * @return 지정된 월 및 지점에 대한 쿠폰 사용 금액 총합을 나타내는 long.
     *         해당 월에 데이터가 없으면 0을 반환합니다.
     */
    @Query("""
                SELECT COALESCE(SUM(p.coupon.product.price), 0)
                FROM ProductOrder p
                WHERE MONTH(p.date) = MONTH(:date)
                AND YEAR(p.date) = YEAR(:date)
                AND p.branch = :branch
                AND p.coupon IS NOT NULL
            """)
    long getTotalCouponAmountForMonth(@Param("date") LocalDate date, @Param("branch") Branch branch);

    /**
     * 특정 지점의 주어진 날짜가 속한 월에 대한 총 판매 금액을 계산합니다.
     *
     * 이 메서드는 주어진 날짜의 월과 연도에 해당하는 모든 주문의 총 판매 금액을 합산합니다.
     * 
     * @param date   총 판매 금액을 계산할 월을 포함하는 날짜
     * @param branch 총 판매 금액을 계산할 지점
     * @return 지정된 월 및 지점에 대한 총 판매 금액을 나타내는 Optional<Long>.
     *         데이터가 없는 경우 Optional.empty()를 반환합니다.
     */
    @Query("""
                SELECT SUM(p.totalPrice)
                FROM ProductOrder p
                WHERE MONTH(p.date) = MONTH(:date)
                AND YEAR(p.date) = YEAR(:date)
                AND p.branch = :branch
            """)
    Optional<Long> getTotalSalesForMonth(@Param("date") LocalDate date, @Param("branch") Branch branch);

    /**
     * 특정 지점의 이번 달 인기 상품 TOP 5를 조회합니다.
     * ProductOrderDetail 데이터를 기반으로 제품별 총 주문 수량을 집계하여,
     * 가장 많이 판매된 상품 5개를 반환합니다.
     * 
     * @param branch 베스트셀러를 조회할 지점
     * @return 상품명과 총 판매량을 포함하는 BestsellerStats DTO의 리스트 (최대 5개)
     *         각 DTO는 다음 정보를 포함:
     *         - productName: 상품 이름
     *         - orderedAmount: 해당 상품의 총 판매량
     */
    @Query("""
                SELECT new guro.spring.admin.dto.repo.ProductOrderRepoDTO$BestsellerStats(
                    pod.product.name,
                    SUM(pod.quantity)
                )
                FROM ProductOrderDetail pod
                WHERE MONTH(pod.productOrder.date) = MONTH(CURRENT_DATE)
                AND YEAR(pod.productOrder.date) = YEAR(CURRENT_DATE)
                AND pod.productOrder.branch = :branch
                GROUP BY pod.product.name
                ORDER BY SUM(pod.quantity) DESC
                LIMIT 5
            """)
    List<ProductOrderRepoDTO.BestsellerStats> findTop5BestsellersThisMonthFromBranch(@Param("branch") Branch branch);

    /**
     * 이번 달에 가장 많이 팔린 상위 5개 상품의 통계를 조회합니다.
     *
     * 이 메서드는 JPQL을 사용하여 다음 작업을 수행합니다.
     * - ProductOrderDetail 엔티티에서 현재 월과 연도에 해당하는 주문 상세 정보를 필터링합니다.
     * - 상품 이름(pod.product.name)을 기준으로 그룹화합니다.
     * - 각 상품별 총 판매 수량(SUM(pod.quantity))을 합산합니다.
     * - 총 판매 수량을 기준으로 내림차순 정렬하여 상위 5개 상품을 선택합니다.
     *
     * @return 이번 달에 가장 많이 팔린 상위 5개 상품의 이름과 총 판매 수량을 담은
     *         {@link ProductOrderRepoDTO.BestsellerStats} 객체 리스트를 반환합니다.
     *         데이터가 없는 경우 빈 리스트를 반환합니다.
     */
    @Query("""
                SELECT new guro.spring.admin.dto.repo.ProductOrderRepoDTO$BestsellerStats(
                    pod.product.name,
                    SUM(pod.quantity)
                )
                FROM ProductOrderDetail pod
                WHERE MONTH(pod.productOrder.date) = MONTH(CURRENT_DATE)
                AND YEAR(pod.productOrder.date) = YEAR(CURRENT_DATE)
                GROUP BY pod.product.name
                ORDER BY SUM(pod.quantity) DESC
                LIMIT 5
            """)
    List<ProductOrderRepoDTO.BestsellerStats> findTop5BestsellersThisMonth();

    /**
     * 특정 지점의 분기별 재료 사용량 통계를 조회합니다.
     * 
     * 이 메서드는 JPQL을 사용하여 다음 작업을 수행합니다:
     * - 작년의 주문 데이터에서 각 분기별 재료 사용량을 계산
     * - 각 달을 Q1(1-3월), Q2(4-6월), Q3(7-9월), Q4(10-12월)로 분류
     * - 레시피 정보를 기반으로 각 주문에 사용된 재료량 계산 (주문수량 * 레시피당 재료량)
     *
     * @param branch 통계를 조회할 지점
     * @return 분기별 재료 사용량 통계 목록. 각 항목은 다음 정보를 포함:
     *         - ingredientName: 재료 이름
     *         - quarter: 분기 (Q1, Q2, Q3, Q4)
     *         - totalUsage: 해당 분기의 총 재료 사용량
     */
    @Query("""
            SELECT new guro.spring.admin.dto.repo.ProductOrderRepoDTO$QuarterlyIngredientUsageStats(
                i.name,
                CASE
                    WHEN MONTH(po.date) BETWEEN 1 AND 3 THEN 'Q1'
                    WHEN MONTH(po.date) BETWEEN 4 AND 6 THEN 'Q2'
                    WHEN MONTH(po.date) BETWEEN 7 AND 9 THEN 'Q3'
                    WHEN MONTH(po.date) BETWEEN 10 AND 12 THEN 'Q4'
                END,
                SUM(pod.quantity * r.quantity)
            )
            FROM ProductOrder po
            JOIN po.pods pod
            JOIN Recipe r ON r.product = pod.product
            JOIN r.ingredient i
            WHERE YEAR(po.date) = YEAR(CURRENT_DATE) - 1
            AND po.branch = :branch
            GROUP BY
                i.name,
                CASE
                    WHEN MONTH(po.date) BETWEEN 1 AND 3 THEN 'Q1'
                    WHEN MONTH(po.date) BETWEEN 4 AND 6 THEN 'Q2'
                    WHEN MONTH(po.date) BETWEEN 7 AND 9 THEN 'Q3'
                    WHEN MONTH(po.date) BETWEEN 10 AND 12 THEN 'Q4'
                END
            """)
    List<ProductOrderRepoDTO.QuarterlyIngredientUsageStats> findQuarterlyIngredientUsageStatsFromBranch(
            @Param("branch") Branch branch);

    /**
     * 전체 주문 데이터에서 주어진 날짜의 월에 대한 쿠폰 사용 금액 총합을 계산합니다.
     *
     * @param date   쿠폰 사용 금액을 계산할 월을 포함하는 날짜
     * @return 지정된 월 및 지점에 대한 쿠폰 사용 금액 총합을 나타내는 long.
     *         해당 월에 데이터가 없으면 0을 반환합니다.
     */
    @Query("""
                SELECT COALESCE(SUM(p.coupon.product.price), 0)
                FROM ProductOrder p
                WHERE MONTH(p.date) = MONTH(:date)
                AND YEAR(p.date) = YEAR(:date)
                AND p.coupon IS NOT NULL
            """)
    long getTotalCouponAmountForMonthAll(@Param("date") LocalDate date);

    /**
     * 전체 주문 데이터에서 주어진 날짜가 속한 월에 대한 총 판매 금액을 계산합니다.
     *
     * 이 메서드는 주어진 날짜의 월과 연도에 해당하는 모든 주문의 총 판매 금액을 합산합니다.
     *
     * @param date   총 판매 금액을 계산할 월을 포함하는 날짜
     * @return 지정된 월 및 지점에 대한 총 판매 금액을 나타내는 Optional<Long>.
     *         데이터가 없는 경우 Optional.empty()를 반환합니다.
     */
    @Query("""
                SELECT SUM(p.totalPrice)
                FROM ProductOrder p
                WHERE MONTH(p.date) = MONTH(:date)
                AND YEAR(p.date) = YEAR(:date)
            """)
    Optional<Long> getTotalSalesForMonthAll(@Param("date") LocalDate date);
}
