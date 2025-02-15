package guro.spring.admin.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record BranchRegisterReq(
        @NotBlank(message = "지점명을 입력해주세요.")
        String name, // 지점명
        @NotBlank(message = "전화번호를 입력해주세요.")
        String phone, // 전화번호
        @NotBlank(message = "이메일을 입력해주세요.")
//        @Pattern(regexp="^[0-9a-zA-Z]([-_.]?[0-9a-zA-Z])*@[0-9a-zA-Z]([-_.]?[0-9a-zA-Z])+[.][a-zA-Z]{2,3}$", message="이메일 주소 양식을 확인해주세요")
        String email, // 이메일
        @NotBlank(message = "주소를 입력해주세요.")
        String address, // 주소
        @NotBlank(message = "비밀번호를 입력해주세요.")
        String password // 비밀번호
) {}
