package com.moonligh.clinicalrecord.domain;

import java.util.List;

public interface ChartStore {

    ChartSnapshot findCommand(String commandId);

    ChartSnapshot append(String commandId, String patientId, List<StoredFact> facts);

    ChartSnapshot snapshot(String patientId);
}
