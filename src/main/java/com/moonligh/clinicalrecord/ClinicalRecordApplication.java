package com.moonligh.clinicalrecord;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan(basePackages = "com.moonligh.clinicalrecord", annotationClass = org.apache.ibatis.annotations.Mapper.class)
@SpringBootApplication
public class ClinicalRecordApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClinicalRecordApplication.class, args);
    }
}
