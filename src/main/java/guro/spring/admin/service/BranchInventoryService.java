package guro.spring.admin.service;

import guro.spring.admin.dto.repo.BranchInventoryRepoDTO;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.repository.BranchInventoryRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BranchInventoryService {
    private final BranchInventoryRepo branchInventoryRepo;

    /**
     * 지점 재고 조회
     * - 특정 지점이 주어지면 해당 지점의 재고 목록 반환
     * - 특정 지점이 NULL이면 전체 지점의 재고 목록 반환 (본사 기준)
     */
    @Transactional(readOnly = true)
    public List<BranchInventoryRepoDTO.BranchInventoryStats> getBranchInventoryByBranch(Branch branch) {
        return (branch != null)
                ? branchInventoryRepo.findInventoryByBranch(branch)  // 특정 지점 재고 조회
                : branchInventoryRepo.findAllBranchInventories();   // 전체 지점 재고 조회 (본사)
    }
}
