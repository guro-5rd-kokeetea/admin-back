package guro.spring.admin.dto.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import guro.spring.admin.entity.Position;
import jakarta.validation.constraints.NotBlank;

public record EmployeeRegisterReq(
        @NotBlank(message = "직책을 입력해주세요.")
        Position position, // 직책
        @NotBlank(message = "이름을 입력해주세요.")
        String name, // 이름
        @NotBlank(message = "전화번호를 입력해주세요.")
        String phone, // 전화번호
        @NotBlank(message = "카드 UUID를 입력해주세요.")
        @JsonProperty("card_uuid")
        String cardUuid // 카드 UUID
) {
}
