package guro.spring.admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import guro.spring.admin.dto.req.BranchIdReq;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.service.BranchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/inventories")
@RequiredArgsConstructor
public class InventoryController {
    private final BranchService branchService;

    /**
     * 32번
     * 특정 지점의 분기별 재료 소진량을 조회합니다.
     *
     * @param req 지점 ID를 담은 요청 객체
     * @return 각 분기별 재료 사용량 통계를 포함하는 ResponseEntity (HTTP 상태 코드 200 OK).
     *         응답 데이터는 다음과 같은 형식을 가집니다:
     *         {
     *         ingredient_name: "재료명",
     *         quarter: "분기(Q1~Q4)",
     *         total_usage: 총사용량
     *         }
     * @throws CustomException 유효하지 않은 지점 ID인 경우 ErrorEnum.BRANCH_NOT_FOUND와 함께 발생
     */
    @GetMapping("/quarterly-depletion-rate")
    public ResponseEntity<?> getQuarterlyDepletionFromBranch(@ModelAttribute @Valid BranchIdReq req) {
        return ResponseEntity.ok(branchService.getQuarterlyIngredientUsageStats(req.branchId()));
    }
}
