package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.Member;

public interface MemberRepo extends JpaRepository<Member, Long> {

    
}
