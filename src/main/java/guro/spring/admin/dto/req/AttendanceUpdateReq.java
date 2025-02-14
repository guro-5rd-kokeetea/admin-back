package guro.spring.admin.dto.req;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;

import jakarta.validation.constraints.NotBlank;

public record AttendanceUpdateReq(
    List<AttendanceRecord> attendances
) {
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static record AttendanceRecord(
        @NotBlank(message = "카드 UUID는 필수 입력 값입니다.")
        String cardUuid,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime checkInTime,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime checkOutTime
    ) {}
}
