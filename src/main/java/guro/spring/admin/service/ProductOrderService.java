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
    public long getTodaysTotalSalesFromBranch(Branch branch, LocalDate date) {
        return productOrderRepo.getSalesFromDate(date, branch);
    }
}
