package com.oms.myweb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
//加上掃描設定，從最上層開始掃描
@ComponentScan(basePackages={"com.oms.controller","com.oms.model","com.oms.myweb","com.oms.repository","com.oms.service","com.oms.dto"})
@EntityScan(basePackages="com.oms.model") //確保 JPA 找得到實體類別
@EnableJpaRepositories(basePackages="com.oms.repository") //確保找得到倉庫
public class OrderSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrderSystemApplication.class, args);
		
	}
	
	//-----------會員管理-密碼加密-----------
	@Bean
	public BCryptPasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
		
	}

}
