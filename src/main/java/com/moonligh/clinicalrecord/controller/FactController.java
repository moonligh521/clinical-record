package com.moonligh.clinicalrecord.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.moonligh.clinicalrecord.domain.AppendCommand;
import com.moonligh.clinicalrecord.domain.ChartSnapshot;
import com.moonligh.clinicalrecord.service.ClinicalRecordService;
import com.moonligh.consult.framework.Result;

@RestController
@RequestMapping("/internal/facts")
public class FactController {

    private final ClinicalRecordService records;

    public FactController(ClinicalRecordService records) {
        this.records = records;
    }

    @PostMapping
    public Result<ChartSnapshot> append(@RequestBody AppendCommand command) {
        return Result.ok(records.append(command));
    }
}
