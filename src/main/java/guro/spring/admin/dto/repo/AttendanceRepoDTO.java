package guro.spring.admin.dto.repo;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import guro.spring.admin.enums.AttendanceStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AttendanceRepoDTO {
    public static record DayAttendanceStats(
            Integer day,
            AttendanceStatus status,
            Long count) {
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static record AttendanceResp(
            LocalDate date, // 출근 날짜
            LocalDateTime checkInTime, // 출근 시간
            LocalDateTime checkOutTime, // 퇴근 시간
            AttendanceStatus status // 근태
    ) {
        public AttendanceResp(LocalDate date, LocalDateTime checkInTime, LocalDateTime checkOutTime,
                AttendanceStatus status) {
            this.date = date;
            this.checkInTime = checkInTime;
            this.checkOutTime = checkOutTime;
            this.status = status;
        }
    }
}
