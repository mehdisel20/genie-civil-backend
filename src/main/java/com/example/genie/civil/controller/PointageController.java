package com.example.genie.civil.controller;

import com.example.genie.civil.dto.PointageDTO;
import com.example.genie.civil.dto.PointageSummaryDTO;
import com.example.genie.civil.service.PointageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/pointages")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PointageController {

    private final PointageService pointageService;

    @GetMapping
    public ResponseEntity<List<PointageDTO>> getAll() {
        return ResponseEntity.ok(pointageService.findAll());
    }

    @GetMapping("/summary/user/{userId}")
    public ResponseEntity<PointageSummaryDTO> getSummaryForUser(
            @PathVariable Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate reference = (date == null) ? LocalDate.now() : date;
        return ResponseEntity.ok(pointageService.getSummaryForUser(userId, reference));
    }

    @GetMapping("/summary/global")
    public ResponseEntity<PointageSummaryDTO> getGlobalSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate reference = (date == null) ? LocalDate.now() : date;
        return ResponseEntity.ok(pointageService.getGlobalSummary(reference));
    }

    @PostMapping
    public ResponseEntity<PointageDTO> create(
            @Valid @RequestBody PointageDTO dto) {
        return ResponseEntity.ok(pointageService.create(dto));
    }
}
