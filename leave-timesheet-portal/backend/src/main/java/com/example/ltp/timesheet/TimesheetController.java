package com.example.ltp.timesheet;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/timesheets")
@RequiredArgsConstructor
public class TimesheetController {
  private final TimesheetService service;

  @PostMapping
  public TimesheetEntry submit(@RequestBody SubmitTimesheetRequest req) {
    return service.submit(req.weekStart, req.totalHours, req.notes);
  }

  @GetMapping("/my")
  public List<TimesheetEntry> my() { return service.myTimesheets(); }

  @GetMapping("/pending")
  public List<TimesheetEntry> pending() { return service.pending(); }

  @PostMapping("/{id}/decision")
  public TimesheetEntry decision(@PathVariable Long id, @RequestBody DecisionRequest req) {
    return service.decide(id, req.approve, req.comment);
  }

  @Data public static class SubmitTimesheetRequest {
    public LocalDate weekStart;
    public int totalHours;
    public String notes;
  }
  @Data public static class DecisionRequest {
    public boolean approve;
    public String comment;
  }
}
