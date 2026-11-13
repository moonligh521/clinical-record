package com.moonligh.clinicalrecord.infrastructure.persistence;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.moonligh.clinicalrecord.domain.ChartSnapshot;
import com.moonligh.clinicalrecord.domain.ChartStore;
import com.moonligh.clinicalrecord.domain.ClinicalChart;
import com.moonligh.clinicalrecord.domain.StoredFact;

@Repository
public class ChartStoreImpl implements ChartStore {

    private final ClinicalChartMapper mapper;
    private final AtomicLong sequence = new AtomicLong();

    public ChartStoreImpl(ClinicalChartMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public ChartSnapshot findCommand(String commandId) {
        Long version = mapper.selectVersionByCommand(commandId);
        if (version == null) {
            return null;
        }
        String patientId = mapper.selectPatientByCommand(commandId);
        return ClinicalChart.project(patientId, version, mapper.selectFacts(patientId));
    }

    @Override
    public ChartSnapshot append(String commandId, String patientId, List<StoredFact> facts) {
        ChartSnapshot existing = findCommand(commandId);
        if (existing != null) {
            return existing;
        }
        if (mapper.selectVersion(patientId) == null) {
            mapper.insertPatient(patientId);
        }
        long version = mapper.selectVersion(patientId) + 1;
        for (StoredFact fact : facts) {
            mapper.insertFact(new StoredFact(
                    fact.factId(), fact.patientId(), fact.factType(), fact.statement(), fact.author(),
                    fact.basis(), fact.code(), fact.displayName(), fact.replacesFactId(), fact.commandId(),
                    sequence.incrementAndGet()));
        }
        mapper.updateVersion(patientId, version);
        mapper.insertCommand(commandId, patientId, version);
        return ClinicalChart.project(patientId, version, mapper.selectFacts(patientId));
    }

    @Override
    public ChartSnapshot snapshot(String patientId) {
        Long version = mapper.selectVersion(patientId);
        if (version == null) {
            return ClinicalChart.project(patientId, 0, List.of());
        }
        return ClinicalChart.project(patientId, version, mapper.selectFacts(patientId));
    }
}
