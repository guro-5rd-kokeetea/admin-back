package guro.spring.admin.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lombok.extern.slf4j.Slf4j;
import guro.spring.admin.dto.resp.ErrorResp;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandle {
    // 값 검증 실패 예외 처리
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResp> handleValidationExceptions(MethodArgumentNotValidException ex) {
        return ResponseEntity
                .status(ErrorEnum.VALIDATION_ERROR.code)
                .body(new ErrorResp(
                        ErrorEnum.VALIDATION_ERROR.code,
                        ErrorEnum.VALIDATION_ERROR.status,
                        ex.getBindingResult().getAllErrors().get(0).getDefaultMessage()));
    }

    // 로그인 이메일이 존재하지 않는 경우 예외 처리
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorResp> handleUsernameNotFoundException(UsernameNotFoundException ex) {
        return ResponseEntity
                .status(ErrorEnum.LOGIN_EMAIL_INVALID.code)
                .body(new ErrorResp(
                        ErrorEnum.LOGIN_EMAIL_INVALID.code,
                        ErrorEnum.LOGIN_EMAIL_INVALID.status,
                        ex.getMessage()));
    }

    // 로그인 패스워드 불일치 예외 처리
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResp> handleIllegalArgumentException(BadCredentialsException ex) {
        return ResponseEntity
                .status(ErrorEnum.LOGIN_PASSWORD_UNMATCHED.code)
                .body(new ErrorResp(
                        ErrorEnum.LOGIN_PASSWORD_UNMATCHED.code,
                        ErrorEnum.LOGIN_PASSWORD_UNMATCHED.status,
                        ex.getMessage()));
    }

    // JSON 파싱 에러 처리
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResp> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        String message = "잘못된 입력값입니다";

        // Enum 타입 에러 메시지 처리
        if (ex.getMessage().contains("Cannot deserialize value of type")) {
            String enumClassName = ex.getMessage().split("type `")[1].split("`")[0];
            String enumValues = ex.getMessage().split("values accepted for Enum class: ")[1];
            message = String.format("%s에 허용되지 않은 값입니다. 가능한 값: %s",
                    enumClassName.substring(enumClassName.lastIndexOf(".") + 1),
                    enumValues);
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResp(
                        HttpStatus.BAD_REQUEST.value(),
                        HttpStatus.BAD_REQUEST.getReasonPhrase(),
                        message));
    }

    // MissingServletRequestParameterException 처리
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResp> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResp(
                        HttpStatus.BAD_REQUEST.value(),
                        "MISSING_PARAMETER",
                        "필수 파라미터가 누락되었습니다"));
    }

    // 인증되지 않은 사용자 접근 예외 처리
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ErrorResp> handleAccessDeniedException(org.springframework.security.access.AccessDeniedException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(new ErrorResp(
                        HttpStatus.FORBIDDEN.value(),
                        "ACCESS_DENIED",
                        "접근이 거부되었습니다"));
    }

    // customexception 처리
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ErrorResp> handleCustomException(CustomException ex) {
        String errMessage = ex.getMessage().equals("") ? ex.getErrorEnum().message : ex.getMessage();
        log.info("CustomException: {}: {}", ex.getErrorEnum().status, errMessage);
        ErrorResp errorResp = new ErrorResp(ex.getErrorEnum().code, ex.getErrorEnum().status, errMessage);
        return ResponseEntity
                .status(ex.getErrorEnum().code)
                .body(errorResp);
    }

    // 다른 모든 예외 처리
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResp> handleException(Exception ex) {
        ex.printStackTrace();
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResp(
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                        ex.getMessage()));
    }
}
