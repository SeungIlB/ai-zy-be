package com.elice.ai_zy.proceedings.controller;

import com.elice.ai_zy.proceedings.dto.CreateProceedingsDTO;
import com.elice.ai_zy.proceedings.dto.UpdateProceedingsDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.ProceedingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProceedingsController {

    private final ProceedingsService proceedingsService;

    @PostMapping("/{projectId}/proceedings")
    public ResponseEntity<Proceedings> createProceeding(@RequestBody CreateProceedingsDTO dto, @PathVariable String projectId) {
        return ResponseEntity.ok(proceedingsService.createProceedings(dto, projectId));
    }

    @GetMapping("/{projectId}/proceedings/{proceedingsId}")
    public ResponseEntity<Proceedings> getProceedingById(@PathVariable String projectId, @PathVariable String proceedingsId) {
        return ResponseEntity.ok(proceedingsService.readProceedingById(projectId, proceedingsId));
    }

    @GetMapping("/{projectId}/proceedings")
    public ResponseEntity<List<Proceedings>> getAllProceedings(@PathVariable String projectId) {
        return ResponseEntity.ok(proceedingsService.readAllProceedings(projectId));
    }

    @PutMapping("/{projectId}/proceedings/{proceedingsId}")
    public ResponseEntity<Proceedings> updateProceeding(@PathVariable String proceedingsId, @RequestBody UpdateProceedingsDTO dto, @PathVariable String projectId) {
        return ResponseEntity.ok(proceedingsService.updateProceeding(proceedingsId, dto, projectId));
    }

    @DeleteMapping("/{projectId}/proceedings/{proceedingsId}")
    public ResponseEntity<String> deleteProceeding(@PathVariable String proceedingsId, @PathVariable String projectId) {
        return ResponseEntity.ok(proceedingsService.deleteProceeding(proceedingsId, projectId));
    }
}
