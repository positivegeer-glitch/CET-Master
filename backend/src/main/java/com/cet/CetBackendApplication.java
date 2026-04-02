package com.cet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.mybatis.spring.annotation.MapperScan("com.cet.mapper")
public class CetBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(CetBackendApplication.class, args);
    }
}
