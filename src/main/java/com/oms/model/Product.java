package com.oms.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity //告訴系統：這是一個資料表實體
@Table(name="products") //對應 SQL Server 中products的資料表
public class Product {
	@Id //標記主鍵(Primary Key)
	@GeneratedValue(strategy=GenerationType.IDENTITY) //設定ID自動遞增
	@Column(name="productid")
	private Integer productId;
	
	@Column(name="productname")
	private String productName;
	
	@Column(name="price")
	private BigDecimal price;
	
	@Column(name="stock")
	private Integer stock;
	
	@Column(name="description")
	private String description;
	
	@Column(name="createdAt", updatable=false)
	private LocalDateTime createdAt;
	
	@PrePersist //加上這個 JPA 監聽註解，讓它在資料 「第一次存入」 前自動執行
	protected void onCreate() {
		createdAt = LocalDateTime.now();
	}

	
	//getter and setter
	public Integer getProductId() {
		return productId;
	}

	public void setProductId(Integer productId) {
		this.productId = productId;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public Integer getStock() {
		return stock;
	}

	public void setStock(Integer stock) {
		this.stock = stock;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

}


