package guro.spring.admin.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import guro.spring.admin.Utils;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.exception.CustomException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BranchSalesService {
    private final ProductOrderService productOrderService;
    private final BranchService branchService;
    private final SalesReportingService salesReportingService;
    private final Utils utils;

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
        long couponTotalAmount = productOrderService.getTotalCouponAmountForMonth(today, branch);
        long totalSales = productOrderService.getTotalSalesForMonth(today, branch);

        if(totalSales == 0) {
            return Map.of("withCouponSales", 0.0, "withoutCouponSales", 0.0);
        }
        
        double withCouponSales = (double) couponTotalAmount / totalSales * 100;
        double withoutCouponSales = 100 - withCouponSales;
        return Map.of("withCouponSales", withCouponSales, "withoutCouponSales", withoutCouponSales);
    }

    /**
     * 지점의 최근 7일간의 매출 추이를 조회합니다.
     * 
     * @param branchId 매출 추이를 조회할 지점의 ID
     * @return 최근 7일간의 일별 매출액 리스트 (최신 날짜부터 과거 순으로 정렬)
     * @throws CustomException 지점 ID가 존재하지 않는 경우 발생
     */
    public List<Long> getSalesTrend7Days(long branchId) {
        Branch branch = branchService.findBranchIdOrException(branchId);
        List<Long> salesList = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            long totalSales = productOrderService.getDayTotalSalesFromBranch(branch, date);
            salesList.add(totalSales);
        }
        return salesList;
    }

    /**
     * 1번
     * 특정 지점의 특정 날짜 총 매출액을 조회합니다.
     *
     * @param branchId 조회할 지점의 ID
     * @return 해당 날짜의 총 매출액
     * @throws CustomException 지점 ID가 존재하지 않는 경우 발생
     */
    public long getTodaysTotalSales(long branchId) {
        LocalDate date = LocalDate.now();
        Branch branch = branchService.findBranchIdOrException(branchId);
        long totalSales = productOrderService.getDayTotalSalesFromBranch(branch, date);
        return totalSales;
    }

    /**
     * 2번
     * 특정 지점의 주간 총 매출을 계산합니다.
     * 해당 주의 일요일부터 토요일까지의 매출 합계를 반환합니다.
     *
     * @param branchId 매출을 조회할 지점의 ID
     * @param today    기준이 되는 현재 날짜
     * @return 해당 지점의 주간 총 매출액
     * @throws CustomException 지점 ID가 유효하지 않은 경우 발생
     */
    public long getWeekTotalSales(long branchId) {
        List<LocalDate> weekDates = utils.generateWeekDateRange(LocalDate.now());
        // 이번주의 시작 날짜 (일요일)
        LocalDate startDate = weekDates.get(0);
        // 이번주의 끝 날짜 (토요일)
        LocalDate endDate = weekDates.get(1);
        Branch branch = branchService.findBranchIdOrException(branchId);
        long totalSales = productOrderService.getDateBetweenTotalSalesFromBranch(branch, startDate, endDate);
        return totalSales;
    }

    /**
     * 3번
     * 특정 지점의 월간 총 매출액을 계산합니다.
     * 
     * @param branchId 매출을 조회할 지점의 ID
     * @param today    조회 기준이 되는 날짜
     * @return 해당 월의 총 매출액
     * @throws CustomException 지점 ID가 존재하지 않는 경우
     */
    public long getMonthTotalSales(long branchId) {
        LocalDate today = LocalDate.now();
        Branch branch = branchService.findBranchIdOrException(branchId);
        List<LocalDate> dates = utils.getCurrentMonthDates(today);
        LocalDate startDate = dates.get(0);
        LocalDate endDate = dates.get(1);
        long totalSales = productOrderService.getDateBetweenTotalSalesFromBranch(branch, startDate, endDate);
        return totalSales;
    }

    /**
     * 4번
     * 지점의 전월 대비 매출 증가율을 계산합니다.
     *
     * @param branchId 매출 증가율을 계산할 지점의 ID
     * @return 전월 대비 매출 증가율(백분율)
     * @throws CustomException 지점을 찾을 수 없는 경우 ErrorEnum.BRANCH_NOT_FOUND와 함께 발생
     */
    public double getMonthSalesIncreasePercentage(long branchId) {
        LocalDate today = LocalDate.now();
        Branch branch = branchService.findBranchIdOrException(branchId);
        return salesReportingService.calculateMonthSalesIncreaseRate(branch, today);
    }

    /**
     * 27번
     * 특정 지점의 최근 12개월 동안의 월별 매출 증가율을 조회합니다.
     * 각 월의 매출 증가율은 전월 대비 증감률을 계산한 값입니다.
     *
     * @param branchId 매출 증가율을 조회할 지점의 ID=
     * @return 최근 달부터 12개월 전까지의 매출 증가율 리스트 (단위: %)
     *         리스트의 첫 번째 요소가 가장 최근 월의 증가율이며,
     *         마지막 요소가 12개월 전의 증가율입니다.
     * @throws CustomException 주어진 ID의 지점이 존재하지 않을 경우 ErrorEnum.BRANCH_NOT_FOUND와 함께
     *                         발생
     */
    public List<Double> getSalesGrowthRateForLast12Months(long branchId) {
        LocalDate today = LocalDate.now();
        Branch branch = branchService.findBranchIdOrException(branchId);
        List<Double> growthRateList = new ArrayList<>();
        for (int i = 11; i >= 0; i--) {
            growthRateList.add(salesReportingService.calculateMonthSalesIncreaseRate(branch, today.minusMonths(i)));
        }
        return growthRateList;
    }

    /**
     * 6번
     * 특정 지점의 최근 12개월 동안의 월별 매출 총액을 조회합니다.
     * 
     * @param branchId 조회할 지점의 ID
     * @return 최근 달부터 12개월 전까지의 매출 총액 리스트
     * @throws CustomException 주어진 ID의 지점이 존재하지 않을 경우 발생
     */
    public List<Long> getSalesForLast12Months(long branchId) {
        Branch branch = branchService.findBranchIdOrException(branchId);
        LocalDate today = LocalDate.now();
        List<Long> salesList = new ArrayList<>();
        // 최근 12개월 동안의 매출을 조회
        for (int i = 11; i >= 0; i--) {
            LocalDate startDate = today.minusMonths(i).withDayOfMonth(1);
            LocalDate endDate = today.minusMonths(i).withDayOfMonth(today.minusMonths(i).lengthOfMonth());
            long totalSales = productOrderService.getDateBetweenTotalSalesFromBranch(branch, startDate, endDate);
            salesList.add(totalSales);
        }
        return salesList;
    }

    /**
     * 9번
     * 특정 지점의 최근 5주간의 주별 매출액을 조회합니다.
     * 현재 주를 포함하여 이전 4주의 매출액을 리스트로 반환합니다.
     * 
     * @param branchId 매출을 조회할 지점의 ID
     * @return 최근 주부터 5주 전까지의 주별 매출액 리스트
     * @throws CustomException 주어진 ID의 지점이 존재하지 않을 경우 ErrorEnum.BRANCH_NOT_FOUND와 함께
     *                         발생
     */
    public List<Long> getSalesForLast5Weeks(long branchId) {
        LocalDate today = LocalDate.now();
        Branch branch = branchService.findBranchIdOrException(branchId);
        List<Long> salesList = new ArrayList<>();
        for (int i = 4; i >= 0; i--) {
            List<LocalDate> dates = utils.generateWeekDateRange(today.minusWeeks(i));
            LocalDate startDate = dates.get(0);
            LocalDate endDate = dates.get(1);
            long totalSales = productOrderService.getDateBetweenTotalSalesFromBranch(branch, startDate, endDate);
            salesList.add(totalSales);
        }
        return salesList;
    }

    /**
     * 10번
     * 현재 연도의 1월부터 12월까지 각 월별 매출액을 조회합니다.
     * 
     * @param branchId 매출을 조회할 지점의 ID
     * @return 1월부터 12월까지 순서대로 정렬된 월별 매출액 리스트.
     *         리스트의 인덱스는 (월-1)을 의미합니다. (예: 인덱스 0 = 1월 매출)
     * @throws CustomException 주어진 ID의 지점이 존재하지 않을 경우 ErrorEnum.BRANCH_NOT_FOUND와 함께
     *                         발생
     */
    public List<Long> getSalesForThisYear(long branchId) {
        LocalDate today = LocalDate.now();
        Branch branch = branchService.findBranchIdOrException(branchId);
        List<Long> salesList = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            // utils.getMonthDates 사용
            List<LocalDate> dates = utils.getMonthDates(today.getYear()-1, i);
            LocalDate startDate = dates.get(0);
            LocalDate endDate = dates.get(1);
            long totalSales = productOrderService.getDateBetweenTotalSalesFromBranch(branch, startDate, endDate);
            salesList.add(totalSales);
        }
        return salesList;
    }

    /**
     * 지점의 최근 7일간 매출 성장률 추이를 계산하여 반환합니다.
     *
     * @param branchId 조회할 지점의 ID
     * @param today    기준 날짜
     * @return 최근 7일간의 일별 매출 성장률을 담은 List (과거부터 현재 순으로 정렬)
     *         각 요소는 해당 일자의 전년 대비 매출 성장률을 백분율로 나타낸 Double 값
     */
    public List<Double> getSalesGrowthTrend7Days(long branchId) {
        LocalDate today = LocalDate.now();
        Branch branch = branchService.findBranchIdOrException(branchId);
        List<Double> growthRateList = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            growthRateList.add(salesReportingService.calculateDaySalesIncreaseRate(branch, today.minusDays(i)));
        }
        return growthRateList;
    }

    /**
     * 전체 주문 데이터에 대한 월간 쿠폰 사용 여부에 따른 매출 비율을 조회합니다.
     *
     * @return 쿠폰 사용 매출과 미사용 매출을 담은 Map 객체
     *         - "withCouponSales": 쿠폰 사용 매출
     *         - "withoutCouponSales": 쿠폰 미사용 매출
     * @throws CustomException 지점 ID가 존재하지 않는 경우 발생
     */
    public Map<String, Object> getSalesRatioWithAndWithoutCouponThisMonthAll() {
        LocalDate today = LocalDate.now();
        long couponTotalAmount = productOrderService.getTotalCouponAmountForMonthAll(today);
        long totalSales = productOrderService.getTotalSalesForMonthAll(today);

        if(totalSales == 0) {
            return Map.of("withCouponSales", 0.0, "withoutCouponSales", 0.0);
        }

        double withCouponSales = (double) couponTotalAmount / totalSales * 100;
        double withoutCouponSales = 100 - withCouponSales;
        return Map.of("withCouponSales", withCouponSales, "withoutCouponSales", withoutCouponSales);
    }
}
