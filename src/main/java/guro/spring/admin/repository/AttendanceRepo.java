package guro.spring.admin.repository;

import guro.spring.admin.entity.Employee;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.dto.repo.AttendanceRepoDTO;
import guro.spring.admin.entity.Attendance;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepo extends JpaRepository<Attendance, Long> {

    /**
     * 특정 직원의 근태 내역 조회
     */

    /*
     * CAST(a.checkInTime AS LocalDate)
     * - a.checkInTime을 LocalDate로 캐스팅하여 LocalDate 타입으로 반환
     * - 만약 FUNCTION('DATE', a.checkInTime)을 사용하면 LocalDate 타입이 아닌 Date 타입으로 반환됨
     */
    @Query(value = """
            SELECT new guro.spring.admin.dto.repo.AttendanceRepoDTO$AttendanceResp(
                CAST(a.checkInTime AS LocalDate), 
                a.checkInTime,
                a.checkOutTime,
                a.status
            )
            FROM Attendance a
            WHERE a.employee = :employee
            ORDER BY a.checkInTime DESC
            """, 
            countQuery = """
                SELECT COUNT(a)
                FROM Attendance a
                WHERE a.employee = :employee
            """)
    Page<AttendanceRepoDTO.AttendanceResp> findByEmployee(@Param("employee") Employee employee, Pageable pageable);

    /**
     * 특정 직원의 특정 날짜의 근태 내역 조회
     */
    List<Attendance> findByEmployeeAndCheckInTimeBetween(Employee employee, LocalDateTime start, LocalDateTime end);

    /**
     * 요일별 근태 통계 조회 (오늘 제외)
     * - 요일별 출근, 지각, 조퇴, 결근 개수 및 전체 개수를 함께 가져옴
     */
    // 동주가 한 버전
    // 02-12
    /*
     * @Query("""
     * SELECT new guro.spring.admin.dto.repo.AttendanceRepoDTO$DayAttendanceStats(
     * EXTRACT(DOW FROM a.checkInTime) AS dayOfWeek,
     * a.status AS status,
     * COUNT(a.id) AS count)
     * FROM Attendance a
     * WHERE DATE(a.checkInTime) < :today
     * GROUP BY EXTRACT(DOW FROM a.checkInTime), a.status
     * ORDER BY EXTRACT(DOW FROM a.checkInTime)
     * """)
     */
    @Query(""" 
            SELECT new guro.spring.admin.dto.repo.AttendanceRepoDTO$DayAttendanceStats( 
                DAYOFWEEK(a.checkInTime), 
                a.status, 
                COUNT(a.id) 
            ) 
            FROM Attendance a 
            WHERE CAST(a.checkInTime as LocalDate) < :today 
            GROUP BY DAYOFWEEK(a.checkInTime), a.status 
            ORDER BY DAYOFWEEK(a.checkInTime) 
            """)
    List<AttendanceRepoDTO.DayAttendanceStats> findDayAttendanceStatistics(@Param("today") LocalDate today);

    /**
     * 전체 근태 개수 조회 (오늘 전까지)
     */
    @Query("SELECT COUNT(a) FROM Attendance a WHERE CAST(a.checkInTime as LocalDate) < :today")
    long countByCheckInTimeBefore(@Param("today") LocalDate today);

    Optional<Attendance> findTopByEmployeeOrderByCheckInTimeDesc(Employee employee);
}
