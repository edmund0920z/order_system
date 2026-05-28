package com.oms.dto;

import java.util.List;

public class OrderRequest {
	
	//分離DTO，使用DTO 來封裝前端請求，避免直接爆露資料庫Entity，增加系統安全與彈性。
	private List<CartItem> cartItem;

	public List<CartItem> getCartItem() {
		return cartItem;
	}

	public void setCartItem(List<CartItem> cartItem) {
		this.cartItem = cartItem;
	}
	
}
