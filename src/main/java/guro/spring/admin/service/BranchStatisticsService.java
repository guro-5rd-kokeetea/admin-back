package guro.spring.admin.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import guro.spring.admin.dto.repo.ProductOrderRepoDTO.BestsellerStats;
import guro.spring.admin.dto.repo.ProductOrderRepoDTO.QuarterlyIngredientUsageStats;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.ProductOrder;
import guro.spring.admin.exception.CustomException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BranchStatisticsService {
    private final ProductOrderService productOrderService;
    private final BranchService branchService;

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

    /**
     * 특정 지점의 월간 쿠폰 사용 여부에 따른 매출 비율을 조회합니다.
     *
     * @param branchId 매출 비율을 조회할 지점의 ID
     * @return 쿠폰 사용 매출과 미사용 매출을 담은 Map 객체
     *         - "withCouponSales": 쿠폰 사용 매출
     *         - "withoutCouponSales": 쿠폰 미사용 매출
     * @throws CustomException 지점 ID가 존재하지 않는 경우 발생
     */
    public Map<String, Object> getSalesRatioWithAndWithoutCouponThisMonth(long branchId) {
        LocalDate today = LocalDate.now();
        Branch branch = branchService.findBranchIdOrException(branchId);
        Double couponUsageRate = productOrderService.getCouponUsageRateForMonth(today, branch);
        Long totalSales = productOrderService.getTotalSalesForMonth(today, branch);
        double withCouponSales = totalSales * (1 - couponUsageRate / 100);
        double withoutCouponSales = totalSales * (couponUsageRate / 100);
        return Map.of("withCouponSales", withCouponSales, "withoutCouponSales", withoutCouponSales);
    }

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

    /**
     * 11번(지점)
     * 특정 지점의 주문 내역을 페이지네이션하여 조회합니다.
     * 날짜 범위가 지정된 경우 해당 기간의 주문만 조회하며,
     * 날짜 범위가 지정되지 않은 경우 전체 주문을 조회합니다.
     *
     * @param pageable  페이지네이션 정보를 담은 객체
     * @param branchId  조회할 지점의 ID
     * @param startDate 조회 시작 날짜 (null 가능)
     * @param endDate   조회 종료 날짜 (null 가능)
     * @return 지점의 주문 내역을 담은 Page 객체
     * @throws CustomException 주어진 ID의 지점이 존재하지 않을 경우 ErrorEnum.BRANCH_NOT_FOUND와 함께
     *                         발생
     */
    public Page<ProductOrder> getOrdersFromConditions(
            Pageable pageable, long branchId, LocalDate startDate, LocalDate endDate) {
        Branch branch = branchService.findBranchIdOrException(branchId);
        return productOrderService.getOrders(pageable, branch, startDate, endDate);
    }

    /**
     * 11번(본사)
     * 전체 주문 내역을 페이지네이션하여 조회합니다.
     * 지점명과 날짜 범위를 기준으로 필터링된 주문을 반환합니다.
     *
     * @param pageable   페이지네이션 정보를 담은 객체
     * @param startDate  조회 시작 날짜 (null 가능)
     * @param endDate    조회 종료 날짜 (null 가능)
     * @param branchName 조회할 지점명 (null 가능)
     * @return 필터링된 주문 내역을 담은 Page 객체
     *         - 지점명이 존재하는 경우: 해당 지점의 주문만 반환
     *         - 지점명이 없는 경우: 전체 지점의 주문 반환
     *         - 날짜 범위가 지정된 경우: 해당 기간의 주문만 반환
     *         - 날짜 범위가 없는 경우: 전체 기간의 주문 반환
     */
    public Page<ProductOrder> getOrdersFromConditionsForAdmin(
            Pageable pageable, LocalDate startDate, LocalDate endDate, String branchName) {
        Branch branch = branchService.getBranchByName(branchName);
        Page<ProductOrder> orders;

        // 지점명이 존재하는 경우 해당 지점의 주문을 조회
        if (branch != null) {
            orders = productOrderService.getOrders(pageable, branch, startDate, endDate);
        } else {
            if (startDate == null || endDate == null) {
                orders = productOrderService.getOrders(pageable);
            } else {
                orders = productOrderService.getOrdersBetweenDates(pageable, startDate, endDate);
            }
        }
        return orders;
    }
}
