package com.moonligh.clinicalrecord.domain;

public record StoredFact(
        String factId,
        String patientId,
        String factType,
        String statement,
        String author,
        String basis,
        String code,
        String displayName,
        String replacesFactId,
        String commandId,
        Long seqNo) {
}
