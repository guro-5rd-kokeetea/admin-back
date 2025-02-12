package guro.spring.admin.repository;

import guro.spring.admin.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.Attendance;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface AttendanceRepo extends JpaRepository<Attendance, Long> {

    /**
     * 특정 직원의 근태 내역 조회 (페이지네이션 적용)
     */
    Page<Attendance> findByEmployee(Employee employee, Pageable pageable);

    /**
     * 특정 직원의 특정 날짜의 근태 내역 조회
     */
    List<Attendance> findByEmployeeAndCheckInTimeBetween(Employee employee, LocalDateTime start, LocalDateTime end);

    /**
     * 요일별 근태 통계 조회 (오늘 제외)
     * - 요일별 출근, 지각, 조퇴, 결근 개수 및 전체 개수를 함께 가져옴
     */
    @Query("""
        SELECT 
            FUNCTION('DAYOFWEEK', a.checkInTime) AS dayOfWeek, 
            a.status AS status,
            COUNT(a.id) AS count
        FROM Attendance a
        WHERE FUNCTION('DATE', a.checkInTime) < :today
        GROUP BY FUNCTION('DAYOFWEEK', a.checkInTime), a.status
        ORDER BY FUNCTION('DAYOFWEEK', a.checkInTime)
        """)
    List<Object[]> findWeeklyAttendanceStatistics(@Param("today") LocalDate today);

    /**
     * 전체 근태 개수 조회 (오늘 전까지)
     */
    long countByCheckInTimeBefore(LocalDate today);
}
