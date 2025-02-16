package guro.spring.admin.service;

import java.util.List;

import org.springframework.stereotype.Service;

import guro.spring.admin.dto.repo.ProductOrderRepoDTO.BestsellerStats;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.exception.CustomException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BranchBestsellerService {
    private final BranchService branchService;
    private final ProductOrderService productOrderService;

    /**
     * 이번 달 특정 지점의 베스트셀러 5위까지의 상품 정보를 조회합니다.
     *
     * @param branchId 베스트셀러를 조회할 지점의 ID
     * @return 베스트셀러 상품 정보 목록 (판매량 순으로 정렬)
     * @throws CustomException 지점 ID가 존재하지 않는 경우 발생
     */
    public List<BestsellerStats> getTop5BestsellersThisMonth(long branchId) {
        Branch branch = branchService.findBranchIdOrException(branchId);
        return productOrderService.getTop5BestsellersThisMonthFromBranch(branch);
    }
}
