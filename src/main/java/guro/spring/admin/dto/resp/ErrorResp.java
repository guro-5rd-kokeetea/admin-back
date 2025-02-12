package guro.spring.admin.dto.resp;

public record ErrorResp(
    int code,
    String status,
    String message
) {
    
}
