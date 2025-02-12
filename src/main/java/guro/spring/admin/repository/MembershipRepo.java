package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.Membership;

public interface MembershipRepo extends JpaRepository<Membership, Long> {
    
}
