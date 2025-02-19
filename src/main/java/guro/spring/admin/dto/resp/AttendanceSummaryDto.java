package guro.spring.admin.dto.resp;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import guro.spring.admin.dto.repo.AttendanceRepoDTO.AttendanceResp;

public record AttendanceSummaryDto(
    List<AttendanceResp> attendances,
    @JsonProperty("total_page")
    int totalPage
) {
    
}
