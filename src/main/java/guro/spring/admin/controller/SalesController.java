package guro.spring.admin.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import guro.spring.admin.service.BranchService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;


@RequestMapping("/api/sales")
@RequiredArgsConstructor
@RestController
public class SalesController {
    private final BranchService branchService;

    private record BranchReq(@NotNull Long branchId) {}

    /**
     * 37번
     * 특정 지점의 최근 7일간의 매출 추이를 조회합니다.
     *
     * @param request 지점 ID를 포함한 요청 객체 (BranchReq)
     * @return ResponseEntity<List<Long>> 최근 7일간의 일별 매출액 리스트를 포함한 ResponseEntity
     * @throws CustomException 지점 ID가 유효하지 않거나 데이터 조회 중 오류가 발생한 경우
     */
    @GetMapping("/trend/7-day")
    public ResponseEntity<List<Long>> getSalesTrend7Days(@ModelAttribute @Valid BranchReq request) {
        List<Long> salesTrend = branchService.getSalesTrend7Days(request.branchId);
        return ResponseEntity.ok(salesTrend);
    }

    @GetMapping("/growth/trend/7-day")
    public ResponseEntity<List<Double>> getSalesGrowthTrend7Days(@ModelAttribute @Valid BranchReq request) {
        List<Double> growthTrend = branchService.getSalesGrowthTrend7Days(request.branchId, LocalDate.now());
        return ResponseEntity.ok(growthTrend);
    }
}
