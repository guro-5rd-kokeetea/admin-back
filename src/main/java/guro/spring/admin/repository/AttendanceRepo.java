package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.Attendance;

public interface AttendanceRepo extends JpaRepository<Attendance, Long> {
    
}
