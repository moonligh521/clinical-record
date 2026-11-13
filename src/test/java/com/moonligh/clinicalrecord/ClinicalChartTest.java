package com.moonligh.clinicalrecord;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.Test;

import com.moonligh.clinicalrecord.domain.AppendCommand;
import com.moonligh.clinicalrecord.domain.ChartRejected;
import com.moonligh.clinicalrecord.domain.ChartSnapshot;
import com.moonligh.clinicalrecord.domain.ChartStore;
import com.moonligh.clinicalrecord.domain.ClinicalChart;
import com.moonligh.clinicalrecord.domain.FactInput;
import com.moonligh.clinicalrecord.domain.StoredFact;

class ClinicalChartTest {

    @Test
    void emptySnapshotIsNotAFailure() {
        ClinicalChart chart = new ClinicalChart(new MemoryStore());

        ChartSnapshot snapshot = chart.snapshot("pat-1");

        assertTrue(snapshot.available());
        assertEquals(0, snapshot.snapshotVersion());
        assertTrue(snapshot.diagnoses().isEmpty());
    }

    @Test
    void absentAllergyStaysDistinctFromNoRecord() {
        ClinicalChart chart = new ClinicalChart(new MemoryStore());

        chart.append(command("c1", "pat-1", fact("ALLERGY", "ABSENT", "PATIENT", null, "PENICILLIN", "青霉素")));

        ChartSnapshot snapshot = chart.snapshot("pat-1");
        assertEquals(1, snapshot.snapshotVersion());
        assertEquals("ABSENT", snapshot.allergies().getFirst().statement());
    }

    @Test
    void replacementRemovesThePreviousFact() {
        MemoryStore store = new MemoryStore();
        ClinicalChart chart = new ClinicalChart(store);
        ChartSnapshot first = chart.append(command("c1", "pat-1",
                fact("DIAGNOSIS", "PRESENT", "DOCTOR", "visit-1", "HYPERTENSION", "高血压")));
        String factId = first.diagnoses().getFirst().factId();

        ChartSnapshot second = chart.append(command("c2", "pat-1",
                new FactInput("DIAGNOSIS", "ABSENT", "DOCTOR", "visit-2", "HYPERTENSION", "高血压", factId)));

        assertEquals(2, second.snapshotVersion());
        assertEquals(1, second.diagnoses().size());
        assertEquals("ABSENT", second.diagnoses().getFirst().statement());
    }

    @Test
    void sameCommandDoesNotAppendTwice() {
        ClinicalChart chart = new ClinicalChart(new MemoryStore());
        AppendCommand command = command("c1", "pat-1",
                fact("DIAGNOSIS", "PRESENT", "PATIENT", null, "DIABETES", "糖尿病"));

        ChartSnapshot first = chart.append(command);
        ChartSnapshot second = chart.append(command);

        assertEquals(first.snapshotVersion(), second.snapshotVersion());
        assertEquals(1, chart.snapshot("pat-1").diagnoses().size());
    }

    @Test
    void doctorFactWithoutEncounterIsRejected() {
        ClinicalChart chart = new ClinicalChart(new MemoryStore());

        assertThrows(ChartRejected.class, () -> chart.append(command("c1", "pat-1",
                fact("DIAGNOSIS", "PRESENT", "DOCTOR", null, "DIABETES", "糖尿病"))));
    }

    private static AppendCommand command(String commandId, String patientId, FactInput fact) {
        return new AppendCommand(commandId, patientId, List.of(fact));
    }

    private static FactInput fact(String type, String statement, String author, String basis, String code, String name) {
        return new FactInput(type, statement, author, basis, code, name, null);
    }

    private static final class MemoryStore implements ChartStore {
        private final ConcurrentHashMap<String, ChartSnapshot> commands = new ConcurrentHashMap<>();
        private final ConcurrentHashMap<String, List<StoredFact>> facts = new ConcurrentHashMap<>();
        private final ConcurrentHashMap<String, Long> versions = new ConcurrentHashMap<>();

        @Override
        public ChartSnapshot findCommand(String commandId) {
            return commands.get(commandId);
        }

        @Override
        public synchronized ChartSnapshot append(String commandId, String patientId, List<StoredFact> incoming) {
            ChartSnapshot existing = commands.get(commandId);
            if (existing != null) {
                return existing;
            }
            List<StoredFact> all = new ArrayList<>(facts.getOrDefault(patientId, List.of()));
            all.addAll(incoming);
            long version = versions.getOrDefault(patientId, 0L) + 1;
            ChartSnapshot snapshot = ClinicalChart.project(patientId, version, all);
            facts.put(patientId, all);
            versions.put(patientId, version);
            commands.put(commandId, snapshot);
            return snapshot;
        }

        @Override
        public ChartSnapshot snapshot(String patientId) {
            return ClinicalChart.project(patientId, versions.getOrDefault(patientId, 0L),
                    facts.getOrDefault(patientId, List.of()));
        }
    }
}
