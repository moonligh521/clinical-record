package com.moonligh.clinicalrecord.infrastructure.persistence;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.moonligh.clinicalrecord.domain.StoredFact;

@Mapper
public interface ClinicalChartMapper {

    Long selectVersionByCommand(@Param("commandId") String commandId);

    String selectPatientByCommand(@Param("commandId") String commandId);

    Long selectVersion(@Param("patientId") String patientId);

    int insertPatient(@Param("patientId") String patientId);

    int insertFact(StoredFact fact);

    int updateVersion(@Param("patientId") String patientId, @Param("snapshotVersion") long snapshotVersion);

    int insertCommand(@Param("commandId") String commandId, @Param("patientId") String patientId,
            @Param("snapshotVersion") long snapshotVersion);

    List<StoredFact> selectFacts(@Param("patientId") String patientId);
}
