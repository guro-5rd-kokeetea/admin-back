package guro.spring.admin.service;

import guro.spring.admin.dto.repo.AttendanceRepoDTO;
import guro.spring.admin.entity.Attendance;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.Employee;
import guro.spring.admin.enums.AttendanceStatus;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.exception.ErrorEnum;
import guro.spring.admin.repository.AttendanceRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AttendanceService {
    private final AttendanceRepo attendanceRepo;

    /**
     * 25번
     * 특정 직원의 전체 근태 내역 조회 (페이지네이션 적용, 지점만 가능)
     */
    @Transactional(readOnly = true)
    public Page<Attendance> getEmployeeAttendance(Branch branch, Employee employee, Pageable pageable) {
        // 직원이 속한 지점이 맞는지 확인
        if (!employee.getBranch().equals(branch)) {
            throw new CustomException(ErrorEnum.EMPLOYEE_NOT_IN_BRANCH);
        }

        return attendanceRepo.findByEmployee(employee, pageable);
         // 날짜, 출근/퇴근 시간, 상태를 저장할 수 있는 DTO 필요
    }
   
    /**
     * 26번 - 이번 달 급여 업데이트를 위해 특정 직원의 이번 달 근태 내역 조회
     * 특정 직원의 이번 달 근태 내역 조회
     */
    @Transactional(readOnly = true)
    public List<Attendance> getEmployeeAttendanceForCurrentMonth(Branch branch, Employee employee) {
        // 직원이 속한 지점이 맞는지 확인
        if (!employee.getBranch().equals(branch)) {
            throw new CustomException(ErrorEnum.EMPLOYEE_NOT_IN_BRANCH);
        }

        YearMonth currentMonth = YearMonth.now();
        return attendanceRepo.findByEmployeeAndCheckInTimeBetween(
                employee,
                currentMonth.atDay(1).atStartOfDay(),
                currentMonth.atEndOfMonth().atTime(23, 59, 59)
        );
    }

    /**
     * 34번
     * 요일별 근태 통계 조회 (오늘 제외), 본사만 가능
     */
    @Transactional(readOnly = true)
    public Map<DayOfWeek, Map<AttendanceStatus, Double>> getWeeklyAttendanceStatistics() {
        LocalDate today = LocalDate.now();
        // 오늘 전까지의 전체 근태 개수 조회
        long totalAttendanceCount = attendanceRepo.countByCheckInTimeBefore(today);

        // 요일별 근태 통계 조회
        List<AttendanceRepoDTO.WeeklyAttendanceStats> weeklyStatistics = attendanceRepo.findWeeklyAttendanceStatistics(today);

        // 요일별 근태 통계를 Map으로 변환
        Map<DayOfWeek, Map<AttendanceStatus, Double>> percentageMap = new EnumMap<>(DayOfWeek.class);

        // 초기화 (각 요일별 모든 근태 상태 비율 0%로 세팅)
        for (DayOfWeek day : DayOfWeek.values()) {
            Map<AttendanceStatus, Double> statusPercentage = new EnumMap<>(AttendanceStatus.class);
            for (AttendanceStatus status : AttendanceStatus.values()) {
                statusPercentage.put(status, 0.0);
            }
            percentageMap.put(day, statusPercentage);
        }

        // 통계 데이터 처리
        for (AttendanceRepoDTO.WeeklyAttendanceStats row : weeklyStatistics) {
            Integer dayOfWeekValue = row.day(); // 요일 (MySQL/MariaDB 기준 1=일요일, 2=월요일, ..., 7=토요일)
            AttendanceStatus status = row.status(); // 근태 상태
            long count = row.count(); // 해당 상태를 가진 근태 데이터 개수

            // 요일 변환 (MySQL/MariaDB 기준 1=일요일, 2=월요일, ..., 7=토요일)
            // Java DayOfWeek 기준 1=월요일, 2=화요일, ..., 7=일요일
            DayOfWeek dayOfWeek = DayOfWeek.of(dayOfWeekValue == 1 ? 7 : dayOfWeekValue - 1);

            // 비율 계산 : (count / 전체 근태 개수) * 100
            double percentage = (totalAttendanceCount == 0) ? 0.0 : (count * 100.0 / totalAttendanceCount);
            percentageMap.get(dayOfWeek).put(status, percentage);
        }
        return percentageMap;
        /*
          리턴 값 예시
          {
              MONDAY: {
                  정상: 85.0,
                  지각: 5.0,
                  조퇴: 7.0,
                  결근: 3.0
              },
              TUESDAY: {
                  정상: 80.0,
                  지각: 10.0,
                  조퇴: 5.0,
                  결근: 5.0
              },
              WEDNESDAY: {
                  정상: 90.0,
                  지각: 3.0,
                  조퇴: 5.0,
                  결근: 2.0
              }
          }
         */
    }
}
