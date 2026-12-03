package com.onlineexam;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 在线考试系统 - 启动类
 * @MapperScan：扫描 mapper 包下的所有 Mapper 接口，自动注册为 Bean
 */
@SpringBootApplication
@MapperScan("com.onlineexam.mapper")
public class OnlineExamApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlineExamApplication.class, args);
    }
}
