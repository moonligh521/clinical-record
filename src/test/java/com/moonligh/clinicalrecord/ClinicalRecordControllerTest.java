package com.moonligh.clinicalrecord;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import com.moonligh.clinicalrecord.domain.AppendCommand;
import com.moonligh.clinicalrecord.domain.ChartSnapshot;
import com.moonligh.clinicalrecord.domain.FactInput;
import com.moonligh.clinicalrecord.service.ClinicalRecordService;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ClinicalRecordControllerTest {

    @Autowired
    private ClinicalRecordService records;

    @LocalServerPort
    private int port;

    @Test
    void appendThenReadSnapshot() {
        records.append(new AppendCommand(
                "cmd-api-1",
                "pat-api",
                java.util.List.of(new FactInput(
                        "DIAGNOSIS", "PRESENT", "PATIENT", null, "OBESITY", "肥胖", null))));

        ChartSnapshot snapshot = records.snapshot("pat-api");

        assertTrue(snapshot.available());
        assertEquals("OBESITY", snapshot.diagnoses().getFirst().code());
    }

    @Test
    void httpUsesPlatformResult() {
        RestClient client = RestClient.builder().baseUrl("http://127.0.0.1:" + port).build();
        String accepted = client.post()
                .uri("/internal/facts")
                .header("X-Internal-Token", "consult-internal")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"commandId":"cmd-api-2","patientId":"pat-api-2","facts":[{"factType":"DIAGNOSIS","statement":"PRESENT","author":"PATIENT","code":"OBESITY","displayName":"肥胖"}]}
                        """)
                .retrieve()
                .body(String.class);
        assertTrue(accepted.contains("\"code\":200"));
        assertTrue(accepted.contains("\"code\":\"OBESITY\""));

        String rejected = client.post()
                .uri("/internal/facts")
                .header("X-Internal-Token", "consult-internal")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"commandId":"cmd-api-3","patientId":"pat-api-3","facts":[{"factType":"DIAGNOSIS","statement":"PRESENT","author":"DOCTOR","code":"OBESITY","displayName":"肥胖"}]}
                        """)
                .retrieve()
                .body(String.class);
        assertTrue(rejected.contains("\"code\":3101"));
    }
}
