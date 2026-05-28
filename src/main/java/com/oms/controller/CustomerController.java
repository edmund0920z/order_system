package com.oms.controller;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.oms.model.Customer;
import com.oms.repository.CustomerRepository;
import com.oms.service.CustomerService;

import jakarta.servlet.http.HttpSession;

@Controller //注意：這裡不要用@RestController
//定義api的url的位址：http://localhost:8080/api/v1/customer，設計成版本控制
@RequestMapping(path="/api/v1/customer") 
public class CustomerController {
	//定義 Logger 物件
	private static final Logger log= LoggerFactory.getLogger(CustomerController.class);
	
	//-----------會員管理-註冊會員-----------
	
	@Autowired //實現 依賴注入 (Dependency Injection,DI)
	private CustomerService  customerService;
	
	@Autowired
	private CustomerRepository customerRepository;
	
	//顯示會員註冊頁面 
	@RequestMapping(path="/register", method= {RequestMethod.GET})
	public String register() {
		return "register";
	}
	
	//會員註冊處理 (名稱改為 doRegister)
	@RequestMapping(path="/doRegister", method= {RequestMethod.POST})
	public String register(@ModelAttribute Customer customer, Model model) { 
		//記錄註冊資訊
		log.info("收到註冊請求，帳號:{}, 姓名:{}", customer.getUserName(), customer.getName());
		
		//後端攔截:檢查空值
		if(customer.getUserName() == null || customer.getUserName().isEmpty()||
		   customer.getPassword() == null || customer.getPassword().isEmpty()||
		   customer.getName() == null || customer.getName().isEmpty()) {
			
			log.warn("註冊失敗，欄位含有空值!");//使用 warn 等級記錄異常輸入
			model.addAttribute("msg", "提醒:欄位不能空白!");
			return "register"; //返回 register.html，下方會顯示提醒
		}
		
		try {
			customerService.register(customer);
			log.info("用戶{}註冊成功，導向換入頁面", customer.getUserName());//記錄成功路徑
			model.addAttribute("msg", "註冊成功，請登入!");
			return"login";
		}catch(Exception ex) {
			log.error("註冊過程發生系統錯誤: ", ex);//如果存檔失敗(例如：帳號重複)，記錄錯誤原因
			model.addAttribute("msg", "註冊失敗，帳號已存在!");
			return "register";
		}
	}
	
	//-----------會員管理-會員登入-----------
	
	//顯示會員登入頁面 
	@RequestMapping(path="/login", method= {RequestMethod.GET})
	public String loginPage() {
		return "login";
	}
	
	//會員登入處理 (名稱改為 doLogin)
	@RequestMapping(path="/doLogin", method= {RequestMethod.POST})
	public String login(@ModelAttribute Customer customer, Model model, HttpSession session) {
		//檢查未填資料
		if(customer.getUserName() == null || customer.getUserName().isEmpty() ||
		   customer.getPassword() == null || customer.getPassword().isEmpty()) {
			
			model.addAttribute("msg", "請輸入帳號與密碼!");
			return "login";
		}
		
		//驗證
		String result = customerService.login(customer.getUserName(), customer.getPassword());
		//建議改用.contains
		if(result != null && result.contains("登入成功!")) {
			//登入成功後，去資料庫撈出完整的 customer 資訊並存入 session
			//假設 你的customerService.findByUserName 能拿到完整的 Customer 物件
			Optional<Customer> loginUserOpt = customerRepository.findByUserName(customer.getUserName());
			if (loginUserOpt.isPresent()) {
				session.setAttribute("loginUser", loginUserOpt.get());
			}
			return "redirect:/api/v1/customer/welcome"; //重導向到首頁(會員中心)
		}else {
			//登入失敗，把錯誤訊息傳回頁面顯示
			model.addAttribute("msg", result);
			return "login";//回到登入頁面
		}
	}
	
	//-----------會員管理-會員中心-----------
	
	@RequestMapping(path="/welcome", method= {RequestMethod.GET})
	public String welcomePage(HttpSession session, Model model) {
		log.info("使用者成功進入首頁控制器!");
		
		//從 Session 中取出登入時存入的完整 Customer 物件
		Customer currentCustomer =(Customer) session.getAttribute("loginUser");
		
		//安全防護：如果使用者沒登入就直接打網址進來，就把他踢回登入頁面
		if (currentCustomer == null) {
			return "redirect:/api/v1/customer/login";
		}
		
		//核心關鍵：把乾淨的 Customer 實體傳給前端 (不要傳 Optional 盒子)
		model.addAttribute("customer", currentCustomer);
		
		return "welcome";
	}
	
	//-----------會員管理-會員登出-----------
	@RequestMapping(path="/logout", method= {RequestMethod.POST})
	@ResponseBody
	public ResponseEntity<String>logout(HttpSession session){
		//檢查目前 Session 裡有沒有登入的人
		if(session.getAttribute("loginUser")!=null) {
			//直接清空並銷毀該會員的 Session
			session.invalidate();
			return ResponseEntity.ok("登出成功，Session已清除!");
		}
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("您目前並未登入!");
	}
}
