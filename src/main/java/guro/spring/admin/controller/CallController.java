package guro.spring.admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import guro.spring.admin.dto.req.BranchIdReq;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.exception.ErrorEnum;
import guro.spring.admin.service.CallService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;

@RequiredArgsConstructor
@RequestMapping("/api/calls")
@RestController
@PreAuthorize("isAuthenticated()")
public class CallController {
    private final CallService callService;

    /**
     * 새로운 호출을 생성하는 엔드포인트입니다.
     *
     * @param request 브랜치 ID를 포함하는 요청 객체
     * @param message 호출에 포함될 메시지
     * @return 성공적으로 호출이 생성되었음을 나타내는 ResponseEntity
     * @throws CustomException 브랜치 ID가 유효하지 않은 경우 발생
     */
    @PostMapping
    public ResponseEntity<?> newCall(
            @ModelAttribute @Valid BranchIdReq request,
            @RequestBody @Valid @NotNull String message) {
        if (request.branchId() != 2) {
            throw new CustomException(ErrorEnum.INVALID_BRANCH_ID);
        }
        callService.newCall(message);
        return ResponseEntity.ok().build();
    }

    /**
     * 호출 메시지를 가져오는 엔드포인트입니다.
     *
     * @param request 브랜치 ID를 포함하는 요청 객체
     * @return 호출 메시지를 포함하는 ResponseEntity
     * @throws CustomException 브랜치 ID가 유효하지 않은 경우 발생
     */
    @GetMapping
    public ResponseEntity<?> getCall(@ModelAttribute @Valid BranchIdReq request) {
        if (request.branchId() != 2) {
            throw new CustomException(ErrorEnum.INVALID_BRANCH_ID);
        }
        return ResponseEntity.ok(new CallMessage(callService.getMessage().join()));
    }

    private record CallMessage(String message) {
    }
}
