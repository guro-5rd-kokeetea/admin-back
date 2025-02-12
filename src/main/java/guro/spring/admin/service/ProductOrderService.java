package guro.spring.admin.service;

import java.time.LocalDate;

import guro.spring.admin.entity.Branch;
import guro.spring.admin.repository.ProductOrderRepo;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ProductOrderService {
    private final ProductOrderRepo productOrderRepo;

    /**
     * 특정 지점의 특정 날짜 총 매출액을 조회합니다.
     *
     * @param branch 총 매출을 계산할 지점 엔티티
     * @param date 매출을 조회할 특정 날짜
     * @return 지정된 지점과 날짜의 총 매출액을 long 값으로 반환
     */
    public long getDayTotalSalesFromBranch(Branch branch, LocalDate date) {
        return productOrderRepo.getBranchSalesFromDate(date, branch);
    }

    /**
     * 특정 지점의 특정 기간 동안의 총 매출액을 조회합니다.
     *
     * @param branch 총 매출을 계산할 지점 엔티티
     * @param startDate 매출을 조회할 기간의 시작 날짜
     * @param endDate 매출을 조회할 기간의 종료 날짜
     * @return 지정된 지점과 기간의 총 매출액을 long 값으로 반환
     */
    public long getDateBetweenTotalSalesFromBranch(Branch branch, LocalDate startDate, LocalDate endDate) {
        return productOrderRepo.getBranchSalesBetweenDates(branch, startDate, endDate);
    }

    /**
     * 특정 날짜의 전체 매출액을 조회합니다.
     *
     * @param date 매출을 계산할 날짜
     * @return 지정된 날짜의 총 매출액을 long 값으로 반환
     */
    public long getDayTotalSales(LocalDate date) {
        return productOrderRepo.getSalesFromDate(date);
    }

    /**
     * 특정 기간 동안의 전체 매출액을 조회합니다.
     *
     * @param startDate 매출을 조회할 기간의 시작 날짜
     * @param endDate 매출을 조회할 기간의 종료 날짜
     * @return 지정된 기간의 총 매출액을 long 값으로 반환
     */
    public long getDateBetweenTotalSales(LocalDate startDate, LocalDate endDate) {
        return productOrderRepo.getSalesBetweenDates(startDate, endDate);
    }

    // 이번주 동안의 전체 매출액
    public long getWeekTotalSales(LocalDate today) {
        // 이번주의 시작 날짜 (일요일)
        LocalDate startDate = today.minusDays(today.getDayOfWeek().getValue());
        // 이번주의 끝 날짜 (토요일)
        LocalDate endDate = startDate.plusDays(6);
        return productOrderRepo.getSalesBetweenDates(startDate, endDate);
    }

    // 이번달 동안의 전체 매출액
    public long getMonthTotalSales(LocalDate today) {
        // 이번달의 시작 날짜
        LocalDate startDate = today.withDayOfMonth(1);
        // 이번달의 마지막 날짜
        LocalDate endDate = today.withDayOfMonth(today.lengthOfMonth());
        return productOrderRepo.getSalesBetweenDates(startDate, endDate);
    }
}
