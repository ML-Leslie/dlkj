package com.dlkj.dlkongjian;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
@MapperScan("com.dlkj.dlkongjian.mapper")
public class DlkongjianApplication {

	public static void main(String[] args) {
		SpringApplication.run(DlkongjianApplication.class, args);
	}

}
