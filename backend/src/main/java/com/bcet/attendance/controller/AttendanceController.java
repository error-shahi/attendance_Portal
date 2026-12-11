package com.bcet.attendance.controller;

import com.bcet.attendance.model.Student;
import com.bcet.attendance.service.AttendanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/attendance")
@CrossOrigin(origins = "*")
public class AttendanceController {
    private final AttendanceService service;

    public AttendanceController(AttendanceService service) {
        this.service = service;
    }

    @GetMapping("/section/{section}")
    public List<Student> getStudentsBySection(@PathVariable String section) {
        return service.getStudentsBySection(section);
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submitAttendance(@RequestBody Map<String, Object> payload) {
        LocalDate date = LocalDate.parse(payload.get("date").toString());
        if (date.isAfter(LocalDate.now())) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Future attendance dates are not permitted."
            ));
        }

        String section = payload.get("section").toString();
        String subject = payload.get("subject").toString();
        List<Number> ids = (List<Number>) payload.get("presentStudentIds");
        Set<Long> presentIds = new HashSet<>();
        for (Number id : ids) {
            presentIds.add(id.longValue());
        }

        return ResponseEntity.ok(service.submitSectionAttendance(section, subject, date, presentIds));
    }

   @GetMapping("/records")
    public List<Long> getSavedPresentIds(
            @RequestParam String section,
            @RequestParam String subject,
            @RequestParam String date) {
        LocalDate parsedDate = LocalDate.parse(date);
        return service.getPresentStudentIds(section, subject, parsedDate);
    }
}