package guro.spring.admin.controller;

import java.time.LocalDate;
import java.util.List;

import guro.spring.admin.service.ProductOrderService;
import guro.spring.admin.service.SalesReportingService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import guro.spring.admin.dto.req.BranchIdReq;
import guro.spring.admin.service.BranchSalesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@RequestMapping("/api/sales")
@RequiredArgsConstructor
@RestController
@PreAuthorize("isAuthenticated()")
public class SalesController {
    private final ProductOrderService productOrderService;
    private final BranchSalesService bsService;
    private final SalesReportingService salesReportingService;

    /**
     * 37번
     * 특정 지점의 최근 7일간의 매출 추이를 조회합니다.
     *
     * @param request 지점 ID를 포함한 요청 객체 (BranchReq)
     * @return ResponseEntity<List<Long>> 최근 7일간의 일별 매출액 리스트를 포함한 ResponseEntity
     */
    @GetMapping("/trend/7-day")
    public ResponseEntity<List<Long>> getSalesTrend7Days(@ModelAttribute @Valid BranchIdReq request) {
        List<Long> salesTrend = bsService.getSalesTrend7Days(request.branchId());
        return ResponseEntity.ok(salesTrend);
    }

    /**
     * 40. 최근 7일 매출 성장률
     * GET/api/sales/growth/trend/7-day?{param}
     * @param request 지점 ID를 포함하는 요청 객체
     * @return 최근 7일 매출 성장률 리스트
     */
    @GetMapping("/growth/trend/7-day")
    public ResponseEntity<List<Double>> getSalesGrowthTrend7Days(@ModelAttribute @Valid BranchIdReq request) {
        List<Double> growthTrend = bsService.getSalesGrowthTrend7Days(request.branchId());
        return ResponseEntity.ok(growthTrend);
    }

    /**
     * 1. 오늘 총 매출액(지점)
     * GET/api/sales/today?{param}
     * @param request 지점 ID를 포함하는 요청 객체
     * @return 헤당 지점의 오늘 총 매출액
     */
    @GetMapping("/today")
    public ResponseEntity<?> getTodaySales(@ModelAttribute @Valid BranchIdReq request) {
        return ResponseEntity.ok(bsService.getTodaysTotalSales(request.branchId()));
    }

    /**
     * 1. 오늘 총 매출액(본사)
     * GET/api/sales/today/all
     * @return 오늘 총 매출액
     */
    @GetMapping("/today/all")
    public ResponseEntity<?> getTodaySales() {
        return ResponseEntity.ok(productOrderService.getDayTotalSales());
    }

    /**
     * 2. 이번 주 총 매출액(지점)
     * GET/api/sales/this-week?{param}
     * @param request 지점 ID를 포함하는 요청 객체
     * @return 해당 지점의 이번 주 총 매출액
     */
    @GetMapping("/this-week")
    public ResponseEntity<?> getThisWeekSales(@ModelAttribute @Valid BranchIdReq request) {
        return ResponseEntity.ok(bsService.getWeekTotalSales(request.branchId()));
    }

    /**
     * 2. 이번 주 총 매출액(본사)
     * GET/api/sales/this-week/all
     * @return 이번 주 총 매출액
     */
    @GetMapping("/this-week/all")
    public ResponseEntity<?> getThisWeekSales() {
        return ResponseEntity.ok(productOrderService.getWeekTotalSales(LocalDate.now()));
    }

    /**
     * 3. 이번 달 총 매출액(지점)
     * GET/api/sales/this-month?{param}
     * @param request 지점 ID를 포함하는 요청 객체
     * @return 해당 지점의 이번 달 총 매출액
     */
    @GetMapping("/this-month")
    public ResponseEntity<?> getThisMonthSales(@ModelAttribute @Valid BranchIdReq request) {
        return ResponseEntity.ok(bsService.getMonthTotalSales(request.branchId()));
    }

    /**
     * 3. 이번 달 총 매출액(본사)
     * GET/api/sales/this-month/all
     * @return 이번 달 총 매출액
     */
    @GetMapping("/this-month/all")
    public ResponseEntity<?> getThisMonthSales() {
        return ResponseEntity.ok(productOrderService.getMonthTotalSales(LocalDate.now()));
    }

    /**
     * 4. 이번 달 총 매출액 상승률(지점)
     * GET/api/sales/growth/this-month?{param}
     * @param request 지점 ID를 포함하는 요청 객체
     * @return 해당 지점의 이번 달 총 매출액 상승률
     */
    @GetMapping("/growth/this-month")
    public ResponseEntity<?> getThisMonthSalesGrowth(@ModelAttribute @Valid BranchIdReq request) {
        return ResponseEntity.ok(bsService.getMonthSalesIncreasePercentage(request.branchId()));
    }

    /**
     * 4. 이번 달 총 매출액 상승률(본사)
     * GET/api/sales/growth/this-month/all
     * @return 이번 달 총 매출액 상승률
     */
    @GetMapping("/growth/this-month/all")
    public ResponseEntity<?> getThisMonthSalesGrowth() {
        return ResponseEntity.ok(salesReportingService.getMonthSalesIncreaseRate());
    }

    /**
     * 6. 최근 12달 매출 추이 그래프(지점)
     * GET/api/sales/trend/12-month?{param}
     * @param request 지점 ID를 포함하는 요청 객체
     * @return 해당 지점의 최근 12달 매출 추이 그래프
     */
    @GetMapping("/trend/12-month")
    public ResponseEntity<?> getSalesTrend12Months(@ModelAttribute @Valid BranchIdReq request) {
        return ResponseEntity.ok(bsService.getSalesForLast12Months(request.branchId()));
    }

    /**
     * 6. 최근 12달 매출 추이 그래프(본사)
     * GET/api/sales/trend/12-month/all
     * @return 본사의 최근 12달 매출 추이 그래프
     */
    @GetMapping("/trend/12-month/all")
    public ResponseEntity<?> getSalesTrend12Months() {
        return ResponseEntity.ok(salesReportingService.getMonthlySales());
    }

    /**
     * 9. 최근 5주간의 매출 추이
     * GET/api/sales/trend/5-week?{param}
     * @param request 지점 ID를 포함하는 요청 객체
     * @return 해당 지점의 최근 5주간의 매출 추이
     */
    @GetMapping("/trend/5-week")
    public ResponseEntity<?> getSalesTrend5Weeks(@ModelAttribute @Valid BranchIdReq request) {
        return ResponseEntity.ok(bsService.getSalesForLast5Weeks(request.branchId()));
    }

    /**
     * 9. 최근 5주간의 매출 추이(본사)
     * GET/api/sales/trend/5-week/all
     * @return 본사의 최근 5주간의 매출 추이
     */
    @GetMapping("/trend/5-week/all")
    public ResponseEntity<?> getSalesTrend5Weeks() {
        return ResponseEntity.ok(salesReportingService.getWeeklySales());
    }

    /**
     * 10. 작년 1~12월의 매출
     * GET/api/sales/monthly?{param}
     * @param request 지점 ID를 포함하는 요청 객체
     * @return 해당 지점의 작년 1~12월의 매출
     */
    @GetMapping("/monthly")
    public ResponseEntity<?> getMonthlySales(@ModelAttribute @Valid BranchIdReq request) {
        return ResponseEntity.ok(bsService.getSalesForThisYear(request.branchId()));
    }

    /**
     * 10. 작년 1~12월의 매출(본사)
     * GET/api/sales/monthly/all
     * @return 본사의 작년 1~12월의 매출
     */
    @GetMapping("/monthly/all")
    public ResponseEntity<?> getMonthlySales() {
        return ResponseEntity.ok(salesReportingService.getYearlySales());
    }

    /**
     * 27. 최근 12달 매출 성장률
     * GET/api/sales/growth/trend/12-month?{param}
     * @param request 지점 ID를 포함하는 요청 객체
     * @return 최근 12달 매출 성장률 리스트
     */
    @GetMapping("/growth/trend/12-month")
    public ResponseEntity<?> getSalesGrowthTrend12Months(@ModelAttribute @Valid BranchIdReq request) {
        return ResponseEntity.ok(bsService.getSalesGrowthRateForLast12Months(request.branchId()));
    }
}
