package guro.spring.admin.dto.req;

import guro.spring.admin.enums.BranchStatus;

public record BranchUpdateReq(
        String name, // 지점명
        String phone, // 전화번호
        BranchStatus status // 영업 상태
)
{}
