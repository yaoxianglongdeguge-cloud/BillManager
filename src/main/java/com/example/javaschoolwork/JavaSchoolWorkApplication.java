package com.example.javaschoolwork;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.javaschoolwork.mapper")
public class JavaSchoolWorkApplication {

    public static void main(String[] args) {
        SpringApplication.run(JavaSchoolWorkApplication.class, args);
    }

}
