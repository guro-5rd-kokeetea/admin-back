package guro.spring.admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import guro.spring.admin.dto.req.BranchIdReq;
import guro.spring.admin.service.CallService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/calls")
@RequiredArgsConstructor
public class CallController {
    private final CallService callService;

    @PostMapping
    public ResponseEntity<?> newCall(@ModelAttribute @Valid BranchIdReq request, @RequestBody String message) {
        callService.sendToAllEmitters(message);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public SseEmitter getCall(@ModelAttribute @Valid BranchIdReq request) {
        return callService.registerEmitter();
    }
}
