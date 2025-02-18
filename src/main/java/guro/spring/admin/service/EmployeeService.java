package guro.spring.admin.service;

import guro.spring.admin.dto.resp.EmployeeResp;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.Employee;
import guro.spring.admin.entity.Position;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.exception.ErrorEnum;
import guro.spring.admin.repository.EmployeeRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepo employeeRepo;

    public Employee findEmployeeById(Long id) {
        return employeeRepo.findById(id)
                .orElseThrow(() -> new CustomException(ErrorEnum.EMPLOYEE_NOT_FOUND));
    }

    /**
     * 21번
     * 특정 지점의 모든 직원 목록 조회 (기본키, 이름, 연락처, 직책)
     */
    @Transactional(readOnly = true)
    public List<EmployeeResp> getEmployeesByBranch(Branch branch) {
        List<Employee> employeeList = employeeRepo.findByBranch(branch);
        List<EmployeeResp> employees = new ArrayList<>();
        employeeList.forEach(employee -> employees.add(
                new EmployeeResp(
                        employee.getId(),
                        employee.getName(),
                        employee.getPhone(),
                        employee.getPosition().getName()
                )));
        return employees;
    }

    

    /**
     * 23번
     * 직원 삭제 지점만 가능
     */
    @Transactional
    public void deleteEmployee(long id) {
        // 삭제할 직원 조회(없으면 예외 발생)
        Employee employee = employeeRepo.findById(id)
                .orElseThrow(() -> new CustomException(ErrorEnum.EMPLOYEE_NOT_FOUND));

        // 직원 삭제
        employeeRepo.delete(employee);
    }

    @Transactional
    public void saveEntity(Employee employee) {
        employeeRepo.save(employee);
    }

    /**
     * 38번
     * 특정 직원 상세 조회 (지점만 가능)
     */
    @Transactional(readOnly = true)
    public EmployeeResp.EmployeeDetailDTO getEmployeeDetail(long id) {
        // 직원 조회(없으면 예외 발생)
        Employee employee = employeeRepo.findById(id)
                .orElseThrow(() -> new CustomException(ErrorEnum.EMPLOYEE_NOT_FOUND));

        return new EmployeeResp.EmployeeDetailDTO(
                employee.getName(),
                employee.getPhone(),
                employee.getPosition().getName(),
                employee.getSalary()
        );
    }

    /**
     * 직원 id로 직원 조회
     */
    @Transactional(readOnly = true)
    public Employee getById(long id) {
        return employeeRepo.findById(id)
                .orElseThrow(() -> new CustomException(ErrorEnum.EMPLOYEE_NOT_FOUND));
    }

    public Employee getByCardUuid(String cardUuid) {
        return employeeRepo.findByCardUuid(cardUuid)
                .orElseThrow(() -> new CustomException(ErrorEnum.EMPLOYEE_NOT_FOUND));
    }

    public List<Employee> getAll() {
        return employeeRepo.findAll();
    }

    @Transactional
    public void deductDailySalary(Employee employee) {
        int originalSalary = employee.getPosition().getSalary();

        // 일급 구하기
        int dailySalary = originalSalary / 30;

        // 급여 차감
        employee.updateSalary(employee.getSalary() - dailySalary);

        employeeRepo.save(employee);
    }

    public void updateName(Employee employee, String name) {
        employee.updateName(name);
    }

    public void updatePhone(Employee employee, String phone) {
        employee.updatePhone(phone);
    }

    public void updatePosition(Employee employee, Position position) {
        employee.updatePosition(position);
    }

    public void updateCardUuid(Employee employee, String cardUuid) {
        employee.updateCardUuid(cardUuid);
    }
}
