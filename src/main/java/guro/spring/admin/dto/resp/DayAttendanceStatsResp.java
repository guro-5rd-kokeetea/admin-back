package guro.spring.admin.dto.resp;

import java.util.Map;

public record DayAttendanceStatsResp(
        String day, // 요일 (sunday, monday, ...)
        Map<String, Double> statistics // {"on_time": 80.0, "late": 10.0, "left_early": 5.0, "absent": 5.0}
) {}
