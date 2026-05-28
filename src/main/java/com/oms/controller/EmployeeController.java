package com.oms.controller;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.oms.dto.OrderDetailDTO;
import com.oms.model.Employee;
import com.oms.repository.EmployeeRepository;
import com.oms.service.EmployeeService;
import com.oms.service.OrderService;

import jakarta.servlet.http.HttpSession;

@Controller
//定義api的url的位址：http://localhost:8080/api/v1/admin，設計成版本控制
@RequestMapping(path="/api/v1/admin") 
@CrossOrigin(origins="*") //允許跨域請求(如果Vue是分開部署)
public class EmployeeController {
	//定義 Logger 物件
	private static final Logger log= LoggerFactory.getLogger(EmployeeController.class);
	
	//-----------員工管理-查看會員所有明細-----------
	
	@Autowired
	private OrderService orderService;
	
	//-----------員工管理-註冊員工-----------
	
	@Autowired
	private EmployeeRepository employeeRepository;
	
	@Autowired
	private EmployeeService employeeService;
	
	//顯示員工註冊頁面 
	@RequestMapping(path="/empReg", method= {RequestMethod.GET})
	public String empReg() {
		return "empReg";
	}
	
	//員工註冊處理 (名稱改為 doEmpReg)
	@RequestMapping(path="/doEmpReg", method= {RequestMethod.POST})
	public String empReg(@ModelAttribute Employee employee, Model model) { 
			//記錄註冊資訊
			log.info("收到註冊請求，帳號:{}, 姓名:{}", employee.getAccount(), employee.getName());
			
			//後端攔截:檢查空值
			if(employee.getAccount() == null || employee.getAccount().isEmpty()||
			   employee.getPassword() == null || employee.getPassword().isEmpty()||
			   employee.getName() == null || employee.getName().isEmpty()) {
				
				log.warn("註冊失敗，欄位含有空值!");//使用 warn 等級記錄異常輸入
				model.addAttribute("msg", "提醒:欄位不能空白!");
				return "empReg"; //返回 register.html，下方會顯示提醒
			}
			
			try {
				employeeService.empReg(employee);
				log.info("用戶{}註冊成功，導向換入頁面", employee.getAccount());//記錄成功路徑
				model.addAttribute("msg", "註冊成功，請登入!");
				return"empLgn";
				
			}catch(Exception ex) {
				log.error("註冊過程發生系統錯誤: ", ex);//如果存檔失敗(例如：帳號重複)，記錄錯誤原因
				model.addAttribute("msg", "註冊失敗，帳號已存在!");
				return "empReg";
			}
		}
	
	//-----------員工管理-員工登入-----------
	
	//顯示員工登入頁面 
	@RequestMapping(path="/empLgn", method= {RequestMethod.GET})
	public String empLgnPage() {
		return "empLgn";
	}
	
	//員工登入處理 (名稱改為 doEmpLgn)
		@RequestMapping(path="/doEmpLgn", method= {RequestMethod.POST})
		public String empLgn(@ModelAttribute Employee employee, Model model, HttpSession session) {
			//檢查未填資料
			if(employee.getAccount() == null || employee.getAccount().isEmpty() ||
			   employee.getPassword() == null || employee.getPassword().isEmpty()) {
				
				model.addAttribute("msg", "請輸入帳號與密碼!");
				return "empLgn";
			}
			
			//驗證
			String result = employeeService.empLgn(employee.getAccount(), employee.getPassword());
			log.info("【排查登入】網頁傳入帳號：{}，Service回傳結果：{}", employee.getAccount(), result);
			//建議改用.contains
			if(result != null && result.contains("登入成功!")) {
				//登入成功後，去資料庫撈出完整的 employee 資訊並存入 session
				//假設 你的employeeService.findByAccount 能拿到完整的 Employee 物件
				Optional<Employee> empLgnUserOpt = employeeRepository.findByAccount(employee.getAccount());
				if (empLgnUserOpt.isPresent()) {
					session.setAttribute("empLgnUser", empLgnUserOpt.get());
				}
				return "redirect:/api/v1/admin/dashboard"; //重導向到首頁(員工中心)
			}else {
				//登入失敗，把錯誤訊息傳回頁面顯示
				model.addAttribute("msg", result);
				return "empLgn";//回到登入頁面
			}
		}
		//-----------員工管理-員工中心-----------
		
		@RequestMapping(path="/dashboard", method= {RequestMethod.GET})
		public String dashboardPage(HttpSession session, Model model) {
			log.info("員工成功進入首頁控制器!");
			
			//從 Session 中取出登入時存入的完整 Employee 物件
			Employee currentEmployee =(Employee) session.getAttribute("empLgnUser");
			
			//安全防護：如果使用者沒登入就直接打網址進來，就把他踢回登入頁面
			if (currentEmployee == null) {
				return "redirect:/api/v1/admin/empLgn";
			}
			
			//核心關鍵：把乾淨的 Employee 實體傳給前端 (不要傳 Optional 盒子)
			model.addAttribute("employee", currentEmployee);
			
			return "dashboard";
		}
		//-----------員工管理-員工登出-----------
		
		@RequestMapping(path="/empLogout", method= {RequestMethod.POST})
		@ResponseBody
		public ResponseEntity<String>empLogout(HttpSession session){
			//檢查目前 Session 裡有沒有登入的人
			if(session.getAttribute("empLgnUser")!=null) {
				//直接清空並銷毀該會員的 Session
				session.invalidate();
				return ResponseEntity.ok("登出成功，Session已清除!");
			}
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("您目前並未登入!");
		}
		
		//-----------員工管理-查看會員所有明細-----------
		
		@RequestMapping(path="/details_list", method= {RequestMethod.GET})
		public String showDetailsPage(HttpSession session, Model model) {
			log.info("員工成功進入會員所有明細表!");
			
			//從 Session 中取出登入時存入的完整 Employee 物件
			Employee currentEmployee =(Employee) session.getAttribute("empLgnUser");
			
			//安全防護：如果使用者沒登入就直接打網址進來，就把他踢回登入頁面
			if (currentEmployee == null) {
				return "redirect:/api/v1/admin/empLgn";
			}
			
			//核心關鍵：把乾淨的 Employee 實體傳給前端 (不要傳 Optional 盒子)
			model.addAttribute("employee", currentEmployee);

			return "details_list";
		}
		
		@RequestMapping(path="/details_data", method= {RequestMethod.GET})
		@ResponseBody
		public List<OrderDetailDTO> getAllOrderDetails(HttpSession session, Model model,jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException{
			log.info("員工成功進入會員所有明細表!");
			
			//從 Session 中取出登入時存入的完整 Employee 物件
			Employee currentEmployee =(Employee) session.getAttribute("empLgnUser");
			
			//安全防護：如果使用者沒登入就直接打網址進來，就把他踢回登入頁面
			if (currentEmployee == null) {
				// 直接使用 response 物件強制重導向，然後回傳 null 中斷
		        response.sendRedirect(session.getServletContext().getContextPath() + "/api/v1/admin/empLgn");
		        return null;
			}
			
			// 核心關鍵：把乾淨的 Employee 實體傳給前端（不要傳 Optional 盒子）
		    model.addAttribute("employee", currentEmployee);		

			List<OrderDetailDTO> details = orderService.findAllOrderDetails();
			return orderService.findAllOrderDetails();
		}
	
}
