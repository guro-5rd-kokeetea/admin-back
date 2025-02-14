package guro.spring.admin.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import guro.spring.admin.entity.Branch;
import guro.spring.admin.repository.BranchRepo;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final BranchRepo branchRepo;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Branch branch = branchRepo.findByEmail(email).orElse(null);
        if (branch == null) {
            throw new UsernameNotFoundException(email);
        }
        return new User(branch.getEmail(), branch.getPassword(), branch.getAuthorities());
    }
}
