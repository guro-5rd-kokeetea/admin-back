package guro.spring.admin.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import guro.spring.admin.Utils;
import guro.spring.admin.dto.repo.ProductOrderRepoDTO.BestsellerStats;
import guro.spring.admin.dto.repo.ProductOrderRepoDTO.QuarterlyIngredientUsageStats;
import guro.spring.admin.dto.resp.OrderDetailResp;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.Option;
import guro.spring.admin.entity.Product;
import guro.spring.admin.entity.ProductOrder;
import guro.spring.admin.entity.ProductOrderDetail;
import guro.spring.admin.entity.ProductOrderDetailOption;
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
        // 이번주의 시작 날짜 (일요일)
        LocalDate startDate = date.minusDays(date.getDayOfWeek().getValue());
        // 이번주의 끝 날짜 (토요일)
        LocalDate endDate = startDate.plusDays(6);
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
     * 현재 달과 이전 달의 매출을 비교하여 매출 증가율을 계산합니다.
     * 이전 달의 매출이 0원인 경우 증가율을 0%로 반환합니다.
     *
     * @return 매출 증가율(%). 양수는 증가, 음수는 감소를 나타냅니다.
     *         예) 10.5는 10.5% 증가, -5.0은 5% 감소를 의미
     */
    public double getMonthSalesIncreaseRate() {
        LocalDate today = LocalDate.now();
        // 이번달 매출
        long thisMonthSales = getMonthTotalSales(today);
        // 저번달 매출
        LocalDate lastMonth = today.minusMonths(1);
        long lastMonthSales = getMonthTotalSales(lastMonth);
        // 저번달 매출이 0인 경우 0을 반환
        if (lastMonthSales == 0) {
            return 0;
        }
        double ret = (double) (thisMonthSales - lastMonthSales) / (lastMonthSales / 100.0);

        // ret 이 NaN이거나 무한대인 경우 0을 반환
        return Double.isFinite(ret) ? ret : 0;
    }

    /**
     * 주어진 날짜로부터 최근 12개월 동안의 월별 매출 데이터를 조회합니다.
     *
     * @return 지난 12개월 동안의 월별 매출 총액을 담은 리스트입니다.
     *         가장 최근 달부터 과거 순으로 정렬되어 있습니다. (인덱스 0 = 현재 달, 인덱스 11 = 12개월 전)
     */
    public List<Long> getMonthlySales() {
        LocalDate today = LocalDate.now();
        List<Long> monthlySales = new ArrayList<>();
        // 최근 12개월 간의 매출을 리스트에 추가
        for (int i = 0; i < 12; i++) {
            LocalDate date = today.minusMonths(i);
            long sales = getMonthTotalSales(date);
            monthlySales.add(sales);
        }
        return monthlySales;
    }

    /**
     * 9번(본사)
     * 주어진 날짜로부터 최근 5주 동안의 주별 매출 데이터를 조회합니다.
     *
     * @return 지난 5주 동안의 주별 매출 총액을 담은 리스트입니다.
     *         가장 최근 주부터 과거 순으로 정렬되어 있습니다. (인덱스 0 = 현재 주, 인덱스 4 = 5주 전)
     */
    public List<Long> getWeeklySales() {
        LocalDate today = LocalDate.now();
        List<Long> weeklySales = new ArrayList<>();
        // 최근 5주 간의 매출을 리스트에 추가
        for (int i = 0; i < 5; i++) {
            LocalDate date = today.minusWeeks(i);
            long sales = getWeekTotalSales(date);
            weeklySales.add(sales);
        }
        return weeklySales;
    }

    /**
     * 10번(본사)
     * 현재 연도의 1월부터 12월까지의 월별 매출액을 조회합니다.
     *
     * @return 1월부터 12월까지 순서대로 정렬된 월별 매출액 리스트.
     *         리스트의 인덱스는 (월-1)을 의미합니다. (예: 인덱스 0 = 1월 매출)
     */
    public List<Long> getYearlySales() {
        LocalDate today = LocalDate.now();
        List<Long> yearlySales = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            LocalDate date = LocalDate.of(today.getYear()-1, i, 1);
            long sales = getMonthTotalSales(date);
            yearlySales.add(sales);
        }
        return yearlySales;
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
     * 주문 ID를 기반으로 주문 상세 정보를 조회합니다.
     * 주문한 상품 목록, 각 상품의 옵션 정보, 수량, 금액 등 상세 정보를 포함합니다.
     *
     * @param orderId 조회할 주문의 ID
     * @return OrderDetailResp 주문 상세 정보가 담긴 응답 객체
     * @throws CustomException 해당 주문 ID가 존재하지 않을 경우 발생
     */
    public OrderDetailResp getDetail(long orderId) {
        ProductOrder productOrder = getByIdOrException(orderId);
        List<OrderDetailResp.ProductDTO> productDTOs = new ArrayList<>();

        // 주문 상세 정보를 DTO로 변환
        // 메뉴 정보를 DTO로 변환
        for (ProductOrderDetail pod : productOrder.getPods()) {
            Product product = pod.getProduct();
            List<OrderDetailResp.OptionDTO> optionDTOs = new ArrayList<>();

            // 메뉴 옵션 정보를 DTO로 변환
            for (ProductOrderDetailOption podo : pod.getPodos()) {
                Option option = podo.getOption();
                optionDTOs.add(OrderDetailResp.OptionDTO.builder()
                        .name(option.getName())
                        .price(option.getPrice())
                        .build());
            }

            productDTOs.add(OrderDetailResp.ProductDTO.builder()
                    .name(product.getName())
                    .price(product.getPrice())
                    .options(optionDTOs)
                    .quantity(pod.getQuantity())
                    .build());
        }

        OrderDetailResp resp = OrderDetailResp.builder()
                .id(productOrder.getId())
                .date(productOrder.getDate())
                .billedAmount(productOrder.getBilledAmount())
                .products(productDTOs)
                .build();

        return resp;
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
     * 지점의 주문 내역을 날짜 범위에 따라 페이지네이션하여 조회합니다.
     * 날짜 범위가 지정되지 않은 경우 해당 지점의 전체 주문을 조회합니다.
     *
     * @param pageable  페이지네이션 정보를 담은 객체
     * @param branch    주문을 조회할 지점 엔티티
     * @param startDate 조회 시작 날짜 (null 가능)
     * @param endDate   조회 종료 날짜 (null 가능)
     * @return 지점의 주문 내역을 담은 Page 객체
     */
    public Page<ProductOrder> getOrders(Pageable pageable, Branch branch, LocalDate startDate, LocalDate endDate) {
        return getOrdersFromBranchBetweenDates(pageable, branch, startDate, endDate);
    }

    /**
     * 특정 지점의 전월 대비 당월 매출 증가율을 계산합니다.
     *
     * @param branch 매출 증가율을 계산할 지점 엔티티
     * @param today  기준이 되는 현재 날짜
     * @return 전월 대비 매출 증가율(백분율).
     *         전월 매출이 0인 경우 또는 계산 중 ArithmeticException이 발생하는 경우 0을 반환
     */
    public double calculateMonthSalesIncreaseRate(Branch branch, LocalDate today) {
        List<LocalDate> dates = utils.getCurrentMonthDates(today);
        LocalDate curMonthStartDate = dates.get(0);
        LocalDate curMonthEndDate = dates.get(1);

        dates = utils.getPreviousMonthDates(today);
        LocalDate prevMonthStartDate = dates.get(0);
        LocalDate prevMonthEndDate = dates.get(1);
        // 저번달 총 매출
        long prevMonthSales = getDateBetweenTotalSalesFromBranch(branch, prevMonthStartDate,
                prevMonthEndDate);
        // 이번달 총 매출
        long curMonthSales = getDateBetweenTotalSalesFromBranch(branch, curMonthStartDate,
                curMonthEndDate);
        // 매출 상승률
        try {
            double increasePercentage = (curMonthSales - prevMonthSales) / (prevMonthSales / 100.0);
            return Double.isFinite(increasePercentage) ? increasePercentage : 0;
        } catch (ArithmeticException e) {
            return 0;
        }
    }

    /**
     * 특정 지점의 전일 대비 일일 매출 증가율을 계산합니다.
     *
     * @param branch 매출 증가율을 계산할 지점 엔티티
     * @param date   매출 증가율을 계산할 날짜
     * @return 전일 대비 매출 증가율(백분율). 전일 매출이 0이거나
     *         산술 예외가 발생하는 경우 0.0을 반환
     */
    public Double calculateDaySalesIncreaseRate(Branch branch, LocalDate date) {
        LocalDate prevDate = date.minusDays(1);
        long prevDaySales = getDayTotalSalesFromBranch(branch, prevDate);
        long curDaySales = getDayTotalSalesFromBranch(branch, date);
        try {
            double increasePercentage = (double) (curDaySales - prevDaySales) / (prevDaySales / 100.0);
            return Double.isFinite(increasePercentage) ? increasePercentage : 0.0;
        } catch (ArithmeticException e) {
            return 0.0;
        }
    }

    public Page<ProductOrder> getOrders(Pageable pageable, LocalDate startDate, LocalDate endDate) {
        return getOrdersBetweenDates(pageable, startDate, endDate);
    }

    public Page<ProductOrder> getOrders(Pageable pageable, Branch branch) {
        return getOrdersFromBranch(pageable, branch);
    }

    /**
     * 전체 주문 데이터에 대해 특정 월의 쿠폰 사용 금액을 조회합니다.
     *
     * @param date   쿠폰 사용 금액을 조회할 월(년도와 월 정보 사용)
     * @return 해당 월의 총 쿠폰 사용 금액
     */
    public long getTotalCouponAmountForMonthAll(LocalDate date) {
        return productOrderRepo.getTotalCouponAmountForMonthAll(date);
    }

    /**
     * 전체 주문 데이터에 대해 특정 월의 총 매출액을 조회합니다.
     *
     * @param date   매출을 조회할 월 (년도와 월 정보 사용)
     * @return 해당 월의 총 매출액을 long 값으로 반환
     */
    public long getTotalSalesForMonthAll(LocalDate date) {
        return productOrderRepo.getTotalSalesForMonthAll(date).orElse(0L);
    }
}
