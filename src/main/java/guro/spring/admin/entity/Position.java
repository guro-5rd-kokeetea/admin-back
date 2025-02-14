package guro.spring.admin.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class Position {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // 직급 ID (기본키)

    @Column(nullable = false)
    private String name; // 직급 이름

    @Column(nullable = false)
    private int salary; // 직급의 기본 급여

    @Column(nullable = false)
    private LocalDateTime checkInTime; // 출근 시간 (hh:mm 형식)

    @Column(nullable = false)
    private LocalDateTime checkOutTime; // 퇴근 시간 (hh:mm 형식)
}
