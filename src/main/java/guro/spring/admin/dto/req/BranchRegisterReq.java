package guro.spring.admin.dto.req;

public record BranchRegisterReq(
        String name, // 지점명
        String phone, // 전화번호
        String email, // 이메일
        String address, // 주소
        String password // 비밀번호
) {}
