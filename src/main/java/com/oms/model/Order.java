package com.oms.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity //告訴系統：這是一個資料表實體
@Table(name="orders") //對應 SQL Server 中orders的資料表
public class Order {
	
	@Id //標記主鍵(Primary Key)
	@GeneratedValue(strategy=GenerationType.IDENTITY) //設定ID自動遞增
	@Column(name="orderid")
	private Integer orderId;
	
	@ManyToOne //在JPA中，會使用 @ManyToOne 來表達「多對一」的關係 (Many-to-One)
	@JoinColumn(name="customer_id") //對應資料庫外鍵欄位(Foreign Key)
	private Customer customer; //一個會員可以有多張訂單
	
	@Column(name="totalPrice")
	private BigDecimal totalPrice;
	
	@Column(name="orderDate", updatable=false)
	private LocalDateTime orderDate;
	
	@Column(name="status")
	private String status;
	
	@PrePersist //加上這個 JPA 監聽註解，讓它在資料 「第一次存入」 前自動執行
	protected void onCreate() {
		orderDate = LocalDateTime.now();
	}

	
	//getter and setter
	public Integer getOrderId() {
		return orderId;
	}

	public void setOrderId(Integer orderId) {
		this.orderId = orderId;
	}

	public Customer getCustomer() {
		return customer;
	}

	public void setCustomer(Customer customer) {
		this.customer = customer;
	}

	public BigDecimal getTotalPrice() {
		return totalPrice;
	}

	public void setTotalPrice(BigDecimal totalPrice) {
		this.totalPrice = totalPrice;
	}

	public LocalDateTime getOrderDate() {
		return orderDate;
	}

	public void setOrderDate(LocalDateTime orderDate) {
		this.orderDate = orderDate;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}
	
}

