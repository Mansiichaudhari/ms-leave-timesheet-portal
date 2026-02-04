package com.example.ltp.leave;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {
  private final LeaveService service;

  @PostMapping
  public LeaveRequest submit(@RequestBody SubmitLeaveRequest req) {
    return service.submit(req.startDate, req.endDate, req.reason);
  }

  @GetMapping("/my")
  public List<LeaveRequest> my() { return service.myLeaves(); }

  @GetMapping("/pending")
  public List<LeaveRequest> pending() { return service.pending(); }

  @PostMapping("/{id}/decision")
  public LeaveRequest decision(@PathVariable Long id, @RequestBody DecisionRequest req) {
    return service.decide(id, req.approve, req.comment);
  }

  @GetMapping
  public List<LeaveRequest> all() { return service.all(); }

  @Data public static class SubmitLeaveRequest {
    public LocalDate startDate;
    public LocalDate endDate;
    public String reason;
  }
  @Data public static class DecisionRequest {
    public boolean approve;
    public String comment;
  }
}
