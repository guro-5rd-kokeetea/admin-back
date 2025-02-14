package guro.spring.admin.controller;

import java.time.LocalDate;
import java.util.List;

import guro.spring.admin.service.ProductOrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import guro.spring.admin.dto.req.BranchIdReq;
import guro.spring.admin.service.BranchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@RequestMapping("/api/sales")
@RequiredArgsConstructor
@RestController
public class SalesController {
    private final BranchService branchService;
    private final ProductOrderService productOrderService;

    /**
     * 37번
     * 특정 지점의 최근 7일간의 매출 추이를 조회합니다.
     *
     * @param request 지점 ID를 포함한 요청 객체 (BranchReq)
     * @return ResponseEntity<List<Long>> 최근 7일간의 일별 매출액 리스트를 포함한 ResponseEntity
     * @throws CustomException 지점 ID가 유효하지 않거나 데이터 조회 중 오류가 발생한 경우
     */
    @GetMapping("/trend/7-day")
    public ResponseEntity<List<Long>> getSalesTrend7Days(@ModelAttribute @Valid BranchIdReq request) {
        List<Long> salesTrend = branchService.getSalesTrend7Days(request.branchId());
        return ResponseEntity.ok(salesTrend);
    }

    /**
     * 40. 최근 7일 매출 성장률
     * GET/api/sales/growth/trend/7-day?{param}
     * @param branchId 지점 ID
     * @return 최근 7일 매출 성장률 리스트
     */
    @GetMapping("/growth/trend/7-day")
    public ResponseEntity<List<Double>> getSalesGrowthTrend7Days(@ModelAttribute @Valid BranchIdReq request) {
        List<Double> growthTrend = branchService.getSalesGrowthTrend7Days(request.branchId(), LocalDate.now());
        return ResponseEntity.ok(growthTrend);
    }

    /**
     * 1. 오늘 총 매출액(지점)
     * GET/api/sales/today?{param}
     * @param branchId 지점 ID
     * @return 헤당 지점의 오늘 총 매출액
     */
    @GetMapping("/today")
    public ResponseEntity<?> getTodaySales(@ModelAttribute @Valid BranchIdReq request) {
        return ResponseEntity.ok(branchService.getTodaysTotalSales(request.branchId(), LocalDate.now()));
    }

    /**
     * 1. 오늘 총 매출액(본사)
     * GET/api/sales/today
     * @return 오늘 총 매출액
     */
    @GetMapping("/today")
    public ResponseEntity<?> getTodaySales() {
        return ResponseEntity.ok(productOrderService.getDayTotalSales(LocalDate.now()));
    }

    /**
     * 2. 이번 주 총 매출액(지점)
     * GET/api/sales/this-week?{param}
     * @param branchId 지점 ID
     * @return 해당 지점의 이번 주 총 매출액
     */
    @GetMapping("/this-week")
    public ResponseEntity<?> getThisWeekSales(@ModelAttribute @Valid BranchIdReq request) {
        return ResponseEntity.ok(branchService.getWeekTotalSales(request.branchId(), LocalDate.now()));
    }

    /**
     * 2. 이번 주 총 매출액(본사)
     * GET/api/sales/this-week
     * @return 이번 주 총 매출액
     */
    @GetMapping("/this-week")
    public ResponseEntity<?> getThisWeekSales() {
        return ResponseEntity.ok(productOrderService.getWeekTotalSales(LocalDate.now()));
    }

    /**
     * 3. 이번 달 총 매출액(지점)
     * GET/api/sales/this-month?{param}
     * @param branchId 지점 ID
     * @return 해당 지점의 이번 달 총 매출액
     */
    @GetMapping("/this-month")
    public ResponseEntity<?> getThisMonthSales(@ModelAttribute @Valid BranchIdReq request) {
        return ResponseEntity.ok(branchService.getMonthTotalSales(request.branchId(), LocalDate.now()));
    }

    /**
     * 3. 이번 달 총 매출액(본사)
     * GET/api/sales/this-month
     * @return 이번 달 총 매출액
     */
    @GetMapping("/this-month")
    public ResponseEntity<?> getThisMonthSales() {
        return ResponseEntity.ok(productOrderService.getMonthTotalSales(LocalDate.now()));
    }

    /**
     * 4. 이번 달 총 매출액 상승률(지점)
     * GET/api/sales/growth/this-month?{param}
     * @param branchId 지점 ID
     * @return 해당 지점의 이번 달 총 매출액 상승률
     */
    @GetMapping("/growth/this-month")
    public ResponseEntity<?> getThisMonthSalesGrowth(@ModelAttribute @Valid BranchIdReq request) {
        return ResponseEntity.ok(branchService.getMonthSalesIncreasePercentage(request.branchId(), LocalDate.now()));
    }

    /**
     * 4. 이번 달 총 매출액 상승률(본사)
     * GET/api/sales/growth/this-month
     * @return 이번 달 총 매출액 상승률
     */
    @GetMapping("/growth/this-month")
    public ResponseEntity<?> getThisMonthSalesGrowth() {
        return ResponseEntity.ok(productOrderService.getMonthSalesIncreaseRate(LocalDate.now()));
    }

    /**
     * 6. 최근 12달 매출 추이 그래프(지점)
     * GET/api/sales/trend/12-month?{param}
     * @param branchId 지점 ID
     * @return 해당 지점의 최근 12달 매출 추이 그래프
     */
    @GetMapping("/trend/12-month")
    public ResponseEntity<?> getSalesTrend12Months(@ModelAttribute @Valid BranchIdReq request) {
        return ResponseEntity.ok(branchService.getSalesForLast12Months(request.branchId(), LocalDate.now()));
    }

    /**
     * 6. 최근 12달 매출 추이 그래프(본사)
     * GET/api/sales/trend/12-month
     * @return 본사의 최근 12달 매출 추이 그래프
     */
    @GetMapping("/trend/12-month")
    public ResponseEntity<?> getSalesTrend12Months() {
        return ResponseEntity.ok(productOrderService.getMonthlySales(LocalDate.now()));
    }

    /**
     * 9. 최근 5주간의 매출 추이
     * GET/api/sales/trend/5-week?{param}
     * @param branchId 지점 ID
     * @return 해당 지점의 최근 5주간의 매출 추이
     */
    @GetMapping("/trend/5-week")
    public ResponseEntity<?> getSalesTrend5Weeks(@ModelAttribute @Valid BranchIdReq request) {
        return ResponseEntity.ok(branchService.getSalesForLast5Weeks(request.branchId(), LocalDate.now()));
    }

    /**
     * 9. 최근 5주간의 매출 추이(본사)
     * GET/api/sales/trend/5-week
     * @return 본사의 최근 5주간의 매출 추이
     */
    @GetMapping("/trend/5-week")
    public ResponseEntity<?> getSalesTrend5Weeks() {
        return ResponseEntity.ok(productOrderService.getWeeklySales(LocalDate.now()));
    }

    /**
     * 10. 금년 1~12월의 매출
     * GET/api/sales/monthly?{param}
     * @param branchId 지점 ID
     * @return 해당 지점의 금년 1~12월의 매출
     */
    @GetMapping("/monthly")
    public ResponseEntity<?> getMonthlySales(@ModelAttribute @Valid BranchIdReq request) {
        return ResponseEntity.ok(branchService.getSalesForThisYear(request.branchId(), LocalDate.now()));
    }

    /**
     * 10. 금년 1~12월의 매출(본사)
     * GET/api/sales/monthly
     * @return 본사의 금년 1~12월의 매출
     */
    @GetMapping("/monthly")
    public ResponseEntity<?> getMonthlySales() {
        return ResponseEntity.ok(productOrderService.getYearlySales(LocalDate.now()));
    }

    /**
     * 27. 최근 12달 매출 성장률
     * GET/api/sales/growth/trend/12-month?{param}
     * @param branchId 지점 ID
     * @return 최근 12달 매출 성장률 리스트
     */
    @GetMapping("/growth/trend/12-month")
    public ResponseEntity<?> getSalesGrowthTrend12Months(@ModelAttribute @Valid BranchIdReq request) {
        return ResponseEntity.ok(branchService.getSalesGrowthRateForLast12Months(request.branchId(), LocalDate.now()));
    }
}
