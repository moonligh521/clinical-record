package com.moonligh.clinicalrecord.domain;

public record FactInput(
        String factType,
        String statement,
        String author,
        String basis,
        String code,
        String displayName,
        String replacesFactId) {
}
