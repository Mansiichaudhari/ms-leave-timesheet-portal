package com.example.ltp.leave;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveRepository extends JpaRepository<LeaveRequest, Long> {
  List<LeaveRequest> findByEmployeeUsernameOrderByCreatedAtDesc(String employeeUsername);
  List<LeaveRequest> findByStatusOrderByCreatedAtAsc(LeaveStatus status);
}
