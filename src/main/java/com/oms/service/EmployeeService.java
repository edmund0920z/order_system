package com.oms.service;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.oms.model.Customer;
import com.oms.model.Employee;
import com.oms.repository.EmployeeRepository;



@Service //標註為 業務邏輯層，可將業務邏輯層的程式碼撰寫在這裡
public class EmployeeService {
	//定義 Logger 物件
		private static final Logger log= LoggerFactory.getLogger(EmployeeService.class);
		
		//-----------員工管理-密碼加密-----------
		
		@Autowired	
		private BCryptPasswordEncoder passwordEncoder;
		
		//-----------員工管理-註冊員工-----------
		
		@Autowired //實現 依賴注入 (Dependency Injection,DI)
		private EmployeeRepository employeeRepository;
		
		//員工註冊處理：資料會透過 JPA 自動同步到 MSSQL
		public void empReg(Employee employee) {
			log.info("準備進行資料加密與存檔:{}",employee.getAccount());
			
			//加密密碼後存檔
			String encodedPassword = passwordEncoder.encode(employee.getPassword());
			employee.setPassword(encodedPassword);
			
			employeeRepository.save(employee);
			log.info("資料庫寫入完成，用戶{}已建立", employee.getAccount());
		}
		
		//-----------員工管理-員工登入-----------
		
		//處理登入：區分錯誤狀態
		public String empLgn(String account,String password) {
			
			log.info("嘗試登入用戶: {}",password);//使用{}佔位符，效能更好
			
			Optional<Employee> empUserOpt = employeeRepository.findByAccount(account);
			
			if(empUserOpt.isEmpty()) {
				log.warn("登入失敗： 用戶帳號{}不存在", account);
				return "此帳號未註冊!";
			}
			Employee empUser=empUserOpt.get();
			
			boolean isMatch=passwordEncoder.matches(password, empUser.getPassword());
			System.out.println("比對結果: "+isMatch);
			
			log.info("密碼比對結果:{}", isMatch);
			
			if(isMatch) {
				return "登入成功!";
			}else{
				log.warn("登入失敗: 用戶{}密碼輸入錯誤", account);
				return "密碼錯誤!";
			}
	}			
		
}
