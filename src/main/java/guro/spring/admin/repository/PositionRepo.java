package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.Position;

import java.util.Optional;

public interface PositionRepo extends JpaRepository<Position, Long> {
    // 직급 이름으로 직급 조회
    Optional<Position> findByName(String name);
}
