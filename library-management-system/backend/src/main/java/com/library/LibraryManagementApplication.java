package com.library;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

/**
 * 高校图书馆借阅管理系统主启动类
 * 
 * @author Library Management System
 * @version 1.0.0
 * @since 2025-01-15
 */
@SpringBootApplication
@MapperScan("com.library.mapper")
public class LibraryManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(LibraryManagementApplication.class, args);
        System.out.println("=================================");
        System.out.println("高校图书馆借阅管理系统启动成功！");
        System.out.println("访问地址：http://localhost:8080");
        System.out.println("=================================");
    }
}
