package guro.spring.admin.dto.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import guro.spring.admin.entity.Position;

public record EmployeeUpdateReq(
        Position position, // 직책
        String name, // 이름
        String phone, // 전화번호
        @JsonProperty("card_uuid")
        String cardUuid // 카드 UUID
) {}
