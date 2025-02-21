package guro.spring.admin.controller;

import guro.spring.admin.dto.req.BranchRegisterReq;
import guro.spring.admin.dto.req.BranchUpdateReq;
import guro.spring.admin.service.BranchManagementService;
import guro.spring.admin.service.BranchService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/branches")
@PreAuthorize("isAuthenticated()")
public class BranchController {
    private final BranchService branchService;
    private final BranchManagementService bmService;

    /**
     * 5. 전체 지점 수
     * GET/api/branches/count
     * @return 전체 지점 수
     */
    @GetMapping("/count")
    public ResponseEntity<?> getAllBranchCount() {
        return ResponseEntity.ok(branchService.getAllBranchCount());
    }

    /**
     * 17. 전체 지점 조회
     * GET/api/branches
     * @return 전체 지점 목록
     *      branches: [
     *          {
     *              id: 지점 ID
     *              name: 지점명
     *              address: 지점 주소
     *              phone: 지점 전화번호
     *          }
     *      ]
     */
    @GetMapping
    public ResponseEntity<?> getAllBranches() {
        return ResponseEntity.ok(branchService.getAllBranches());
    }

    /**
     * 18. 지점 상세 조회
     * GET/api/branches/{branchId}
     * @param branchId 조회할 지점 ID
     * @return 지점 상세 정보
     * {
     *     email: 지점 이메일
     *     name: 지점명
     *     address: 지점 주소
     *     phone: 지점 전화번호
     *     status: 영업 상태
     * }
     */
    @GetMapping("/{branchId}")
    public ResponseEntity<?> getBranchDetail(@PathVariable("branchId") long branchId) {
        return ResponseEntity.ok(branchService.getBranchDetail(branchId));
    }

    /**
     * 19. 지점 수정
     * PATCH/api/branches/{branchId}
     * @param branchId 수정할 지점 ID
     * @RequestBody BranchUpdateReq req 수정할 지점 정보
     * {
     *     name: 지점명 (nullable)
     *     phone: 지점 전화번호 (nullable)
     *     status: 영업 상태 (nullable)
     * }
     */
    @PatchMapping("/{branchId}")
    public ResponseEntity<?> updateBranch(@PathVariable("branchId") long branchId, @RequestBody BranchUpdateReq req) {
        branchService.updateBranch(branchId, req);
        return ResponseEntity.ok().build();
    }

    /**
     * 20. 지점 등록
     * POST/api/branches
     * @RequestBody BranchRegisterReq req 등록할 지점 정보
     * {
     *     name: 지점명
     *     phone: 지점 전화번호
     *     email: 지점 이메일
     *     address: 지점 주소
     *     password: 지점 비밀번호
     * }
     */
    @PostMapping
    public ResponseEntity<?> registerBranch(@RequestBody @Valid BranchRegisterReq req) {
        bmService.newBranch(req);
        return ResponseEntity.ok().build();
    }

    /**
     * 8. 이번달 매출 top 10 지점
     * GET/api/branches/top10
     * @return 이번달 매출 top 10 지점
     * {
     *     [
     *          {
     *             branch_name: 지점명
     *             sales: 이번 달 매출
     *          }
     *     ]
     * }
     */
    @GetMapping("/top10")
    public ResponseEntity<?> getTop10Branches() {
        return ResponseEntity.ok(branchService.getTop10ByOrderByBilledAmount());
    }

    @PostMapping("/login")
    @PreAuthorize("permitAll()")
    public ResponseEntity<?> login(@RequestBody @Valid LoginReq req) {
        return ResponseEntity.ok(branchService.login(req.email(), req.password()));
    }

    private record LoginReq(
        @NotBlank(message = "이메일을 입력해주세요.")
        String email,
        @NotBlank(message = "비밀번호를 입력해주세요.") 
        String password) {}
}
