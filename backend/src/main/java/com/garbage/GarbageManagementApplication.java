package com.garbage;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.garbage.mapper")
public class GarbageManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(GarbageManagementApplication.class, args);
    }

}
