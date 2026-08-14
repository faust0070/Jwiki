package com.jwiki;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.jwiki.mapper")
public class JwikiApplication {
    public static void main(String[] args) {
        SpringApplication.run(JwikiApplication.class, args);
    }
}
