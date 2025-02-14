package guro.spring.admin.dto.resp;

import guro.spring.admin.entity.Position;

public record EmployeeResp(
        Long id, // 직원 ID
        String name, // 직원 이름
        String phone, // 직원 전화번호
        Position position // 직원 직책
) {
    public static record EmployeeDetailDTO(
            String name, // 직원 이름
            String phone, // 직원 전화번호
            Position position, // 직원 직책
            int salary // 직원 급여
    ) {}
}
