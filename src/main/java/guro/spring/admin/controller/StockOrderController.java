package guro.spring.admin.controller;

import guro.spring.admin.entity.Branch;
import guro.spring.admin.service.BranchService;
import guro.spring.admin.service.StockOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/stock-orders")
@RequiredArgsConstructor
@RestController
public class StockOrderController {
    private final StockOrderService stockOrderService;
    private final BranchService branchService;

    /**
     * 14. 발주 요청 내역
     * GET /api/stock-orders?{param}
     * @param branchId 지점 ID
     * @return stock_orders 발주 요청 내역
     * {
     *     stock_orders: [
     *          {
     *              id: 발주 ID,
     *              date: 발주 날짜,
     *              ingredient_name: 재료 이름,
     *              quantity: 신청 수량,
     *              price: 가격,
     *              status: 발주 상태
     *              branch_name : 지점명(본사 요청 시)
     *           }, ...
     *      ],
     *      total_page: 총 페이지 수
     * }
     */
     @GetMapping
        public ResponseEntity<?> getStockOrders(
                @RequestParam(value = "branchId", required = false) long branchId,
                @PageableDefault(size = 10, page = 0, sort = "date", direction = Sort.Direction.DESC) Pageable pageable
        ) {
            Branch branch = branchService.findBranchIdOrException(branchId);
            return ResponseEntity.ok(stockOrderService.getStockOrders(branch, pageable));
        }

    /**
     * 15. 발주 승인
     * POST/api/stock-orders/{stockOrderId}/accept
     * @param stockOrderId 발주 ID
     */
     @PostMapping("/{stockOrderId}/accept")
        public ResponseEntity<?> acceptStockOrder(@PathVariable long stockOrderId) {
            stockOrderService.approveStockOrder(stockOrderId);
            return ResponseEntity.ok().build();
        }

    /**
     * 16. 발주 반려
     * POST/api/stock-orders/{stockOrderId}/deny
     * @param stockOrderId 발주 ID
     */
    @PostMapping("/{stockOrderId}/deny")
        public ResponseEntity<?> denyStockOrder(@PathVariable long stockOrderId) {
            stockOrderService.rejectStockOrder(stockOrderId);
            return ResponseEntity.ok().build();
        }
}
