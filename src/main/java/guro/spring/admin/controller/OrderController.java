package guro.spring.admin.controller;


import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import guro.spring.admin.dto.req.BranchIdReq;
import guro.spring.admin.dto.resp.OrderDetailResp;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.service.BranchBestsellerService;
import guro.spring.admin.service.BranchOrderService;
import guro.spring.admin.service.BranchSalesService;
import guro.spring.admin.service.ProductOrderService;
import guro.spring.admin.service.SalesReportingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;


@RequestMapping("/api/orders")
@RequiredArgsConstructor
@RestController
@PreAuthorize("isAuthenticated()")
public class OrderController {
    private final ProductOrderService productOrderService;
    private final BranchSalesService bsService;
    private final BranchOrderService boService;
    private final BranchBestsellerService bbsService;
    private final SalesReportingService salesReportingService;

    /**
     * 33번
     * 주문량이 가장 많은 시간대를 조회합니다.
     * 
     * @return 주문이 가장 많이 발생하는 시간대(0-23)를 포함하는 ResponseEntity를 
     *         HTTP 상태 코드 200(OK)과 함께 반환합니다.
     */
    @GetMapping("/peak-time")
    public ResponseEntity<Integer> getPeakTime() {
        return ResponseEntity.ok(productOrderService.getPeakTime());
    }

    /**
     * 12번
     * 주문 ID를 기반으로 특정 주문의 상세 정보를 조회합니다.
     *
     * @param orderId 상세 정보를 조회할 주문의 고유 식별자
     * @return OrderDetailResp에 담긴 주문 상세 정보를 포함하는 ResponseEntity
     * @throws CustomException 주문을 찾을 수 없거나 기타 비즈니스 로직 오류 발생 시
     */
    @GetMapping("/detail/{orderId}")
    public ResponseEntity<OrderDetailResp> getOrderDetail(@PathVariable("orderId") long orderId) {
        return ResponseEntity.ok(salesReportingService.getDetail(orderId));
    }

    /**
     * 29번(지점)
     * 쿠폰 사용 유무에 따른 매출 비율을 조회합니다.
     *
     * @param req 지점 ID를 포함하는 요청 객체
     * @return 쿠폰 사용/미사용 매출 비율을 담은 ResponseEntity (HTTP 상태 코드 200 OK)
     */
    @GetMapping("/coupon/uses-ratio")
    public ResponseEntity<?> getSalesRatioWithAndWithoutCoupon(@ModelAttribute @Valid BranchIdReq req) {
        return ResponseEntity.ok(bsService.getSalesRatioWithAndWithoutCouponThisMonth(req.branchId()));
    }

    /**
     * 29번(본사)
     * 전체 주문 데이터의 쿠폰 사용 유무에 따른 매출 비율을 조회합니다.
     *
     * @return 쿠폰 사용/미사용 매출 비율을 담은 ResponseEntity (HTTP 상태 코드 200 OK)
     */
    @GetMapping("/coupon/uses-ratio/all")
    public ResponseEntity<?> getSalesRatioWithAndWithoutCoupon() {
        return ResponseEntity.ok(bsService.getSalesRatioWithAndWithoutCouponThisMonthAll());
    }

    /**
     * 특정 지점의 이번 달 최고 판매 상품 Top 5를 조회합니다.
     *
     * @param req 지점 ID를 담은 요청 객체
     * @return Top 5 최고 판매 상품 목록을 담은 ResponseEntity (HTTP 상태 코드 200 OK)
     */
    @GetMapping("/bestseller/top5")
    public ResponseEntity<?> getTop5BestsellersThisMonth(@ModelAttribute @Valid BranchIdReq req) {
        return ResponseEntity.ok(bbsService.getTop5BestsellersThisMonth(req.branchId()));
    }

    /**
     * 본사의 이번 달 최고 판매 상품 Top 5를 조회합니다.
     *
     * @return 이번 달 전체 지점의 베스트셀러 상품 5개 (판매량 내림차순)
     */
    @GetMapping("/bestseller/top5/all")
    public ResponseEntity<?> getTop5BestsellersThisMonth() {
        return ResponseEntity.ok(productOrderService.getTop5BestsellersThisMonth());
    }

    /**
     * 11. 주문 내역(지점)
     * GET/api/orders?{param}
     * @param req 지점 ID를 포함하는 요청 객체
     * @param startDate 시작 날짜
     * @param endDate 끝 날짜
     * @return orders 헤딩 지점의 주문 내역
     * {
     *     orders: [
     * 		        {
     * 			    id: 주문 기본키
     * 			    date: 주문 날짜
     * 			    price: 주문 금액
     *          }
     * 		    …
     *      ],
     *  total_page: 총 페이지 수
     * }
     */
    @GetMapping
    public ResponseEntity<?> getOrdersByBranchId(
            @PageableDefault(size = 10, page = 0, sort = "date", direction = Sort.Direction.DESC) Pageable pageable,
            @ModelAttribute @Valid BranchIdReq req,
            @RequestParam(name = "startDate", required = false) LocalDate startDate,
            @RequestParam(name = "endDate", required = false) LocalDate endDate) {
        return ResponseEntity.ok(boService.getOrdersFromConditions(pageable, req.branchId(), startDate, endDate));
    }

    /**
     * 11. 주문 내역(본사)
     * GET/api/orders/all?{param}
     * @param startDate 시작 날짜
     * @param endDate 끝 날짜
     * @param branchName 검색할 지점 이름
     * @return orders 전체 지점 주문 내역
     * {
     *      orders: [
     *          {
     *              id: 주문 기본키
     *              date: 주문 날짜
     *              price: 주문 금액
     *          }
     *          …
     *      ],
     *      total_page: 총 페이지 수
     * }
     */
    @GetMapping("/all")
    public ResponseEntity<?> getOrdersByBranchName(
            @PageableDefault(size = 10, page = 0, sort = "date", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(name = "startDate", required = false) LocalDate startDate,
            @RequestParam(name = "endDate", required = false) LocalDate endDate,
            @RequestParam(name = "branchName", required = false) String branchName) {
        return ResponseEntity.ok(boService.getOrdersFromConditionsForAdmin(pageable, startDate, endDate, branchName));
    }
}
