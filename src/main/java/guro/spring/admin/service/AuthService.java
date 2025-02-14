package guro.spring.admin.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import guro.spring.admin.entity.Branch;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.exception.ErrorEnum;
import guro.spring.admin.repository.BranchRepo;
import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class AuthService {
    private final BranchRepo branchRepo;

    public Branch getLoginBranch() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Long id = (Long) authentication.getPrincipal();
            return branchRepo.findById(id).orElseThrow(() -> new CustomException(ErrorEnum.UNAUTHORIZED));
        } catch (Exception e) {
            throw new CustomException(ErrorEnum.UNAUTHORIZED);
        }
    }
}
