package guro.spring.admin.service;

import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.Employee;
import guro.spring.admin.repository.EmployeeRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepo employeeRepo;
    private final BranchService branchService;

    /**
     * 특정 지점의 직원 목록 조회 (이름, 연락처, 직책)
     */
    @Transactional(readOnly = true)
    public List<Employee> getEmployeesByBranch(Branch branch) {
        return employeeRepo.findByBranch(branch);
    }
}
