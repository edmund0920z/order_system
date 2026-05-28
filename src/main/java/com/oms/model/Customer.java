package com.oms.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity //告訴系統：這是一個資料表實體
@Table(name="customers") //對應 SQL Server 中customers的資料表
public class Customer {
	
	//-----------會員管理-註冊會員-----------
	
	@Id //標記主鍵(Primary Key)
	@GeneratedValue(strategy=GenerationType.IDENTITY) //設定ID自動遞增
	@Column(name="customerid")
	private Integer customerId; 
	
	@Column(name="username", nullable=false, unique=true)//name是對應資料庫的欄位;nullable=false，不能是空值;unique=true，是不能重複
	private String userName;
	
	@Column(name="password", nullable=false)
	private String password;
	
	@Column(name="name", nullable=false)
	private String name;
	
	@Column(name="email")
	private String email;
	
	@Column(name="phone")
	private String phone;
	
	@Column(name="created_at", updatable=false)//updatable=false，之後更新JPA會略過(維持原值)
	private LocalDateTime createdAt;
	
	//這個方法會在存檔前自動抓取現在時間
	@PrePersist //加上這個 JPA 監聽註解，讓它在資料 「第一次存入」 前自動執行
	protected void onCreate() {
		this.createdAt = LocalDateTime.now();
	}

	
	//getter and setter
	public Integer getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Integer customerId) {
		this.customerId = customerId;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

}
