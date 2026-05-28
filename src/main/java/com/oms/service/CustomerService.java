package com.oms.service;

import java.util.Optional;

import org.hibernate.internal.build.AllowSysOut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.oms.model.Customer;
import com.oms.repository.CustomerRepository;

@Service //標註為 業務邏輯層，可將業務邏輯層的程式碼撰寫在這裡
public class CustomerService {
	
	//定義 Logger 物件
	private static final Logger log= LoggerFactory.getLogger(CustomerService.class);
	
	//-----------會員管理-密碼加密-----------
	
	@Autowired	
	private BCryptPasswordEncoder passwordEncoder;
	
	//-----------會員管理-註冊會員-----------
	
	@Autowired //實現 依賴注入 (Dependency Injection,DI)
	private CustomerRepository customerRepository;
	
	//會員註冊處理：資料會透過 JPA 自動同步到 MSSQL
	public void register(Customer customer) {
		log.info("準備進行資料加密與存檔:{}",customer.getUserName());
		
		//加密密碼後存檔
		String encodedPassword = passwordEncoder.encode(customer.getPassword());
		customer.setPassword(encodedPassword);
		
		customerRepository.save(customer);
		log.info("資料庫寫入完成，用戶{}已建立", customer.getUserName());
		
	}
	
	//-----------會員管理-會員登入-----------
	
	//處理登入：區分錯誤狀態
	public String login(String userName,String password) {
		
		log.info("嘗試登入用戶: {}",password);//使用{}佔位符，效能更好
		
		Optional<Customer> userOpt = customerRepository.findByUserName(userName);
		
		if(userOpt.isEmpty()) {
			log.warn("登入失敗： 用戶帳號{}不存在", userName);
			return "此帳號未註冊!";
		}
			
			Customer user=userOpt.get();
			
			boolean isMatch=passwordEncoder.matches(password, user.getPassword());
			System.out.println("比對結果: "+isMatch);
			
			log.info("密碼比對結果:{}", isMatch);
			
			if(isMatch) {
				return "登入成功!";
			}else{
				log.warn("登入失敗: 用戶{}密碼輸入錯誤", userName);
				return "密碼錯誤!";
			}
	}
}