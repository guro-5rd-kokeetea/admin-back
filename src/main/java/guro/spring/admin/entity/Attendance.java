package guro.spring.admin.entity;

import java.time.LocalDateTime;

import guro.spring.admin.enums.AttendanceStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class Attendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 기본 키

    @Column(nullable = true)
    private LocalDateTime checkInTime; // 출근 시간

    @Column(nullable = true)
    private LocalDateTime checkOutTime; // 퇴근 시간

    @Column(nullable = false)
    private AttendanceStatus status; // 근태 상태

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Employee employee; // 외래 키 (employee : attendance = N : 1)
}
