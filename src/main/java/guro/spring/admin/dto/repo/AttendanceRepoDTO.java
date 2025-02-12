package guro.spring.admin.dto.repo;

import guro.spring.admin.enums.AttendanceStatus;

public class AttendanceRepoDTO {
    public static record WeeklyAttendanceStats(
        Integer day,
        AttendanceStatus status,
        Long count
    ) {}
}
