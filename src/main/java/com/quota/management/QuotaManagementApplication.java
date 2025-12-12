package com.quota.management;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.quota.management.mapper")
@EnableAsync
@EnableScheduling
public class QuotaManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuotaManagementApplication.class, args);
    }

}