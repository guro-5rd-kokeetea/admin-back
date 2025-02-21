package guro.spring.admin.controller;

import guro.spring.admin.dto.req.StockOrderReq;
import guro.spring.admin.dto.resp.StockOrdersResponse;
import guro.spring.admin.service.OrderManagementService;
import guro.spring.admin.service.StockOrderManagementService;
import guro.spring.admin.service.StockOrderProcessingService;
import guro.spring.admin.service.StockOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import guro.spring.admin.dto.repo.StockOrderRepoDTO.StockOrders;
import guro.spring.admin.dto.req.BranchIdReq;

@RequestMapping("/api/stock-orders")
@RequiredArgsConstructor
@RestController
@PreAuthorize("isAuthenticated()")
public class StockOrderController {
    private final StockOrderService stockOrderService;
    private final OrderManagementService orderManagementService;
    private final StockOrderProcessingService sopService;
    private final StockOrderManagementService somService;

    /**
     * 14. 발주 요청 내역(지점)
     * GET /api/stock-orders?{param}
     * 
     * @param branchId 지점 ID
     * @return stock_orders 발주 요청 내역
     *         {
     *         stock_orders: [
     *         {
     *         id: 발주 ID,
     *         date: 발주 날짜,
     *         ingredient_name: 재료 이름,
     *         quantity: 신청 수량,
     *         price: 가격,
     *         status: 발주 상태
     *         branch_name : 지점명(본사 요청 시)
     *         }, ...
     *         ],
     *         total_page: 총 페이지 수
     *         }
     */
    @GetMapping
    public ResponseEntity<?> getStockOrders(
            @RequestParam(value = "branchId", required = true) long branchId,
            @PageableDefault(size = 10, page = 0, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(orderManagementService.getStockOrders(branchId, pageable));
    }

    /**
     * 14. 발주 요청 내역(본사)
     * GET /api/stock-orders/all?{param}
     * 
     * @return stock_orders 전체 발주 요청 내역
     *         {
     *         stock_orders: [
     *         {
     *         id: 발주 ID,
     *         date: 발주 날짜,
     *         ingredient_name: 재료 이름,
     *         quantity: 신청 수량,
     *         price: 가격,
     *         status: 발주 상태
     *         branch_name : 지점명(본사 요청 시)
     *         }, ...
     *         ],
     *         total_page: 총 페이지 수
     *         }
     */
    @GetMapping("/all")
    public ResponseEntity<?> getStockOrdersAll(
            @PageableDefault(size = 10, page = 0, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<StockOrders> page = stockOrderService.getStockOrders(null, pageable);
        return ResponseEntity.ok(StockOrdersResponse.builder()
                .stockOrders(page.getContent())
                .totalPage(page.getTotalPages())
                .build());
    }

    /**
     * 15. 발주 승인
     * POST/api/stock-orders/{stockOrderId}/accept
     * 
     * @param stockOrderId 발주 ID
     */
    @PostMapping("/{stockOrderId}/accept")
    public ResponseEntity<?> acceptStockOrder(@PathVariable("stockOrderId") long stockOrderId) {
        somService.approveStockOrder(stockOrderId);
        return ResponseEntity.ok().build();
    }

    /**
     * 16. 발주 반려
     * POST/api/stock-orders/{stockOrderId}/deny
     * 
     * @param stockOrderId 발주 ID
     */
    @PostMapping("/{stockOrderId}/deny")
    public ResponseEntity<?> denyStockOrder(@PathVariable("stockOrderId") long stockOrderId) {
        stockOrderService.rejectStockOrder(stockOrderId);
        return ResponseEntity.ok().build();
    }

    /**
     * 42. 특정 지점에서 발주 요청
     * POST/api/stock-orders?{param}
     * 
     * @param req 지점 ID를 포함하는 요청 객체
     * @RequestBody 발주 요청 정보
     *              {
     *              ingredientId: 재료 ID
     *              quantity: 수량
     *              }
     */
    @PostMapping
    public ResponseEntity<?> RequestStockOrder(
            @ModelAttribute @Valid BranchIdReq req,
            @RequestBody @Valid StockOrderReq stockOrderReq) {
        sopService.requestStockOrder(req.branchId(), stockOrderReq);
        return ResponseEntity.ok().build();
    }

    /**
     * 43. 발주 삭제
     * DELETE /api/stock-orders/{stockOrderId}
     * 
     * 주어진 발주 ID에 해당하는 발주를 삭제합니다.
     *
     * @param stockOrderId 삭제할 발주의 ID
     * @return ResponseEntity 객체로 삭제 성공 여부를 반환합니다.
     */
    @DeleteMapping("/{stockOrderId}")
    public ResponseEntity<?> deleteStockOrder(@PathVariable("stockOrderId") long stockOrderId) {
        stockOrderService.deleteStockOrderById(stockOrderId);
        return ResponseEntity.ok().build();
    }
}
