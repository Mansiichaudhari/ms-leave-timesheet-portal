package com.example.ltp.leave;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.ltp.common.SecurityUtil;

@Service
@RequiredArgsConstructor
public class LeaveService {
  private final LeaveRepository repo;

  @Transactional
  public LeaveRequest submit(LocalDate start, LocalDate end, String reason) {
    if (start == null || end == null) throw new IllegalArgumentException("Start and end dates are required");
    if (end.isBefore(start)) throw new IllegalArgumentException("End date cannot be before start date");
    if (reason == null || reason.trim().isEmpty()) throw new IllegalArgumentException("Reason is required");

    LeaveRequest r = LeaveRequest.builder()
      .employeeUsername(SecurityUtil.username())
      .startDate(start)
      .endDate(end)
      .reason(reason.trim())
      .status(LeaveStatus.PENDING)
      .createdAt(Instant.now())
      .build();

    return repo.save(r);
  }

  public List<LeaveRequest> myLeaves() {
    return repo.findByEmployeeUsernameOrderByCreatedAtDesc(SecurityUtil.username());
  }

  public List<LeaveRequest> pending() {
    return repo.findByStatusOrderByCreatedAtAsc(LeaveStatus.PENDING);
  }

  public List<LeaveRequest> all() {
    return repo.findAll();
  }

  @Transactional
  public LeaveRequest decide(Long id, boolean approve, String comment) {
    LeaveRequest r = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Leave not found: " + id));
    if (r.getStatus() != LeaveStatus.PENDING) throw new IllegalStateException("Leave is already decided");

    r.setStatus(approve ? LeaveStatus.APPROVED : LeaveStatus.REJECTED);
    r.setManagerUsername(SecurityUtil.username());
    r.setManagerComment(comment == null ? null : comment.trim());
    r.setDecidedAt(Instant.now());
    return repo.save(r);
  }
}
