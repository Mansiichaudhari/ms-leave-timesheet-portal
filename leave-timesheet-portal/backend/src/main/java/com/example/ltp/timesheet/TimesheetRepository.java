package com.example.ltp.timesheet;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TimesheetRepository extends JpaRepository<TimesheetEntry, Long> {
  List<TimesheetEntry> findByEmployeeUsernameOrderByCreatedAtDesc(String employeeUsername);
  List<TimesheetEntry> findByStatusOrderByCreatedAtAsc(TimesheetStatus status);
  Optional<TimesheetEntry> findByEmployeeUsernameAndWeekStart(String employeeUsername, LocalDate weekStart);
}
