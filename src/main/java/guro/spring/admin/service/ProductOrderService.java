package guro.spring.admin.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import guro.spring.admin.Utils;
import guro.spring.admin.dto.repo.ProductOrderRepoDTO.BestsellerStats;
import guro.spring.admin.dto.repo.ProductOrderRepoDTO.QuarterlyIngredientUsageStats;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.ProductOrder;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.exception.ErrorEnum;
import guro.spring.admin.repository.ProductOrderRepo;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductOrderService {
    private final ProductOrderRepo productOrderRepo;
    private final Utils utils;

    public ProductOrder getByIdOrException(long orderId) {
        return productOrderRepo.findById(orderId).orElseThrow(() -> new CustomException(ErrorEnum.ORDER_NOT_FOUND));
    }

    /**
     * 특정 지점의 특정 날짜 총 매출액을 조회합니다.
     *
     * @param branch 총 매출을 계산할 지점 엔티티
     * @param date   매출을 조회할 특정 날짜
     * @return 지정된 지점과 날짜의 총 매출액을 long 값으로 반환
     */
    public long getDayTotalSalesFromBranch(Branch branch, LocalDate date) {
        return productOrderRepo.getBranchSalesFromDate(date, branch);
    }

    /**
     * 특정 지점의 특정 기간 동안의 총 매출액을 조회합니다.
     *
     * @param branch    총 매출을 계산할 지점 엔티티
     * @param startDate 매출을 조회할 기간의 시작 날짜
     * @param endDate   매출을 조회할 기간의 종료 날짜
     * @return 지정된 지점과 기간의 총 매출액을 long 값으로 반환
     */
    public long getDateBetweenTotalSalesFromBranch(Branch branch, LocalDate startDate, LocalDate endDate) {
        return productOrderRepo.getBranchSalesBetweenDates(branch, startDate, endDate);
    }

    /**
     * 1번(본사)
     * 특정 날짜의 전체 매출액을 조회합니다.
     *
     * @param date 매출을 계산할 날짜
     * @return 지정된 날짜의 총 매출액을 long 값으로 반환
     */
    public long getDayTotalSales() {
        LocalDate date = LocalDate.now();
        return productOrderRepo.getSalesFromDate(date);
    }

    /**
     *
     * 특정 기간 동안의 전체 매출액을 조회합니다.
     *
     * @param startDate 매출을 조회할 기간의 시작 날짜
     * @param endDate   매출을 조회할 기간의 종료 날짜
     * @return 지정된 기간의 총 매출액을 long 값으로 반환
     */
    public long getDateBetweenTotalSales(LocalDate startDate, LocalDate endDate) {
        return productOrderRepo.getSalesBetweenDates(startDate, endDate);
    }

    /**
     * 주어진 날짜가 속한 주의 총 매출액을 계산합니다.
     * 주간 범위는 일요일부터 토요일까지입니다.
     *
     * @param date 주간 날짜 범위를 계산하기 위한 기준 날짜
     * @return 주어진 날짜가 속한 주의 총 매출액
     */
    public long getWeekTotalSales(LocalDate date) {
        List<LocalDate> weekDates = utils.generateWeekDateRange(date);
        // 이번주의 시작 날짜 (일요일)
        LocalDate startDate = weekDates.get(0);
        // 이번주의 끝 날짜 (토요일)
        LocalDate endDate = weekDates.get(1);
        return productOrderRepo.getSalesBetweenDates(startDate, endDate);
    }

    /**
     * 해당 달의 총 매출액을 계산합니다.
     * 
     * @param date 매출 계산을 위한 기준 날짜
     * @return 지정된 달의 총 매출액을 long 값으로 반환
     */
    public long getMonthTotalSales(LocalDate date) {
        // 이번달의 시작 날짜
        LocalDate startDate = date.withDayOfMonth(1);
        // 이번달의 마지막 날짜
        LocalDate endDate = date.withDayOfMonth(date.lengthOfMonth());
        return productOrderRepo.getSalesBetweenDates(startDate, endDate);
    }

    /**
     * 특정 지점의 전체 주문 내역을 페이지네이션하여 조회합니다.
     * 
     * @param pageable 페이지네이션 정보를 담은 객체 (페이지 번호, 페이지 크기 등)
     * @param branch   주문을 조회할 지점 엔티티
     * @return 해당 지점의 모든 주문을 페이지네이션하여 담은 Page 객체
     */
    public Page<ProductOrder> getOrdersFromBranch(Pageable pageable, Branch branch) {
        return productOrderRepo.findAllByBranch(branch, pageable);
    }

    /**
     * 특정 지점의 주문 내역을 지정된 날짜 범위로 필터링하여 페이지네이션하여 조회합니다.
     *
     * @param pageable  페이지네이션 정보를 담은 객체 (페이지 번호, 페이지 크기 등)
     * @param branch    주문을 조회할 지점 엔티티
     * @param startDate 조회 시작 날짜
     * @param endDate   조회 종료 날짜
     * @return 지점의 필터링된 주문 내역을 담은 Page 객체
     */
    public Page<ProductOrder> getOrdersFromBranchBetweenDates(
            Pageable pageable, Branch branch, LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
        return productOrderRepo.findAllByBranchAndDateBetween(branch, startDateTime, endDateTime, pageable);
    }

    /**
     * 모든 주문 내역을 페이지네이션하여 조회합니다.
     *
     * @param pageable 페이지네이션 정보를 담은 객체 (페이지 번호, 페이지 크기 등)
     * @return 전체 주문 내역을 페이지네이션하여 담은 Page 객체
     */
    public Page<ProductOrder> getOrders(Pageable pageable) {
        return productOrderRepo.findAll(pageable);
    }

    /**
     * 특정 날짜 범위의 주문 내역을 페이지네이션하여 조회합니다.
     * 
     * @param pageable  페이지네이션 정보를 담은 객체 (페이지 번호, 페이지 크기 등)
     * @param startDate 조회 시작 날짜
     * @param endDate   조회 종료 날짜
     * @return 해당 기간의 모든 주문을 페이지네이션하여 담은 Page 객체
     */
    public Page<ProductOrder> getOrdersBetweenDates(
            Pageable pageable, LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
        return productOrderRepo.findAllByDateBetween(startDateTime, endDateTime, pageable);
    }

    /**
     * 피크 타임(주문이 가장 많은 시간대)을 조회합니다.
     *
     * @return 주문량이 가장 많은 시간대를 정수로 반환 (0-23)
     *         데이터가 없는 경우 -1을 반환할 수 있습니다.
     */
    public int getPeakTime() {
        return productOrderRepo.getPeakTime().orElse(-1);
    }

    /**
     * 특정 지점의 특정 월의 쿠폰 사용 금액을 조회합니다.
     *
     * @param date   쿠폰 사용 금액을 조회할 월(년도와 월 정보 사용)
     * @param branch 쿠폰 사용 금액을 조회할 지점
     * @return 해당 월의 총 쿠폰 사용 금액
     */
    public long getTotalCouponAmountForMonth(LocalDate date, Branch branch) {
        return productOrderRepo.getTotalCouponAmountForMonth(date, branch);
    }

    /**
     * 특정 지점의 특정 월의 총 매출액을 조회합니다.
     *
     * @param date   매출을 조회할 월 (년도와 월 정보 사용)
     * @param branch 매출을 조회할 지점
     * @return 해당 월의 총 매출액을 long 값으로 반환
     */
    public long getTotalSalesForMonth(LocalDate date, Branch branch) {
        return productOrderRepo.getTotalSalesForMonth(date, branch).orElse(0L);
    }

    /**
     * 특정 지점의 이번 달 베스트셀러 5개 상품을 조회합니다.
     *
     * @param branch 베스트셀러를 조회할 지점 객체
     * @return 이번 달 해당 지점의 베스트셀러 상품 5개 (판매량 내림차순)
     *         - BestsellerStats 객체는 상품 정보와 총 판매량을 포함합니다.
     */
    public List<BestsellerStats> getTop5BestsellersThisMonthFromBranch(Branch branch) {
        List<BestsellerStats> top5 = productOrderRepo.findTop5BestsellersThisMonthFromBranch(branch);
        return top5;
    }

    /**
     * 이번 달 베스트셀러 5개 상품을 조회합니다.
     *
     * @return 이번 달 전체 지점의 베스트셀러 상품 5개 (판매량 내림차순)
     *         - BestsellerStats 객체는 상품 정보와 총 판매량을 포함합니다.
     */
    public List<BestsellerStats> getTop5BestsellersThisMonth() {
        List<BestsellerStats> top5 = productOrderRepo.findTop5BestsellersThisMonth();
        return top5;
    }

    /**
     * 특정 지점의 분기별 재료 사용량 통계를 조회합니다.
     * 이 메서드는 해당 지점에서 각 재료가 분기별로 얼마나 사용되었는지를 조회합니다.
     *
     * @param branch 분기별 재료 사용량을 조회할 지점 객체
     * @return 해당 지점의 분기별 재료 사용량 통계 리스트.
     *         각 QuarterlyIngredientUsageStats 객체는 다음 정보를 포함합니다:
     *         - 재료 이름
     *         - 분기 (Q1, Q2, Q3, Q4)
     *         - 해당 분기의 총 사용량
     */
    public List<QuarterlyIngredientUsageStats> getQuarterlyIngredientUsageStatsFromBranch(Branch branch) {
        return productOrderRepo.findQuarterlyIngredientUsageStatsFromBranch(branch);
    }

    /**
     * 전체 주문 데이터에 대해 특정 월의 쿠폰 사용 금액을 조회합니다.
     *
     * @param date 쿠폰 사용 금액을 조회할 월(년도와 월 정보 사용)
     * @return 해당 월의 총 쿠폰 사용 금액
     */
    public long getTotalCouponAmountForMonthAll(LocalDate date) {
        return productOrderRepo.getTotalCouponAmountForMonthAll(date);
    }

    /**
     * 전체 주문 데이터에 대해 특정 월의 총 매출액을 조회합니다.
     *
     * @param date 매출을 조회할 월 (년도와 월 정보 사용)
     * @return 해당 월의 총 매출액을 long 값으로 반환
     */
    public long getTotalSalesForMonthAll(LocalDate date) {
        return productOrderRepo.getTotalSalesForMonthAll(date).orElse(0L);
    }
}
