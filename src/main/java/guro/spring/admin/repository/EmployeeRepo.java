package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.Employee;

public interface EmployeeRepo extends JpaRepository<Employee, Long> {
    
}
