package com.example.ltp.timesheet;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.ltp.common.SecurityUtil;

@Service
@RequiredArgsConstructor
public class TimesheetService {
  private final TimesheetRepository repo;

  @Transactional
  public TimesheetEntry submit(LocalDate weekStart, int totalHours, String notes) {
    if (weekStart == null) throw new IllegalArgumentException("weekStart is required");
    if (totalHours <= 0 || totalHours > 168) throw new IllegalArgumentException("totalHours must be between 1 and 168");

    String user = SecurityUtil.username();
    repo.findByEmployeeUsernameAndWeekStart(user, weekStart).ifPresent(e -> {
      throw new IllegalStateException("Timesheet already submitted for weekStart=" + weekStart);
    });

    TimesheetEntry t = TimesheetEntry.builder()
      .employeeUsername(user)
      .weekStart(weekStart)
      .totalHours(totalHours)
      .notes(notes == null ? null : notes.trim())
      .status(TimesheetStatus.PENDING)
      .createdAt(Instant.now())
      .build();

    return repo.save(t);
  }

  public List<TimesheetEntry> myTimesheets() {
    return repo.findByEmployeeUsernameOrderByCreatedAtDesc(SecurityUtil.username());
  }

  public List<TimesheetEntry> pending() {
    return repo.findByStatusOrderByCreatedAtAsc(TimesheetStatus.PENDING);
  }

  @Transactional
  public TimesheetEntry decide(Long id, boolean approve, String comment) {
    TimesheetEntry t = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Timesheet not found: " + id));
    if (t.getStatus() != TimesheetStatus.PENDING) throw new IllegalStateException("Timesheet is already decided");

    t.setStatus(approve ? TimesheetStatus.APPROVED : TimesheetStatus.REJECTED);
    t.setManagerUsername(SecurityUtil.username());
    t.setManagerComment(comment == null ? null : comment.trim());
    t.setDecidedAt(Instant.now());
    return repo.save(t);
  }
}
