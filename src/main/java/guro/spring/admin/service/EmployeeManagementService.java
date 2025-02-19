package guro.spring.admin.service;

import guro.spring.admin.entity.Position;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import guro.spring.admin.dto.req.EmployeeRegisterReq;
import guro.spring.admin.dto.req.EmployeeUpdateReq;
import guro.spring.admin.dto.resp.EmployeeResp;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.Employee;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeManagementService {
    private final EmployeeService employeeService;
    private final PositionService positionService;
    private final BranchService branchService;
    
    /**
     * 22번
     * 직원 정보 수정 (이름, 연락처, 직책) 본사만 가능
     */
    @Transactional
    public void updateEmployee(long id, EmployeeUpdateReq req) {
        // 정보를 수정할 직원 조회(없으면 예외 발생)
        Employee employee = employeeService.findEmployeeById(id);

        if(req.name() != null) {
            employeeService.updateName(employee, req.name());
        }
        if (req.phone() != null) {
            employeeService.updatePhone(employee, req.phone());
        }
        if (req.position() != null) {
            Position position = positionService.getPositionByName(req.position());
            employeeService.updatePosition(employee, position);
        }
        if (req.cardUuid() != null) {
            employeeService.updateCardUuid(employee, req.cardUuid());
        }

        employeeService.saveEntity(employee);
    }

    /**
     * 24번
     * 직원 등록(이름, 연락처, 직책, 지점명) 지점만 가능
     */
    @Transactional
    public void registerEmployee(Long branchId, EmployeeRegisterReq req) {
        Branch branch = branchService.findBranchIdOrException(branchId);
        // 유효한 직급인지 확인하고 등록할 직책명 저장
        Position position = positionService.getPositionByName(req.position());

        // 새 직원 등록
        Employee newEmployee = Employee.builder()
                .name(req.name())
                .phone(req.phone())
                .branch(branch)
                .position(position)
                .cardUuid(req.cardUuid())
                .build();

        // 새 직원 저장
        employeeService.saveEntity(newEmployee);
    }

    public List<EmployeeResp> getEmployeesByBranch(long branchId) {
        Branch branch = branchService.findBranchIdOrException(branchId);
        return employeeService.getEmployeesByBranch(branch);
    }
}