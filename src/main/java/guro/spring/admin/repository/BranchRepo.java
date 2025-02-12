package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

import guro.spring.admin.entity.Branch;

public interface BranchRepo extends JpaRepository<Branch, Long> {
    /**
     * 현재 월의 총 청구 금액을 기준으로 상위 지점들을 조회합니다.
     * 
     * 이 메소드는 JPQL을 사용하여:
     * - Branch와 ProductOrders를 조인
     * - 현재 월과 연도의 주문들을 필터링
     * - 지점별로 결과를 그룹화
     * - 총 청구 금액 기준으로 내림차순 정렬
     *
     * @return 현재 월의 총 청구 금액 기준으로 정렬된 Branch 엔티티 리스트
     */

    @Query("""
        SELECT b 
        FROM Branch b 
        JOIN b.productOrders po 
        WHERE MONTH(po.date) = MONTH(CURRENT_DATE) 
        AND YEAR(po.date) = YEAR(CURRENT_DATE) 
        GROUP BY b 
        ORDER BY SUM(po.billedAmount) 
        DESC
        """)
    List<Branch> findTop10ByOrderByBilledAmountDesc();
} 
