package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.Option;

public interface OptionRepo extends JpaRepository<Option, Long> {
    
}
