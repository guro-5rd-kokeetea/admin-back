package guro.spring.admin.service;

import guro.spring.admin.dto.repo.AttendanceRepoDTO;
import guro.spring.admin.dto.resp.DayAttendanceStatsResp;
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
import java.util.*;

@Service
@RequiredArgsConstructor
public class AttendanceService {
    private final AttendanceRepo attendanceRepo;

    /**
     * 25번
     * 특정 직원의 전체 근태 내역 조회 (페이지네이션 적용, 지점만 가능)
     */
    @Transactional(readOnly = true)
    public Page<AttendanceRepoDTO.AttendanceResp> getEmployeeAttendance(Employee employee, Pageable pageable) {
        return attendanceRepo.findByEmployee(employee, pageable);
    }
   
    /**
     * 26번 - 이번 달 급여 업데이트를 위해 특정 직원의 이번 달 근태 내역 조회
     * 특정 직원의 이번 달 근태 내역 조회
     */
//    @Transactional(readOnly = true)
//    public List<Attendance> getEmployeeAttendanceForCurrentMonth(Branch branch, Employee employee) {
//        // 직원이 속한 지점이 맞는지 확인
//        if (!employee.getBranch().equals(branch)) {
//            throw new CustomException(ErrorEnum.EMPLOYEE_NOT_IN_BRANCH);
//        }
//
//        YearMonth currentMonth = YearMonth.now();
//        return attendanceRepo.findByEmployeeAndCheckInTimeBetween(
//                employee,
//                currentMonth.atDay(1).atStartOfDay(),
//                currentMonth.atEndOfMonth().atTime(23, 59, 59)
//        );
//    }

    /**
     * 34번
     * 요일별 근태 통계 조회 (오늘 제외), 본사만 가능
     */
    @Transactional(readOnly = true)
    public List<DayAttendanceStatsResp> getDayAttendanceStatistics() {
        LocalDate today = LocalDate.now();
        long totalAttendanceCount = attendanceRepo.countByCheckInTimeBefore(today);
        List<AttendanceRepoDTO.DayAttendanceStats> DayStatistics = attendanceRepo.findDayAttendanceStatistics(today);

        // 요일별 초기화
        List<DayAttendanceStatsResp> statisticsList = new ArrayList<>();
        Map<String, Map<String, Double>> statisticsMap = new LinkedHashMap<>();

        for (DayOfWeek day : DayOfWeek.values()) {
            statisticsMap.put(day.name().toLowerCase(), new LinkedHashMap<>(Map.of(
                    "on_time", 0.0,
                    "late", 0.0,
                    "left_early", 0.0,
                    "absent", 0.0
            )));
        }

        // 통계 데이터 변환
        for (AttendanceRepoDTO.DayAttendanceStats row : DayStatistics) {
            int dayOfWeekValue = row.day();
            AttendanceStatus status = row.status();
            long count = row.count();

            // MySQL 1=Sunday, ..., 7=Saturday → Java 1=Monday, ..., 7=Sunday
            String dayKey = DayOfWeek.of(dayOfWeekValue == 1 ? 7 : dayOfWeekValue - 1).name().toLowerCase();

            // 비율 계산
            double percentage = (totalAttendanceCount == 0) ? 0.0 : (count * 100.0 / totalAttendanceCount);

            // 상태별 필드에 매핑
            switch (status) {
                case 정상 -> statisticsMap.get(dayKey).put("on_time", percentage);
                case 지각 -> statisticsMap.get(dayKey).put("late", percentage);
                case 조퇴 -> statisticsMap.get(dayKey).put("left_early", percentage);
                case 결근 -> statisticsMap.get(dayKey).put("absent", percentage);
            }
        }

        // DTO 리스트 변환
        for (Map.Entry<String, Map<String, Double>> entry : statisticsMap.entrySet()) {
            statisticsList.add(new DayAttendanceStatsResp(entry.getKey(), entry.getValue()));
        }

        return statisticsList;
    }
    // 응답 예시
    /*{
        "sunday": {
        "on_time": 80.0,
                "late": 10.0,
                "left_early": 5.0,
                "absent": 5.0
        },
            "monday": {
            "on_time": 85.0,
                    "late": 5.0,
                    "left_early": 7.0,
                    "absent": 3.0
        },
            "tuesday": {
            "on_time": 90.0,
                    "late": 3.0,
                    "left_early": 5.0,
                    "absent": 2.0
        },
            "wednesday": {
            "on_time": 88.0,
                    "late": 4.0,
                    "left_early": 6.0,
                    "absent": 2.0
        },
            "thursday": {
            "on_time": 82.0,
                    "late": 6.0,
                    "left_early": 8.0,
                    "absent": 4.0
        },
            "friday": {
            "on_time": 78.0,
                    "late": 10.0,
                    "left_early": 7.0,
                    "absent": 5.0
        },
            "saturday": {
            "on_time": 75.0,
                    "late": 12.0,
                    "left_early": 8.0,
                    "absent": 5.0
        }
    }*/
}
