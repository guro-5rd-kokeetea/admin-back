package guro.spring.admin.repository;

import guro.spring.admin.dto.repo.BranchRepoDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

import guro.spring.admin.entity.Branch;
import guro.spring.admin.enums.Authority;
import guro.spring.admin.dto.repo.BranchRepoDTO.BranchAndTotalSales;

public interface BranchRepo extends JpaRepository<Branch, Long> {
    /**
     * 현재 월의 총 청구 금액을 기준으로 상위 지점들과 각 지점의 총 청구 금액을 조회합니다.
     * 
     * 이 메소드는 JPQL을 사용하여:
     * - Branch와 ProductOrders를 조인
     * - 현재 월과 연도의 주문들을 필터링
     * - 지점별로 결과를 그룹화
     * - 총 청구 금액 기준으로 내림차순 정렬
     * - 상위 10개 지점과 각각의 총 청구 금액을 반환
     *
     * @return 지점 이름과 해당 지점의 현재 월 총 청구 금액이 포함된 BranchAndTotalSales DTO 리스트
     */
    @Query("""
        SELECT new guro.spring.admin.dto.repo.BranchRepoDTO$BranchAndTotalSales(
            b.name, 
            SUM(po.billedAmount)
        ) 
        FROM Branch b 
        JOIN b.productOrders po 
        WHERE MONTH(po.date) = MONTH(CURRENT_DATE)
        AND YEAR(po.date) = YEAR(CURRENT_DATE)
        AND b.authority = Authority.USER
        GROUP BY b.name
        ORDER BY SUM(po.billedAmount) DESC 
        LIMIT 10
        """)
    List<BranchAndTotalSales> findTop10ByOrderByBilledAmountDesc();

    Optional<Branch> findByNameAndAuthority(String name, Authority authority);

    /**
     * 전체 지점 수 조회 (본사 전용)
     */
    long countByAuthority(Authority authority);

    /**
     * 전체 지점 조회 (본사 전용)
     */
    @Query("""
        SELECT new guro.spring.admin.dto.repo.BranchRepoDTO$BranchInfo(
            b.id ,b.name, b.email, b.address, b.phone
        )
        FROM Branch b
        WHERE b.authority = Authority.USER
       """)
    List<BranchRepoDTO.BranchInfo> findAllBranches();

    /**
     * 특정 지점 상세보기
     */
    @Query("""
            SELECT new guro.spring.admin.dto.repo.BranchRepoDTO$BranchDetail(
                b.email, b.name, b.address, b.phone, b.status
            )
            FROM Branch b
            WHERE b.id = :id
            """)
    BranchRepoDTO.BranchDetail findBranchDetailById(@Param("id") long id);

    Optional<Branch> findByEmail(String email);
}
