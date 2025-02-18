package guro.spring.admin.controller;

import guro.spring.admin.dto.req.EmployeeRegisterReq;
import guro.spring.admin.dto.req.EmployeeUpdateReq;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.service.BranchService;
import guro.spring.admin.service.EmployeeService;
import guro.spring.admin.service.EmployeeManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeService employeeService;
    private final BranchService branchService;
    private final EmployeeManagementService emService;

    /**
     * 21. 간단한 직원 리스트
     * GET/api/employees?{param}
     * @param branchId 지점 ID
     * @return 간단한 직원 리스트
     * {
     *     employees: [
     *      {
     *          id: 직원 ID,
     *          name: 직원 이름,
     *          phone: 직원 전화번호,
     *          position: 직원 직책
     *      },
     *      ...
     *     ]
     * }
     */
    @GetMapping
    public ResponseEntity<?> getEmployeesByBranchId(@RequestParam(name = "branchId") long branchId) {
        Branch branch = branchService.findBranchIdOrException(branchId);
        return ResponseEntity.ok(employeeService.getEmployeesByBranch(branch));
    }

    /**
     * 22. 직원 수정
     * PATCH/api/employees/{employeeId}
     * @param employeeId 직원 ID
     * @param req 직원 수정 요청 객체
     * {
     *     position: 직원 직책
     *     name: 직원 이름
     *     phone: 직원 전화번호
     *     card_uuid: 직원 카드 UUID
     * }
     */
    @PatchMapping("/{employeeId}")
    public ResponseEntity<?> updateEmployee(@PathVariable("employeeId") long employeeId, @RequestBody EmployeeUpdateReq req) {
        emService.updateEmployee(employeeId, req);
        return ResponseEntity.ok().build();
    }

    /**
     * 23. 직원 삭제
     * DELETE/api/employees/{employeeId}
     * @param employeeId 직원 ID
     */
    @DeleteMapping("/{employeeId}")
    public ResponseEntity<?> deleteEmployee(@PathVariable("employeeId") long employeeId) {
        employeeService.deleteEmployee(employeeId);
        return ResponseEntity.ok().build();
    }

    /**
     * 24. 직원 등록
     * POST/api/employees?{param}
     * @param branchId 지점 ID
     * @param req 직원 등록 요청 객체
     * {
     *     position: 직원 직책
     *     name: 직원 이름
     *     phone: 직원 전화번호
     *     card_uuid: 직원 카드 UUID
     * }
     */
    @PostMapping
    public ResponseEntity<?> registerEmployee(@RequestParam("branchId") long branchId, @Valid @RequestBody EmployeeRegisterReq req) {
        emService.registerEmployee(branchId, req);
        return ResponseEntity.ok().build();
    }

    /**
     * 38. 직원 상세보기
     * GET/api/employees/{employeeId}
     * @param employeeId 직원 ID
     * @return 직원 상세 정보
     * {
     *     name: 직원 이름,
     *     phone: 직원 전화번호,
     *     position: 직원 직책,
     *     salary: 직원 급여
     * }
     */
    @GetMapping("/{employeeId}")
    public ResponseEntity<?> getEmployeeDetail(@PathVariable("employeeId") long employeeId) {
        return ResponseEntity.ok(employeeService.getEmployeeDetail(employeeId));
    }
}
