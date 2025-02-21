package guro.spring.admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import guro.spring.admin.dto.req.BranchIdReq;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.service.BranchIngredientUsageService;
import guro.spring.admin.service.BranchInventoryService;
import guro.spring.admin.service.InventoryManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/inventories")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class InventoryController {
    private final InventoryManagementService inventoryManagementService;
    private final BranchInventoryService branchInventoryService;
    private final BranchIngredientUsageService biuService;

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
    @GetMapping("/quarterly-depletion")
    public ResponseEntity<?> getQuarterlyDepletionFromBranch(@ModelAttribute @Valid BranchIdReq req) {
        return ResponseEntity.ok(biuService.getQuarterlyIngredientUsageStats(req.branchId()));
    }

    /**
     * 13. 재고 조회(지점)
     * GET/api/inventories?{param}
     * @param req 지점 ID를 포함하는 요청 객체
     * @return req 지점이 가지고 있는 재고 목록
     * {
     *     ingredient: [
     *          {
     *              id: 재료 ID,
     *              name: 재료명,
     *              quantity: 남은 수량
     *              price: 가격
     *          },
     *          ...
     *     ]
     * }
     */
    @GetMapping
    public ResponseEntity<?> getInventories(@ModelAttribute @Valid BranchIdReq req) {
        return ResponseEntity.ok(inventoryManagementService.getBranchInventories(req.branchId()));
    }

    /**
     * 13. 재고 조회(본사)
     * GET/api/inventories/all
     * @return req 전체 재고 목록
     * {
     *     ingredient: [
     *      *          {
     *      *              id: 재료 ID,
     *      *              name: 재료명,
     *      *              quantity: 남은 수량
     *      *              price: 가격
     *      *              branch_name: 지점명
     *      *          },
     *      *          ...
     *      *     ]
     * }
     */
    @GetMapping("/all")
    public ResponseEntity<?> getAllInventories() {
        return ResponseEntity.ok(branchInventoryService.getBranchInventories(null));
    }
}
