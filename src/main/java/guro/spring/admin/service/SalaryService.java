package guro.spring.admin.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import guro.spring.admin.entity.Attendance;
import guro.spring.admin.entity.Employee;
import guro.spring.admin.enums.AttendanceStatus;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.exception.ErrorEnum;
import guro.spring.admin.repository.AttendanceRepo;
import guro.spring.admin.repository.EmployeeRepo;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class SalaryService {
    private final AttendanceRepo attendanceRepo;
    private final EmployeeRepo employeeRepo;
    /**
     * 직원이 결근한 경우 급여를 차감합니다.
     * 
     * 이 메서드는 주어진 직원의 가장 최근 근태 기록을 조회합니다.
     * 근태 상태가 "결근"인 경우, 원래 월급을 30으로 나누어 일급을 계산합니다.
     * 그런 다음, 일급을 직원의 현재 급여에서 차감하여 결근에 대한 급여 차감을 반영합니다.
     *
     * @param employee 급여를 차감할 직원
     */
    /*
     * 원래는 EmployeeService를 주입받아서 Service단의 메서드를 재사용했었는데
     * 순환 참조를 방지하기 위해 EmployeeService를 주입받지 않고 EmployeeRepo를 주입받아 직접 사용하도록 변경했습니다.
     */
    @Transactional
    public void deductSalaryForAbsence(Employee employee) {
        Attendance attendance = attendanceRepo.findTopByEmployeeOrderById(employee)
                .orElseThrow(() -> new CustomException(ErrorEnum.ATTENDANCE_NOT_FOUND));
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
