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
@Table(name="employee") //對應 SQL Server 中customers的資料表
public class Employee {
	@Id //標記主鍵(Primary Key)
	@GeneratedValue(strategy=GenerationType.IDENTITY) //設定ID自動遞增
	@Column(name="empid")
	private Integer empId; 
	
	@Column(name="account", nullable=false, unique=true)//name是對應資料庫的欄位;nullable=false，不能是空值;unique=true，是不能重複
	private String account;
	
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
	
	
	//getter & setter
	public Integer getEmpId() {
		return empId;
	}

	public void setEmpId(Integer empId) {
		this.empId = empId;
	}

	public String getAccount() {
		return account;
	}

	public void setAccount(String account) {
		this.account = account;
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
