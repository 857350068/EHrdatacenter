package com.hr.datacenter;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.hr.datacenter.mapper")
public class HrDataCenterApplication {
    public static void main(String[] args) {
        SpringApplication.run(HrDataCenterApplication.class, args);
        System.out.println("HR Data Center backend started on /api");
    }
}

