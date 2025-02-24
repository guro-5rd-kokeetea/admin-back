package guro.spring.admin.service;

import guro.spring.admin.dto.repo.AttendanceRepoDTO;
import guro.spring.admin.dto.resp.DayAttendanceStatsResp;
import guro.spring.admin.entity.Attendance;
import guro.spring.admin.entity.Employee;
import guro.spring.admin.enums.AttendanceStatus;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.exception.ErrorEnum;
import guro.spring.admin.repository.AttendanceRepo;
import lombok.Builder;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AttendanceService {
    private final AttendanceRepo attendanceRepo;
    private final EmployeeService employeeService;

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
    // @Transactional(readOnly = true)
    // public List<Attendance> getEmployeeAttendanceForCurrentMonth(Branch branch,
    // Employee employee) {
    // // 직원이 속한 지점이 맞는지 확인
    // if (!employee.getBranch().equals(branch)) {
    // throw new CustomException(ErrorEnum.EMPLOYEE_NOT_IN_BRANCH);
    // }
    //
    // YearMonth currentMonth = YearMonth.now();
    // return attendanceRepo.findByEmployeeAndCheckInTimeBetween(
    // employee,
    // currentMonth.atDay(1).atStartOfDay(),
    // currentMonth.atEndOfMonth().atTime(23, 59, 59)
    // );
    // }

    /**
     * 34번
     * 요일별 근태 통계 조회 (오늘 제외), 본사만 가능
     */
    @Transactional(readOnly = true)
    public List<DayAttendanceStatsResp> getDayAttendanceStatistics() {
        LocalDate today = LocalDate.now();
        long totalAttendanceCount = attendanceRepo.countByCheckInTimeBefore(today);
        List<AttendanceRepoDTO.DayAttendanceStats> dayStatistics = attendanceRepo.findDayAttendanceStatistics(today);

        Map<String, Map<String, Double>> statisticsMap = initializeStatisticsMap();

        populateStatisticsMap(dayStatistics, totalAttendanceCount, statisticsMap);

        return convertToDtoList(statisticsMap);
    }

    /**
     * 요일별 초기 근태 통계 맵을 생성합니다.
     * 각 요일에 대해 "on_time", "late", "left_early", "absent" 키를 가지는 맵을 초기화합니다.
     *
     * @return 요일별 초기 근태 통계 맵
     */
    private Map<String, Map<String, Double>> initializeStatisticsMap() {
        Map<String, Map<String, Double>> statisticsMap = new LinkedHashMap<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            statisticsMap.put(day.name().toLowerCase(), new LinkedHashMap<>(Map.of(
                    "on_time", 0.0,
                    "late", 0.0,
                    "left_early", 0.0,
                    "absent", 0.0)));
        }
        return statisticsMap;
    }

    /**
     * 주어진 요일별 근태 통계 데이터를 사용하여 통계 맵을 채웁니다.
     *
     * @param dayStatistics        요일별 근태 통계 데이터 리스트
     * @param totalAttendanceCount 전체 근태 기록 수
     * @param statisticsMap        요일별 근태 통계를 저장할 맵
     */
    private void populateStatisticsMap(List<AttendanceRepoDTO.DayAttendanceStats> dayStatistics,
            long totalAttendanceCount, Map<String, Map<String, Double>> statisticsMap) {
        for (AttendanceRepoDTO.DayAttendanceStats row : dayStatistics) {
            String dayKey = convertDayOfWeek(row.day());
            double percentage = calculatePercentage(row.count(), totalAttendanceCount);
            updateStatisticsMap(statisticsMap, dayKey, row.status(), percentage);
        }
    }

    private String convertDayOfWeek(int dayOfWeekValue) {
        return DayOfWeek.of(dayOfWeekValue == 1 ? 7 : dayOfWeekValue - 1).name().toLowerCase();
    }

    private double calculatePercentage(long count, long totalAttendanceCount) {
        return (totalAttendanceCount == 0) ? 0.0 : (count * 100.0 / totalAttendanceCount);
    }

    /**
     * 주어진 근태 상태와 비율을 사용하여 통계 맵을 업데이트합니다.
     *
     * @param statisticsMap 요일별 근태 통계를 저장하는 맵
     * @param dayKey        요일을 나타내는 키 (예: "monday", "tuesday")
     * @param status        근태 상태 (정상, 지각, 조퇴, 결근)
     * @param percentage    해당 근태 상태의 비율
     */
    private void updateStatisticsMap(Map<String, Map<String, Double>> statisticsMap, String dayKey,
            AttendanceStatus status, double percentage) {
        switch (status) {
            case 정상 -> statisticsMap.get(dayKey).put("on_time", percentage);
            case 지각 -> statisticsMap.get(dayKey).put("late", percentage);
            case 조퇴 -> statisticsMap.get(dayKey).put("left_early", percentage);
            case 결근 -> statisticsMap.get(dayKey).put("absent", percentage);
        }
    }

    /**
     * 통계 맵을 DTO 리스트로 변환합니다.
     *
     * @param statisticsMap 요일별 근태 통계 맵
     * @return 요일별 근태 통계 DTO 리스트
     */
    private List<DayAttendanceStatsResp> convertToDtoList(Map<String, Map<String, Double>> statisticsMap) {
        List<DayAttendanceStatsResp> statisticsList = new ArrayList<>();
        for (Map.Entry<String, Map<String, Double>> entry : statisticsMap.entrySet()) {
            statisticsList.add(new DayAttendanceStatsResp(entry.getKey(), entry.getValue()));
        }
        return statisticsList;
    }
    // 응답 예시
    /*
     * {
     * "sunday": {
     * "on_time": 80.0,
     * "late": 10.0,
     * "left_early": 5.0,
     * "absent": 5.0
     * },
     * "monday": {
     * "on_time": 85.0,
     * "late": 5.0,
     * "left_early": 7.0,
     * "absent": 3.0
     * },
     * "tuesday": {
     * "on_time": 90.0,
     * "late": 3.0,
     * "left_early": 5.0,
     * "absent": 2.0
     * },
     * "wednesday": {
     * "on_time": 88.0,
     * "late": 4.0,
     * "left_early": 6.0,
     * "absent": 2.0
     * },
     * "thursday": {
     * "on_time": 82.0,
     * "late": 6.0,
     * "left_early": 8.0,
     * "absent": 4.0
     * },
     * "friday": {
     * "on_time": 78.0,
     * "late": 10.0,
     * "left_early": 7.0,
     * "absent": 5.0
     * },
     * "saturday": {
     * "on_time": 75.0,
     * "late": 12.0,
     * "left_early": 8.0,
     * "absent": 5.0
     * }
     * }
     */

    /**
     * 모든 직원의 근태 기록을 초기화합니다.
     * 이 메서드는 모든 직원을 조회하고 각 직원에 대한 초기 근태 기록을 생성합니다.
     * 새로운 근태 추적 기간이 시작될 때 사용하도록 설계되었습니다.
     */
    @Transactional
    public void initAttendanceForAllEmployees() {
        List<Employee> employees = employeeService.getAll();
        for (Employee employee : employees) {
            initAttendanceRecord(employee);
        }
    }

    /**
     * 주어진 직원의 근태 기록을 초기화합니다.
     * 이 메서드는 직원의 정보를 사용하여 새로운 근태 기록을 생성하고
     * 이를 근태 저장소에 저장합니다.
     *
     * @param employee 근태 기록을 초기화할 직원
     */
    @Transactional
    private void initAttendanceRecord(Employee employee) {
        Attendance attendance = new Attendance(employee);
        attendanceRepo.save(attendance);
    }

    /**
     * 주어진 직원의 가장 최근 근태 기록을 조회합니다.
     * 
     * @param employee 근태 기록을 조회할 직원
     * @return 직원의 가장 최근 근태 기록
     * @throws CustomException 근태 기록을 찾을 수 없는 경우
     */
    public Attendance findLatestAttendanceByEmployee(Employee employee) {
        return attendanceRepo.findTopByEmployeeOrderByCheckInTimeDesc(employee)
                .orElseThrow(() -> new CustomException(ErrorEnum.ATTENDANCE_NOT_FOUND));
    }

    /**
     * 주어진 직원의 출근 및 퇴근 시간을 기록합니다.
     * 
     * 이 메서드는 직원의 가장 최근 근태 기록을 조회하고, 주어진 출근 및 퇴근 시간이 유효한지 확인한 후,
     * 근태 상태를 업데이트합니다. 그런 다음, 업데이트된 근태 기록을 저장소에 저장합니다.
     *
     * @param employee     출근 및 퇴근 시간을 기록할 직원
     * @param checkInTime  직원의 실제 출근 시간
     * @param checkOutTime 직원의 실제 퇴근 시간
     * @throws CustomException 근태 기록을 찾을 수 없는 경우
     */
    @Transactional
    public void recordEmployeeCheckInOut(Employee employee, LocalDateTime checkInTime, LocalDateTime checkOutTime) {
        Attendance attendance = getLatestAttendance(employee);
        LocalDateTime originalCheckInTime = employee.getPosition().getCheckInTime();
        LocalDateTime originalCheckOutTime = employee.getPosition().getCheckOutTime();

        boolean isCheckInValid = isCheckInValid(checkInTime, originalCheckInTime);
        boolean isCheckOutValid = isCheckOutValid(checkOutTime, originalCheckOutTime);

        AttendanceLog log = AttendanceLog.builder()
                .attendance(attendance)
                .isCheckInValid(isCheckInValid)
                .isCheckOutValid(isCheckOutValid)
                .checkInTime(checkInTime)
                .checkOutTime(checkOutTime)
                .build();

        updateAttendanceStatus(log);
        attendanceRepo.save(attendance);
    }

    /**
     * 주어진 직원의 가장 최근 근태 기록을 조회합니다.
     *
     * @param employee 근태 기록을 조회할 직원
     * @return 직원의 가장 최근 근태 기록
     * @throws CustomException 근태 기록을 찾을 수 없는 경우
     */
    private Attendance getLatestAttendance(Employee employee) {
        return attendanceRepo.findTopByEmployeeOrderByCheckInTimeDesc(employee)
                .orElseThrow(() -> new CustomException(ErrorEnum.ATTENDANCE_NOT_FOUND));
    }

    /**
     * 주어진 출근 및 퇴근 시간의 유효성을 기반으로 근태 상태를 업데이트합니다.
     * 
     * 이 메서드는 출근 및 퇴근 시간이 유효한지 여부에 따라 근태 상태를 업데이트하고,
     * 결근이 아닌 경우 출근 및 퇴근 시간을 설정합니다.
     *
     * @param log 출근 및 퇴근 시간과 유효성 정보를 포함하는 AttendanceLog 객체
     */
    private void updateAttendanceStatus(AttendanceLog log) {
        log.attendance().updateStatus(log.isCheckInValid(), log.isCheckOutValid());
        if (!log.attendance().getStatus().equals(AttendanceStatus.결근)) {
            log.attendance().setCheckInTime(log.checkInTime());
            log.attendance().setCheckOutTime(log.checkOutTime());
        }
    }

    @Builder
    private record AttendanceLog(
            Attendance attendance, boolean isCheckInValid, boolean isCheckOutValid, LocalDateTime checkInTime,
            LocalDateTime checkOutTime) {
    }

    /**
     * 주어진 출근 시간이 유효한지 확인합니다.
     *
     * @param checkInTime         직원의 실제 출근 시간
     * @param originalCheckInTime 직원의 원래 출근 시간
     * @return 출근 시간이 유효하면 true, 그렇지 않으면 false
     */
    private boolean isCheckInValid(LocalDateTime checkInTime, LocalDateTime originalCheckInTime) {
        if (checkInTime == null) {
            return false;
        }
        return checkInTime.getHour() < originalCheckInTime.getHour() ||
                (checkInTime.getHour() == originalCheckInTime.getHour()
                        && checkInTime.getMinute() <= originalCheckInTime.getMinute());
    }

    /**
     * 주어진 퇴근 시간이 유효한지 확인합니다.
     *
     * @param checkOutTime         직원의 실제 퇴근 시간
     * @param originalCheckOutTime 직원의 원래 퇴근 시간
     * @return 퇴근 시간이 유효하면 true, 그렇지 않으면 false
     */
    private boolean isCheckOutValid(LocalDateTime checkOutTime, LocalDateTime originalCheckOutTime) {
        if (checkOutTime == null) {
            return false;
        }
        return checkOutTime.getHour() > originalCheckOutTime.getHour() ||
                (checkOutTime.getHour() == originalCheckOutTime.getHour()
                        && checkOutTime.getMinute() >= originalCheckOutTime.getMinute());
    }
}
