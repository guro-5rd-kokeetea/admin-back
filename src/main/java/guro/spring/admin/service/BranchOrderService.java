package guro.spring.admin.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import guro.spring.admin.dto.resp.OrderResponse;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.ProductOrder;
import guro.spring.admin.exception.CustomException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BranchOrderService {
    private final BranchService branchService;
    private final ProductOrderService productOrderService;
    private final SalesReportingService salesReportingService;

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
     * @return 필터링된 주문 내역을 담은 OrderResponse 객체
     * @throws CustomException 주어진 ID의 지점이 존재하지 않을 경우 ErrorEnum.BRANCH_NOT_FOUND와 함께
     *                         발생
     */
    public OrderResponse getOrdersFromConditions(
            Pageable pageable, long branchId, LocalDate startDate, LocalDate endDate) {
        Branch branch = branchService.findBranchIdOrException(branchId);
        boolean dateNull = startDate == null || endDate == null;
        Page<ProductOrder> productOrders;
        if(dateNull) {
            productOrders = salesReportingService.getOrders(pageable, branch);
        }
        else {
            productOrders = salesReportingService.getOrders(pageable, branch, startDate, endDate);
        }
        return convertProductOrdersToResponse(productOrders);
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
     * @return 필터링된 주문 내역을 담은 OrderResponse 객체
     */
    public OrderResponse getOrdersFromConditionsForAdmin(
            Pageable pageable, LocalDate startDate, LocalDate endDate, String branchName) {
        Branch branch = branchService.getBranchByName(branchName);
        Page<ProductOrder> orders;
        boolean branchNull = branch == null;
        boolean dateNull = startDate == null || endDate == null;

        if(branchNull && dateNull) {
            orders = productOrderService.getOrders(pageable);
        }
        else if(branchNull) {
            orders = salesReportingService.getOrders(pageable, startDate, endDate);
        }
        else if(dateNull) {
            orders = salesReportingService.getOrders(pageable, branch);
        }
        else {
            orders = salesReportingService.getOrders(pageable, branch, startDate, endDate);
        }

        return convertProductOrdersToResponse(orders);
    }

    /**
     * 주어진 페이지의 ProductOrder 객체들을 OrderResponse 객체로 변환합니다.
     *
     * @param page ProductOrder 객체들의 페이지
     * @return 변환된 OrderResponse 객체
     */
    public OrderResponse convertProductOrdersToResponse(Page<ProductOrder> page) {
        List<ProductOrder> productOrders = page.getContent();
        List<OrderResponse.Orders> orderList = new ArrayList<>();
        for(ProductOrder productOrder : productOrders) {
            OrderResponse.Orders order = OrderResponse.Orders.builder()
                .id(productOrder.getId())
                .date(productOrder.getDate())
                .price(productOrder.getBilledAmount())
                .branchName(productOrder.getBranch().getName())
                .build();
            orderList.add(order);
        }
        return OrderResponse.builder()
            .orders(orderList)
            .totalPage(page.getTotalPages())
            .build();
    }
}
