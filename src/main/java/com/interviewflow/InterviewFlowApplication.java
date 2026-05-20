package com.interviewflow;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@MapperScan("com.interviewflow.mapper")
@EnableAsync
public class InterviewFlowApplication {
    public static void main(String[] args) {
        SpringApplication.run(InterviewFlowApplication.class, args);
    }
}
