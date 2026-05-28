package com.oms.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity //告訴系統：這是一個資料表實體
@Table(name="order_details") //對應 SQL Server 中order_details的資料表
public class OrderDetail {
	
	@Id //標記主鍵(Primary Key)
	@GeneratedValue(strategy=GenerationType.IDENTITY) //設定ID自動遞增
	@Column(name="detailid")
	private Integer detailId;
	
	//多個明細對應一個單訂主檔(Many-to-One)
	@ManyToOne //在JPA中，會使用 @ManyToOne 來表達「多對一」的關係 (Many-to-One)
	@JoinColumn(name="order_id") //對應資料庫外鍵欄位(Foreign Key)
	private Order order;
	
	//多個明細可能對應同一個產品(Many-to-One)
	@ManyToOne //在JPA中，會使用 @ManyToOne 來表達「多對一」的關係 (Many-to-One)
	@JoinColumn(name="product_id") //對應資料庫外鍵欄位(Foreign Key)
	private Product product;
	
	@Column(name="quantity")
	private Integer quantity;
	
	@Column(name="unit_price")
	private BigDecimal unitPrice;

	
	//getter and setter
	public Integer getDetailId() {
		return detailId;
	}

	public void setDetailId(Integer detailId) {
		this.detailId = detailId;
	}

	public Order getOrder() {
		return order;
	}

	public void setOrder(Order order) {
		this.order = order;
	}

	public Product getProduct() {
		return product;
	}

	public void setProduct(Product product) {
		this.product = product;
	}

	public Integer getQuantity() {
		return quantity;
	}

	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}

	public BigDecimal getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(BigDecimal unitPrice) {
		this.unitPrice = unitPrice;
	}
	
}
