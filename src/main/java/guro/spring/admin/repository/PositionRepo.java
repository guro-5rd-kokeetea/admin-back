package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.Position;

public interface PositionRepo extends JpaRepository<Position, Long> {
    
}
