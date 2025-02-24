package guro.spring.admin.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import guro.spring.admin.dto.repo.AttendanceRepoDTO.AttendanceResp;
import guro.spring.admin.dto.req.AttendanceUpdateReq;
import guro.spring.admin.dto.resp.AttendanceSummaryDto;
import guro.spring.admin.entity.Attendance;
import guro.spring.admin.entity.Employee;
import guro.spring.admin.enums.AttendanceStatus;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AttendanceManagementService {
    private final AttendanceService attendanceService;
    private final EmployeeService employeeService;

    /**
     * 모든 직원의 근태 기록을 초기화하고, 주어진 출근 및 퇴근 시간 업데이트 요청을 처리합니다.
     * 
     * @param attendanceUpdateReq 출근 및 퇴근 시간 업데이트 요청 객체
     */
    @Transactional
    public void processAttendanceUpdates(AttendanceUpdateReq attendanceUpdateReq) {
        attendanceService.initAttendanceForAllEmployees();
        // 출근/퇴근 업데이트
        updateAttendanceRecords(attendanceUpdateReq);
    }

    /**
     * 주어진 출근 및 퇴근 시간 업데이트 요청을 처리합니다.
     * 각 직원의 출근 및 퇴근 시간을 기록하고, 결근 시 급여를 차감합니다.
     *
     * @param attendanceUpdateReq 출근 및 퇴근 시간 업데이트 요청 객체
     */
    private void updateAttendanceRecords(AttendanceUpdateReq attendanceUpdateReq) {
        for (AttendanceUpdateReq.AttendanceRecord item : attendanceUpdateReq.attendances()) {
            Employee employee = employeeService.getByCardUuid(item.cardUuid());
            attendanceService.recordEmployeeCheckInOut(employee, item.checkInTime(), item.checkOutTime());
            deductSalaryForAbsence(employee);
        }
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
    private void deductSalaryForAbsence(Employee employee) {
        Attendance attendance = attendanceService.findLatestAttendanceByEmployee(employee);
        if (attendance.getStatus().equals(AttendanceStatus.결근)) {
            employeeService.reduceDailySalary(employee);
        }
    }

    /**
     * 주어진 직원의 근태 요약 정보를 반환합니다.
     *
     * @param employeeId 근태 요약 정보를 조회할 직원의 ID
     * @param pageable   페이지 정보 (페이지 번호, 페이지 크기 등)
     * @return 직원의 근태 요약 정보를 담은 AttendanceSummaryDto 객체
     */
    public AttendanceSummaryDto getAttendanceSummaryByEmployee(long employeeId, Pageable pageable) {
        Employee employee = employeeService.getById(employeeId);
        Page<AttendanceResp> attendances = attendanceService.getEmployeeAttendance(employee, pageable);
        return new AttendanceSummaryDto(attendances.getContent(), attendances.getTotalPages());
    }
}
