package com.moonligh.clinicalrecord.domain;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 追加临床事实并算出当前快照。同一命令号只生效一次。
 */
public final class ClinicalChart {

    private static final Set<String> TYPES = Set.of("DIAGNOSIS", "ALLERGY", "MEDICATION", "OBSERVATION", "NOTE");
    private static final Set<String> STATEMENTS = Set.of("PRESENT", "ABSENT");
    private static final Set<String> AUTHORS = Set.of("DOCTOR", "PATIENT", "DOCUMENT");

    private final ChartStore store;

    public ClinicalChart(ChartStore store) {
        this.store = store;
    }

    public ChartSnapshot append(AppendCommand command) {
        if (command == null || blank(command.commandId()) || blank(command.patientId())) {
            throw new ChartRejected("命令号和患者不能为空");
        }
        if (command.facts() == null || command.facts().isEmpty()) {
            throw new ChartRejected("至少要有一条事实");
        }
        for (FactInput fact : command.facts()) {
            validate(fact);
        }
        ChartSnapshot existing = store.findCommand(command.commandId());
        if (existing != null) {
            if (!existing.patientId().equals(command.patientId())) {
                throw new ChartRejected("命令号已用于其他患者");
            }
            return existing;
        }
        List<StoredFact> facts = new ArrayList<>();
        for (FactInput input : command.facts()) {
            facts.add(new StoredFact(
                    UUID.randomUUID().toString(),
                    command.patientId(),
                    input.factType(),
                    input.statement(),
                    input.author(),
                    input.basis(),
                    input.code(),
                    input.displayName(),
                    blank(input.replacesFactId()) ? null : input.replacesFactId(),
                    command.commandId(),
                    null));
        }
        return store.append(command.commandId(), command.patientId(), facts);
    }

    public ChartSnapshot snapshot(String patientId) {
        if (blank(patientId)) {
            throw new ChartRejected("患者不能为空");
        }
        return store.snapshot(patientId);
    }

    public static ChartSnapshot project(String patientId, long version, List<StoredFact> facts) {
        Map<String, StoredFact> current = new LinkedHashMap<>();
        for (StoredFact fact : facts) {
            if (!blank(fact.replacesFactId())) {
                current.remove(fact.replacesFactId());
            }
            current.put(fact.factId(), fact);
        }
        List<ChartItem> diagnoses = new ArrayList<>();
        List<ChartItem> allergies = new ArrayList<>();
        List<ChartItem> medications = new ArrayList<>();
        List<ChartItem> observations = new ArrayList<>();
        for (StoredFact fact : current.values()) {
            ChartItem item = new ChartItem(fact.factId(), fact.statement(), fact.author(), fact.code(), fact.displayName());
            switch (fact.factType()) {
                case "DIAGNOSIS" -> diagnoses.add(item);
                case "ALLERGY" -> allergies.add(item);
                case "MEDICATION" -> medications.add(item);
                case "OBSERVATION" -> observations.add(item);
                default -> {
                }
            }
        }
        return new ChartSnapshot(patientId, version, diagnoses, allergies, medications, observations, true);
    }

    private static void validate(FactInput fact) {
        if (fact == null || !TYPES.contains(fact.factType()) || !STATEMENTS.contains(fact.statement())
                || !AUTHORS.contains(fact.author())) {
            throw new ChartRejected("事实类型、陈述或来源不正确");
        }
        if ("DOCTOR".equals(fact.author()) && blank(fact.basis())) {
            throw new ChartRejected("医生确认的事实必须带就诊号");
        }
        if ("DOCUMENT".equals(fact.author()) && blank(fact.basis())) {
            throw new ChartRejected("文档事实必须带报告号");
        }
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
