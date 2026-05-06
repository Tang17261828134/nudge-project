package com.nudge.backend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@MapperScan("com.nudge.backend.module.*.mapper")
@EnableAsync
public class NudgeBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(NudgeBackendApplication.class, args);
    }
}
