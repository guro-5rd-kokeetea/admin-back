package guro.spring.admin.repository;

import guro.spring.admin.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.Employee;

import java.util.List;

public interface EmployeeRepo extends JpaRepository<Employee, Long> {
    // 특정 지점의 모든 직원 내역(이름, 연락처, 직급) 조회
    List<Employee> findByBranch(Branch branch);
}
