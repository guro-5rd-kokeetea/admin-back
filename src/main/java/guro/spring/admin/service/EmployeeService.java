package guro.spring.admin.service;

import guro.spring.admin.dto.req.EmployeeRegisterReq;
import guro.spring.admin.dto.req.EmployeeUpdateReq;
import guro.spring.admin.dto.resp.EmployeeResp;
import guro.spring.admin.entity.Attendance;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.Employee;
import guro.spring.admin.enums.AttendanceStatus;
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
    private final PositionService positionService;
    private final AttendanceService attendanceService;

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
                        employee.getPosition()
                )));
        return employees;
    }

    /**
     * 22번
     * 직원 정보 수정 (이름, 연락처, 직책) 본사만 가능
     */
    @Transactional
    public void updateEmployee(long id, EmployeeUpdateReq req) {
        // 정보를 수정할 직원 조회(없으면 예외 발생)
        Employee employee = employeeRepo.findById(id)
                .orElseThrow(() -> new CustomException(ErrorEnum.EMPLOYEE_NOT_FOUND));

        // 유효한 직급인지 확인
        positionService.getPositionByName(req.position().getName());

        // 직원 정보 수정
        employee.updateEmployee(req.position(), req.name(), req.phone(), req.cardUuid());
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

    /**
     * 24번
     * 직원 등록(이름, 연락처, 직책, 지점명) 지점만 가능
     */
    @Transactional
    public void registerEmployee(Branch branch, EmployeeRegisterReq req) {
        // 유효한 직급인지 확인하고 등록할 직책명 저장
        positionService.getPositionByName(req.position().getName());

        // 새 직원 등록
        Employee newEmployee = Employee.builder()
                .name(req.name())
                .phone(req.phone())
                .branch(branch)
                .position(req.position())
                .cardUuid(req.cardUuid())
                .build();

        // 새 직원 저장
        employeeRepo.save(newEmployee);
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
                employee.getPosition(),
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

    /**
     * 직원이 결근한 경우 급여를 차감합니다.
     * 
     * 이 메서드는 주어진 직원의 가장 최근 근태 기록을 조회합니다.
     * 근태 상태가 "결근"인 경우, 원래 월급을 30으로 나누어 일급을 계산합니다.
     * 그런 다음, 일급을 직원의 현재 급여에서 차감하여 결근에 대한 급여 차감을 반영합니다.
     *
     * @param employee 급여를 차감할 직원
     */
    @Transactional
    public void deductSalaryForAbsence(Employee employee) {
        Attendance attendance = attendanceService.getRecentAttendance(employee);
        if(attendance.getStatus().equals(AttendanceStatus.결근)) {
            int originalSalary = employee.getPosition().getSalary();

            // 일급 구하기
            int dailySalary = originalSalary / 30;

            // 급여 차감
            employee.updateSalary(employee.getSalary() - dailySalary);
        }
        employeeRepo.save(employee);
    }
}
