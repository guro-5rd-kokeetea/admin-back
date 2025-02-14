package guro.spring.admin.repository;

import guro.spring.admin.dto.repo.BranchInventoryRepoDTO;
import guro.spring.admin.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.BranchInventory;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BranchInventoryRepo extends JpaRepository<BranchInventory, Long> {
    /**
     * 특정 지점의 재고 목록 조회 (재료 이름, 수량, 재료 단가)
     */
    @Query("""
        SELECT new guro.spring.admin.dto.repo.BranchInventoryRepoDTO$BranchInventoryStats(
            bi.ingredient.id, bi.ingredient.name, bi.quantity, bi.ingredient.price, NULL
        )
        FROM BranchInventory bi
        WHERE bi.branch = :branch
        """)
    List<BranchInventoryRepoDTO.Ingredients> findInventoryByBranch(@Param("branch") Branch branch);

    /**
     * 전체 지점의 재고 목록 조회 (지점 이름, 재료 이름, 수량, 재료 단가) 본사 전용
     */
    @Query("""
        SELECT new guro.spring.admin.dto.repo.BranchInventoryRepoDTO$BranchInventoryStats(
            bi.ingredient.id, bi.ingredient.name, bi.quantity, bi.ingredient.price, bi.branch.name
        )
        FROM BranchInventory bi
        """)
    List<BranchInventoryRepoDTO.Ingredients> findAllBranchInventories();
}
