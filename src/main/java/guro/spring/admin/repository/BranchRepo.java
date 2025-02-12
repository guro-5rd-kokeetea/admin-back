package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.Branch;

public interface BranchRepo extends JpaRepository<Branch, Long> {
} 
