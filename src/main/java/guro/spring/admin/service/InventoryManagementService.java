package guro.spring.admin.service;

import java.util.List;

import org.springframework.stereotype.Service;

import guro.spring.admin.dto.repo.BranchInventoryRepoDTO;
import guro.spring.admin.entity.Branch;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InventoryManagementService {
    private final BranchInventoryService branchInventoryService;
    private final BranchService branchService;

    /**
     * 13번
     * 지점의 재고 목록 조회
     * 
     * @param branchId 조회할 지점의 ID
     * @return 지점의 재고 목록
     */
    public List<BranchInventoryRepoDTO.Ingredients> getBranchInventories(long branchId) {
        Branch branch = branchService.findBranchIdOrException(branchId);
        return branchInventoryService.getBranchInventories(branch);
    }
}
