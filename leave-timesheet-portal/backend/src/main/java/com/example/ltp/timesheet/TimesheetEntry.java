package com.example.ltp.timesheet;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.Instant;

@Entity
@Table(name = "timesheet_entries")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TimesheetEntry {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String employeeUsername;

  @Column(nullable = false)
  private LocalDate weekStart;

  @Column(nullable = false)
  private Integer totalHours;

  @Column(length = 400)
  private String notes;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private TimesheetStatus status;

  private String managerUsername;

  @Column(length = 300)
  private String managerComment;

  @Column(nullable = false)
  private Instant createdAt;

  private Instant decidedAt;
}
