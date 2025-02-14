package guro.spring.admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import guro.spring.admin.service.ProductOrderService;
import lombok.RequiredArgsConstructor;

@RequestMapping("/api/orders")
@RequiredArgsConstructor
@RestController
public class OrderController {
    private final ProductOrderService productOrderService;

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
}
