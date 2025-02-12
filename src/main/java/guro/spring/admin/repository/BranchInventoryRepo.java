package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.BranchInventory;

public interface BranchInventoryRepo extends JpaRepository<BranchInventory, Long> {
    
}
