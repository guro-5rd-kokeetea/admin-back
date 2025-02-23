package guro.spring.admin.exception;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum ErrorEnum {
    VALIDATION_ERROR(400, "VALIDATION_ERROR", "검증 실패"),
    LOGIN_EMAIL_INVALID(401, "LOGIN_EMAIL_INVALID", "이메일이 존재하지 않습니다."),
    LOGIN_PASSWORD_UNMATCHED(401, "LOGIN_PASSWORD_UNMATCHED", "비밀번호가 일치하지 않습니다."),
    SIGN_UP_USER_NAME_DUPLICATION(409, "SIGN_UP_USER_NAME_DUPLICATION", "이미 존재하는 아이디입니다."),
    SIGN_UP_EMAIL_DUPLICATION(409, "SIGN_UP_USER_NAME_DUPLICATION", "이미 존재하는 이메일입니다."),
    UPDATE_EMAIL_DUPLICATION(409, "UPDATE_EMAIL_DUPLICATION", "이미 존재하는 이메일입니다."),
    UNAUTHORIZED(401, "UNAUTHORIZED", "인증되지 않은 사용자입니다."),
    NO_AUTHORITY(403, "NO_AUTHORITY", "권한이 없습니다."),
    BRANCH_NOT_FOUND(404, "BRANCH_NOT_FOUND", "지점을 찾을 수 없습니다."),
    FAQ_NOT_FOUND(404, "FAQ_NOT_FOUND", "FAQ를 찾을 수 없습니다."),
    BRANCH_EMPTY(404, "BRANCH_EMPTY", "지점이 존재하지 않습니다."),
    PRODUCT_EMPTY(404, "PRODUCT_EMPTY", "상품이 존재하지 않습니다."),
    PRODUCT_NOT_FOUND(404, "PRODUCT_NOT_FOUND", "상품을 찾을 수 없습니다."),
    INVALID_PASSWORD(400, "INVALID_PASSWORD", "비밀번호가 일치하지 않습니다."),
    OPTION_EMPTY(404, "OPTION_EMPTY", "옵션이 존재하지 않습니다."),
    CART_EMPTY(404, "CART_EMPTY", "장바구니가 비어있습니다."),
    COUPON_NOT_FOUND(404, "COUPON_NOT_FOUND", "사용 가능한 쿠폰이 없습니다."),
    POINT_USAGE_INVALID(400, "POINT_USAGE_INVALID", "포인트는 100 단위로만 사용 가능합니다."),
    POINT_BALANCE_INSUFFICIENT(400, "POINT_BALANCE_INSUFFICIENT", "포인트가 부족합니다."),
    NOTICE_NOT_FOUND(404, "NOTICE_NOT_FOUND", "공지사항을 찾을 수 없습니다"),
    PRODUCT_HAS_NO_OPTION(404, "PRODUCT_HAS_NO_OPTION", "해당 상품에 옵션이 존재하지 않습니다."),
    ORDER_HISTORY_NOT_FOUND(404, "ORDER_HISTORY_NOT_FOUND", "조회된 주문 내역이 없습니다."),
    INVALID_INPUT(400, "INVALID_INPUT", "유효하지 않은 입력입니다."), // 유효하지 않은 입력
    DATA_NOT_FOUND(404, "DATA_NOT_FOUND", "데이터를 찾을 수 없습니다."), // 데이터를 찾을 수 없음
    QUESTION_NOT_FOUND(404, "QUESTION_NOT_FOUND" , "조회된 질문이 없습니다."),
    INVALID_DISCOUNT(400, "INVALID_DISCOUNT", "할인 금액이 주문 금액보다 큽니다."),
    CONCURRENT_UPDATE_ERROR(409, "CONCURRENT_UPDATE_ERROR", "동시에 수정된 데이터가 있습니다."),
    INVALID_DATE_RANGE(400, "INVALID_DATE_RANGE", "날짜 범위가 올바르지 않습니다."),
    MEMBER_NOT_FOUND(404, "MEMBER_NOT_FOUND", "회원을 찾을 수 없습니다."),
    EMPLOYEE_NOT_FOUND(404, "EMPLOYEE_NOT_FOUND", "직원을 찾을 수 없습니다."),
    POSITION_NOT_FOUND(404, "POSITION_NOT_FOUND", "직책을 찾을 수 없습니다."),
    EMPLOYEE_NOT_IN_BRANCH(400, "EMPLOYEE_NOT_IN_BRANCH", "해당 지점의 직원이 아닙니다."),
    STOCK_ORDER_NOT_FOUND(404, "STOCK_ORDER_NOT_FOUND", "해당 발주 내역이 존재하지 않습니다."),
    INVALID_STOCK_ORDER_STATUS(400, "INVALID_ORDER_STATUS", "유효하지 않은 발주 상태입니다."),
    INGREDIENT_NOT_FOUND(404, "INGREDIENT_NOT_FOUND", "재료를 찾을 수 없습니다."),
    ORDER_NOT_FOUND(404, "ORDER_NOT_FOUND", "주문을 찾을 수 없습니다."),
    ATTENDANCE_NOT_FOUND(404, "ATTENDANCE_NOT_FOUND", "근태를 찾을 수 없습니다."),
    INVALID_BRANCH_ID(400, "INVALID_BRANCH_ID", "유효하지 않은 지점입니다."),
    INTERRUPTED(500, "INTERRUPTED", "요청이 중단되었습니다."),
    TIMEOUT(500, "TIMEOUT", "요청 시간이 초과되었습니다."),
    ;

    public final int code;
    public final String status;
    public final String message;
}
