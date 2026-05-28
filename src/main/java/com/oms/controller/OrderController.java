package com.oms.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.oms.dto.OrderRequest;
import com.oms.model.Customer;
import com.oms.model.Order;
import com.oms.model.OrderDetail;
import com.oms.model.Product;
import com.oms.myweb.OrderSystemApplication;
import com.oms.service.OrderService;
import com.oms.service.ProductService;

import jakarta.servlet.http.HttpSession;

@Controller
//網址為 http://localhost:8080/api/v1/order
@RequestMapping(path="/api/v1/order")
@CrossOrigin(origins="*") //允許 Vue 跨域存取
public class OrderController {
	private final OrderSystemApplication orderSystemApplication;

	//定義 Logger 物件
	private static final Logger log =LoggerFactory.getLogger(OrderController.class);
	
	@Autowired
	private OrderService orderService;
	
	@Autowired
	private ProductService productService;

	OrderController(OrderSystemApplication orderSystemApplication) {
		this.orderSystemApplication = orderSystemApplication;
	}
	
	//顯示訂單頁面
	@RequestMapping(path="/create", method= {RequestMethod.GET})
	public String create(HttpSession session, Model model) { //注入HttpSession
		//安全防護:檢查是否有登入會員
		Customer currentCustomer =(Customer)session.getAttribute("loginUser");
		if(currentCustomer == null) {
			//如果沒登入，強制導向登入頁面
			return "redirect:/api/v1/customer/login";
		}
		//從資料庫撈出所有商品，並塞入Model 給 Thymeleaf
		List<Product> products=productService.getAllProduct();
		
		System.out.println("=====後端檢查=====");
		System.out.println("從資料庫撈出的商品數量為: " + (products != null ?products.size() :"null"));
		System.out.println("===============");
		
		model.addAttribute("products", products);	
		return "order";
	}
	
	//處理訂單
	@RequestMapping(path="/createPage", method= {RequestMethod.POST})
	public ResponseEntity<String> createOrder(@RequestBody OrderRequest request, HttpSession session){
		try {
			//從Session獲取當前登入的會員
			Customer currentCustomer =(Customer) session.getAttribute("loginUser");
			if(currentCustomer == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("請先登入會員!");
			}
			orderService.createOrder(currentCustomer, request.getCartItem());
			return ResponseEntity.ok("訂單建立成功!");
		}catch(Exception ex) {
			log.error("訂單建立失敗:{}", ex.getMessage());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
		}
	}		
	
	//-----------訂單查詢-----------
	
	//顯示查詢頁面
	@RequestMapping(path="/history", method= {RequestMethod.GET})
	public String historyPage(HttpSession session) { //注入 HttpSession
		//安全防護:檢查是否有登入會員
		Customer currentCustomer =(Customer) session.getAttribute("loginUser");
		if(currentCustomer == null) {
			//如果沒有登入，強制導回登入頁面
			return "redirect:/api/v1/customer/login";
		}
		return "order_history";
	}
	
	//負責提供資料
	//用 HttpSession 確保只能查到自己的訂單 
	@RequestMapping(path="/order_history", method= {RequestMethod.GET})
	@ResponseBody //確保傳回的是 JSON 資料而非頁面
	public ResponseEntity<?>getOrderHistory(HttpSession session){	
		//從Session 拿目前登入的會員
		Customer currentCustomer =(Customer) session.getAttribute("loginUser");
		
		//安全檢查:如果沒登入，回傳401錯誤
		if(currentCustomer == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("請先登入會員!");
		}
		List<Order> history =orderService.getOrderHistory(currentCustomer.getCustomerId());
		return ResponseEntity.ok(history);
	}
	
	//負責提供單一訂單的商品明細資料表
	@RequestMapping(path="/order_detail/{orderId}", method= {RequestMethod.GET})
	@ResponseBody
	public List<OrderDetail> getOrderDetail(@PathVariable Integer orderId){
		//呼叫我們剛剛在 Service 寫好的方法
		return orderService.getOrderDetail(orderId);
	}
	
	//刪除/取消訂單 API
	@RequestMapping(path="/order_delete/{orderId}", method= {RequestMethod.DELETE})
	public ResponseEntity<String> deleteOrder(@PathVariable Integer orderId, HttpSession session){
		try {
			Customer currentCustomer =(Customer) session.getAttribute("loginUser");
			if(currentCustomer == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("請先登入會員!");
			}
			//呼叫 Service 執行安全刪除
			orderService.deleteOrder(orderId, currentCustomer.getCustomerId());
			return ResponseEntity.ok("訂單已成功取消/刪除!");
		}catch(Exception ex) {
			log.error("刪除訂單失敗:{}", ex.getMessage());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
		}
	}
	
	
}