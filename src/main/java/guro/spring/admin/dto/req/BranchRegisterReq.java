package guro.spring.admin.dto.req;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record BranchRegisterReq(
        @NotBlank(message = "지점명을 입력해주세요.")
        String name, // 지점명
        @NotBlank(message = "전화번호를 입력해주세요.")
        String phone, // 전화번호
        @NotBlank(message = "이메일을 입력해주세요.")
        @Email
        String email, // 이메일
        @NotBlank(message = "주소를 입력해주세요.")
        String address, // 주소
        @NotBlank(message = "비밀번호를 입력해주세요.")
        String password // 비밀번호
) {}
