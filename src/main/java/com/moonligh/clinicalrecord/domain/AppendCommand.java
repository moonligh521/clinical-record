package com.moonligh.clinicalrecord.domain;

import java.util.List;

public record AppendCommand(String commandId, String patientId, List<FactInput> facts) {
}
