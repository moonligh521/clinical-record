package com.moonligh.clinicalrecord.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.moonligh.clinicalrecord.domain.AppendCommand;
import com.moonligh.clinicalrecord.domain.ChartRejected;
import com.moonligh.clinicalrecord.domain.ChartSnapshot;
import com.moonligh.clinicalrecord.domain.ChartStore;
import com.moonligh.clinicalrecord.domain.ClinicalChart;
import com.moonligh.consult.framework.BusinessException;
import com.moonligh.consult.framework.ErrorCode;

@Service
public class ClinicalRecordService {

    private final ClinicalChart chart;

    public ClinicalRecordService(ChartStore store) {
        this.chart = new ClinicalChart(store);
    }

    @Transactional
    public ChartSnapshot append(AppendCommand command) {
        try {
            return chart.append(command);
        } catch (ChartRejected error) {
            throw new BusinessException(ErrorCode.CHART_FACT_REJECTED, error.getMessage());
        }
    }

    public ChartSnapshot snapshot(String patientId) {
        try {
            return chart.snapshot(patientId);
        } catch (ChartRejected error) {
            throw new BusinessException(ErrorCode.CHART_FACT_REJECTED, error.getMessage());
        }
    }
}
