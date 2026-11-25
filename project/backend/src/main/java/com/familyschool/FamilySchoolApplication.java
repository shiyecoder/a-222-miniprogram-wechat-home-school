package com.familyschool;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 家校社高校学生管理系统启动类
 */
@SpringBootApplication
@MapperScan("com.familyschool.mapper")
public class FamilySchoolApplication {
    public static void main(String[] args) {
        SpringApplication.run(FamilySchoolApplication.class, args);
        System.out.println("========================================");
        System.out.println("  家校社高校学生管理系统启动成功！");
        System.out.println("  接口文档地址: http://localhost:8080/api/doc.html");
        System.out.println("========================================");
    }
}









