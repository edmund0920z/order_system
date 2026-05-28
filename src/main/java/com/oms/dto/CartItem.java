package com.oms.dto;

//CartItem 不是 Spring Boot 內建的東西，它是一個「虛擬的容器」
//(通常稱為 DTO，Data Transfer Object)，
//用來暫時存放使用者從前端傳過來「想買哪些東西、買多少」的資料。
public class CartItem {
	private Integer productId;
	private Integer quantity;
	
	//getter and setter
	public Integer getProductId() {
		return productId;
	}
	public void setProductId(Integer productId) {
		this.productId = productId;
	}
	public Integer getQuantity() {
		return quantity;
	}
	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}
	
}
