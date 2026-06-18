package com.campus.activity;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.campus.activity.mapper")
public class CampusActivityApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusActivityApplication.class, args);
        System.out.println("========================================");
        System.out.println("  校园活动发布与报名系统 - 启动成功！");
        System.out.println("  API地址: http://localhost:8080");
        System.out.println("  MySQL: root / 123456");
        System.out.println("========================================");
    }
}
