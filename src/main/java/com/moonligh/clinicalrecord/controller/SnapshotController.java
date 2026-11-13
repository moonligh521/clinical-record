package com.moonligh.clinicalrecord.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.moonligh.clinicalrecord.domain.ChartSnapshot;
import com.moonligh.clinicalrecord.service.ClinicalRecordService;
import com.moonligh.consult.framework.Result;

@RestController
@RequestMapping("/internal/patients/{patientId}/snapshot")
public class SnapshotController {

    private final ClinicalRecordService records;

    public SnapshotController(ClinicalRecordService records) {
        this.records = records;
    }

    @GetMapping
    public Result<ChartSnapshot> snapshot(@PathVariable String patientId) {
        return Result.ok(records.snapshot(patientId));
    }
}
