package guro.spring.admin.dto.resp;

import java.util.List;

import guro.spring.admin.dto.repo.AttendanceRepoDTO.AttendanceResp;

public record AttendanceSummaryDto(
    List<AttendanceResp> attendances,
    int totalPage
) {
    
}
