package guro.spring.admin.controller;

import guro.spring.admin.dto.req.AttendanceUpdateReq;
import guro.spring.admin.service.AttendanceManagementService;
import guro.spring.admin.service.AttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/attendances")
@PreAuthorize("isAuthenticated()")
public class AttendanceController {
    private final AttendanceService attendanceService;
    private final AttendanceManagementService attendanceManagementService;

    /**
     * 25. 직원 근태 내역
     * GET/api/attendances?{param}
     * 
     * @param employeeId 직원 ID
     * @return AttendanceResp 직원의 근태 내역
     *         {
     *         date: 날짜,
     *         check_in_time: 출근 시간,
     *         check_out_time: 퇴근 시간,
     *         status: 근태
     *         },
     *         ...
     */
    @GetMapping
    public ResponseEntity<?> getAttendances(
            @RequestParam(name = "employeeId") long employeeId,
            @PageableDefault Pageable pageable) {
        return ResponseEntity.ok(attendanceManagementService.getAttendanceSummaryByEmployee(employeeId, pageable));
    }

    /**
     * 34. 요일별 근태 통계
     * GET /api/attendances/day-statistics
     * @ Map<String, Map<String, Double>> 요일별 근태 통계
     * {
     * sunday
     * monday
     * tuesday
     * wednesday
     * thursday
     * friday
     * saturday: {
     * on_time: 정상 출근 비율
     * late: 지각 비율
     * left_early: 조퇴 비율
     * absent: 결근 비율
     * }
     * }
     */
    @GetMapping("/day-statistics")
    public ResponseEntity<?> getDayAttendanceStatistics() {
        return ResponseEntity.ok(attendanceService.getDayAttendanceStatistics());
    }

    /**
     * 출근 및 퇴근 시간 업데이트 요청을 처리합니다.
     * 모든 직원의 근태 기록을 초기화한 후, 요청된 출근 및 퇴근 시간을 기록하고,
     * 결근 시 급여를 차감합니다.
     *
     * @param attendanceUpdateReq 출근 및 퇴근 시간 업데이트 요청 객체
     * @return ResponseEntity 응답 엔티티
     */
    @PostMapping
    @PreAuthorize("permitAll()")
    public ResponseEntity<?> updateAttendanceRecords(
            @RequestBody @Valid AttendanceUpdateReq attendanceUpdateReq) {
        attendanceManagementService.processAttendanceUpdates(attendanceUpdateReq);
        return ResponseEntity.ok().build();
    }
}
