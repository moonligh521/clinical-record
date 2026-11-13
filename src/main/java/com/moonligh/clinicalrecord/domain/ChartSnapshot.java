package com.moonligh.clinicalrecord.domain;

import java.util.List;

public record ChartSnapshot(
        String patientId,
        long snapshotVersion,
        List<ChartItem> diagnoses,
        List<ChartItem> allergies,
        List<ChartItem> medications,
        List<ChartItem> observations,
        boolean available) {
}
