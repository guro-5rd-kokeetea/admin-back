package guro.spring.admin.service;

import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.Employee;
import guro.spring.admin.entity.Position;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.exception.ErrorEnum;
import guro.spring.admin.repository.EmployeeRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepo employeeRepo;
    private final PositionService positionService;

    /**
     * 21번
     * 특정 지점의 모든 직원 목록 조회 (이름, 연락처, 직책)
     */
    @Transactional(readOnly = true)
    public List<Employee> getEmployeesByBranch(Branch branch) {
        return employeeRepo.findByBranch(branch);
        // 이름, 연락처, 직책만 조회하는 응답 DTO 필요
    }

    /**
     * 22번
     * 직원 정보 수정 (이름, 연락처, 직책) 본사만 가능
     */
    @Transactional
    public void updateEmployee(long id, String name, String phone, String positionName) {
        // 정보를 수정할 직원 조회(없으면 예외 발생)
        Employee employee = employeeRepo.findById(id)
                .orElseThrow(() -> new CustomException(ErrorEnum.EMPLOYEE_NOT_FOUND));

        // 유효한 직급인지 확인하고 수정할 직책명 저장
        Position position = positionService.getPositionByName(positionName);

        // 직원 정보 수정
        employee.updateEmployee(name, phone, position);
    }

    /**
     * 23번
     * 직원 삭제 지점만 가능
     */
    @Transactional
    public void deleteEmployee(Branch branch, long id) {
        // 삭제할 직원 조회(없으면 예외 발생)
        Employee employee = employeeRepo.findById(id)
                .orElseThrow(() -> new CustomException(ErrorEnum.EMPLOYEE_NOT_FOUND));

        // 직원이 속한 지점이 맞는지 확인
        if (!employee.getBranch().equals(branch)) {
            throw new CustomException(ErrorEnum.EMPLOYEE_NOT_IN_BRANCH);
        }

        // 직원 삭제
        employeeRepo.delete(employee);
    }

    /**
     * 24번
     * 직원 등록(이름, 연락처, 직책, 지점명) 지점만 가능
     */
    @Transactional
    public void registerEmployee(Branch branch, String name, String phone, String positionName) {
        // 유효한 직급인지 확인하고 등록할 직책명 저장
        Position position = positionService.getPositionByName(positionName);

        // 새 직원 등록
        Employee newEmployee = Employee.builder()
                .name(name)
                .phone(phone)
                .branch(branch)
                .position(position)
                .build();

        // 새 직원 저장
        employeeRepo.save(newEmployee);
    }

    /**
     * 38번
     * 특정 직원 상세 조회 (지점만 가능)
     */
    @Transactional(readOnly = true)
    public Employee getEmployeeDetail(Branch branch, long id) {
        // 직원 조회(없으면 예외 발생)
        Employee employee = employeeRepo.findById(id)
                .orElseThrow(() -> new CustomException(ErrorEnum.EMPLOYEE_NOT_FOUND));

        // 직원이 속한 지점이 맞는지 확인
        if (!employee.getBranch().equals(branch)) {
            throw new CustomException(ErrorEnum.EMPLOYEE_NOT_IN_BRANCH);
        }

        return employee;
        // 이름, 연락처, 직책, 이번 달 급여만 받는 DTO 필요
    }

    /**
     * 직원 id로 직원 조회
     */
    @Transactional(readOnly = true)
    public Employee getEmployeeById(long id) {
        return employeeRepo.findById(id)
                .orElseThrow(() -> new CustomException(ErrorEnum.EMPLOYEE_NOT_FOUND));
    }
}
