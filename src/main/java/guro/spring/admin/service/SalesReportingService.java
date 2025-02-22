package guro.spring.admin.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import guro.spring.admin.Utils;
import guro.spring.admin.dto.resp.OrderDetailResp;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.Option;
import guro.spring.admin.entity.Product;
import guro.spring.admin.entity.ProductOrder;
import guro.spring.admin.entity.ProductOrderDetail;
import guro.spring.admin.entity.ProductOrderDetailOption;
import guro.spring.admin.exception.CustomException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SalesReportingService {
    private final ProductOrderService productOrderService;
    private final Utils utils;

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
        long prevDaySales = productOrderService.getDayTotalSalesFromBranch(branch, prevDate);
        long curDaySales = productOrderService.getDayTotalSalesFromBranch(branch, date);
        try {
            double increasePercentage = (double) (curDaySales - prevDaySales) / (prevDaySales / 100.0);
            return Double.isFinite(increasePercentage) ? increasePercentage : 0.0;
        } catch (ArithmeticException e) {
            return 0.0;
        }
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
        return productOrderService.getOrdersFromBranchBetweenDates(pageable, branch, startDate, endDate);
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
        long prevMonthSales = getMonthlySalesFromBranch(branch, utils.getPreviousMonthDates(today));
        long curMonthSales = getMonthlySalesFromBranch(branch, utils.getCurrentMonthDates(today));

        if (prevMonthSales == 0) {
            return 0;
        }

        double increasePercentage = (curMonthSales - prevMonthSales) / (prevMonthSales / 100.0);
        return Double.isFinite(increasePercentage) ? increasePercentage : 0;
    }

    private long getMonthlySalesFromBranch(Branch branch, List<LocalDate> dates) {
        LocalDate startDate = dates.get(0);
        LocalDate endDate = dates.get(1);
        return productOrderService.getDateBetweenTotalSalesFromBranch(branch, startDate, endDate);
    }

    public Page<ProductOrder> getOrders(Pageable pageable, LocalDate startDate, LocalDate endDate) {
        return productOrderService.getOrdersBetweenDates(pageable, startDate, endDate);
    }

    public Page<ProductOrder> getOrders(Pageable pageable, Branch branch) {
        return productOrderService.getOrdersFromBranch(pageable, branch);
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
        ProductOrder productOrder = productOrderService.getByIdOrException(orderId);
        List<OrderDetailResp.ProductDTO> productDTOs = new ArrayList<>();
    
        // 주문 상세 정보를 DTO로 변환
        for (ProductOrderDetail pod : productOrder.getPods()) {
            productDTOs.add(convertToProductDTO(pod));
        }
    
        return OrderDetailResp.builder()
                .id(productOrder.getId())
                .date(productOrder.getDate())
                .billedAmount(productOrder.getBilledAmount())
                .products(productDTOs)
                .build();
    }
    
    private OrderDetailResp.ProductDTO convertToProductDTO(ProductOrderDetail pod) {
        Product product = pod.getProduct();
        List<OrderDetailResp.OptionDTO> optionDTOs = new ArrayList<>();
    
        // 메뉴 옵션 정보를 DTO로 변환
        for (ProductOrderDetailOption podo : pod.getPodos()) {
            optionDTOs.add(convertToOptionDTO(podo));
        }
    
        return OrderDetailResp.ProductDTO.builder()
                .name(product.getName())
                .price(product.getPrice())
                .options(optionDTOs)
                .quantity(pod.getQuantity())
                .build();
    }
    
    private OrderDetailResp.OptionDTO convertToOptionDTO(ProductOrderDetailOption podo) {
        Option option = podo.getOption();
        return OrderDetailResp.OptionDTO.builder()
                .name(option.getName())
                .price(option.getPrice())
                .build();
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
        long thisMonthSales = productOrderService.getMonthTotalSales(today);
        // 저번달 매출
        LocalDate lastMonth = today.minusMonths(1);
        long lastMonthSales = productOrderService.getMonthTotalSales(lastMonth);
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
            long sales = productOrderService.getMonthTotalSales(date);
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
            long sales = productOrderService.getWeekTotalSales(date);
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
            long sales = productOrderService.getMonthTotalSales(date);
            yearlySales.add(sales);
        }
        return yearlySales;
    }
}
