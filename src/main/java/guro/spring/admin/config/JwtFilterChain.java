package guro.spring.admin.config;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import guro.spring.admin.entity.Branch;
import guro.spring.admin.repository.BranchRepo;
import guro.spring.admin.util.JwtUtil;

import java.io.IOException;

// import authentication
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtFilterChain extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    private final BranchRepo branchRepo;

    @SuppressWarnings("null")
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String token = resolveToken(request);
        
        if (token != null) {
            Branch branch = validateToken(token);
            if (branch != null) {
                setAuthentication(branch);
            } else {
                log.info("No branch found in validateToken");
            }
        } else {
            log.info("No token found in validateToken");
        }


        filterChain.doFilter(request, response);
    }

    // method for get token from header
    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        log.info("No token found in resolveToken");
        return null;
    }

    private Branch validateToken(String token) {
        // check token is valid
        // and branch is valid
        log.info("validateToken: {}", token);
        return branchRepo.findByEmail(jwtUtil.getEmail(token)).orElse(null);
    }

    // method for set authentication
    private void setAuthentication(Branch branch) {
        Authentication auth = new UsernamePasswordAuthenticationToken(branch.getId(), null,
                branch.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
        log.info("Authentication set for branch: {}", branch.getEmail());
    }
}
