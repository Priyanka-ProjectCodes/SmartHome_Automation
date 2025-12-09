package com.smarthome.backendautomation.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    // -------------------------------------------------------
// CREATE SCHEDULE
// -------------------------------------------------------
    @PostMapping
    public ResponseEntity<ScheduleResponseDto> create(@RequestBody ScheduleRequestDto dto) {
        ScheduleResponseDto created = scheduleService.createSchedule(dto);
        return ResponseEntity.ok(created);
    }

    // -------------------------------------------------------
// CANCEL SCHEDULE
// -------------------------------------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<String> cancel(@PathVariable Long id) {
        scheduleService.cancelSchedule(id);
        return ResponseEntity.ok("Schedule cancelled: " + id);
    }

    // -------------------------------------------------------
// GET ALL SCHEDULES
// -------------------------------------------------------
    @GetMapping
    public ResponseEntity<List<ScheduleResponseDto>> listAll() {
        return ResponseEntity.ok(scheduleService.listAll());
    }

    // -------------------------------------------------------
// GET SCHEDULE BY ID
// -------------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<ScheduleResponseDto> getById(@PathVariable Long id) {
        ScheduleResponseDto dto = scheduleService.listAll()
                .stream()
                .filter(s -> s.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Schedule not found"));
        return ResponseEntity.ok(dto);
    }

}
