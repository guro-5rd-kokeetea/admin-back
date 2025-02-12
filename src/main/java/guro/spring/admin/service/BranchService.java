package guro.spring.admin.service;

import java.time.LocalDate;

import guro.spring.admin.entity.Branch;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.repository.BranchRepo;
import lombok.RequiredArgsConstructor;

import guro.spring.admin.exception.ErrorEnum;


@RequiredArgsConstructor
public class BranchService {
    private final ProductOrderService productOrderService;
    private final BranchRepo branchRepo;

    /**
     * ID로 지점을 찾거나 찾지 못할 경우 CustomException을 발생시킵니다.
     *
     * @param branchId 찾고자 하는 지점의 I D
     * @return 찾은 지점 엔티티
     * @throws CustomException 주어진 ID의 지점이 존재하지 않을 경우 ErrorEnum.BRANCH_NOT_FOUND와 함께 발생
     */
    private Branch findBranchIdOrException(long branchId) {
        return branchRepo.findById(branchId).orElseThrow(() -> new CustomException(ErrorEnum.BRANCH_NOT_FOUND));
    }

    /**
     * 특정 지점의 특정 날짜 총 매출액을 조회합니다.
     *
     * @param branchId 조회할 지점의 ID
     * @param date 조회할 날짜
     * @return 해당 날짜의 총 매출액
     * @throws CustomException 지점 ID가 존재하지 않는 경우 발생
     */
    public long getTodaysTotalSales(long branchId, LocalDate date) {
        Branch branch = findBranchIdOrException(branchId);
        long totalSales = productOrderService.getTodaysTotalSalesFromBranch(branch, date);
        return totalSales;
    }
}
