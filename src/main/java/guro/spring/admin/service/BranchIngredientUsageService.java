package guro.spring.admin.service;

import java.util.List;

import org.springframework.stereotype.Service;

import guro.spring.admin.dto.repo.ProductOrderRepoDTO.QuarterlyIngredientUsageStats;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.exception.CustomException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BranchIngredientUsageService {
    private final BranchService branchService;
    private final ProductOrderService productOrderService;

    /**
     * 특정 지점의 분기별 재료 사용량 통계를 조회합니다.
     *
     * @param branchId 재료 사용량 통계를 조회할 지점의 ID
     * @return 각 재료의 분기별 사용량 통계가 담긴 QuarterlyIngredientUsageStats 객체 리스트
     * @throws CustomException 지점 ID가 존재하지 않을 경우 ErrorEnum.BRANCH_NOT_FOUND와 함께 발생
     */
    public List<QuarterlyIngredientUsageStats> getQuarterlyIngredientUsageStats(long branchId) {
        Branch branch = branchService.findBranchIdOrException(branchId);
        return productOrderService.getQuarterlyIngredientUsageStatsFromBranch(branch);
    }
}