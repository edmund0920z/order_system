package com.oms.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.oms.model.Employee;
import com.oms.model.Product;
import com.oms.service.ProductService;

import jakarta.servlet.http.HttpSession;

@Controller
//網址為 http://localhost:8080/api/v1/product
@RequestMapping(path="/api/v1/product") 
@CrossOrigin(origins="*")
public class ProductController {
	//	定義 Logger 物件
	private static final Logger log =LoggerFactory.getLogger(ProductController.class);
	
	@Autowired //實現 依賴注入 (Dependency Injection,DI)
	private ProductService productService;
	
	//顯示產品頁面
	@RequestMapping(path="/list", method= {RequestMethod.GET})
	public String listProduct(HttpSession session, Model model) {
		//安全防護:從Session取出目前登入的員工(empLgnUser)
		Employee currentEmployee =(Employee) session.getAttribute("empLgnUser");
		
		//如果沒有登入，就直接踢回員工登入頁面
		if(currentEmployee == null) {
			return "redirect:/api/v1/admin/empLgn";
		}
		
		log.info("進入產品管理頁面!");
		
		//從 Service 拿出所有產品
		List<Product> productList =productService.getAllProduct();
		//把資料塞進 Model 傳給前端
		model.addAttribute("product", productList);
		
		//將乾淨的員工物件也傳給前端
		model.addAttribute("employee", currentEmployee);
		
		//傳回 product_list.html
		return "product_list";
	}
	
	//---------新增---------
	
	//顯示新增產品的頁面
	@RequestMapping(path="/addPage", method= {RequestMethod.GET})
	public String showAddPage(HttpSession session, Model model) {
		
		//安全防護
		Employee currentEmployee = (Employee) session.getAttribute("empLgnUser");
        if (currentEmployee == null) {
            return "redirect:/api/v1/admin/empLgn";
        }
        
		//傳送一個空的 Product 物件給前端綁定欄位
		model.addAttribute("product", new Product());
		return "product_add";
	}
	//處理新增產品的POST請求
	@RequestMapping(path="/save", method= {RequestMethod.POST})
	public String saveProduct(@ModelAttribute("product") Product product, HttpSession session, Model model) {
		
		//安全防護
		Employee currentEmployee = (Employee) session.getAttribute("empLgnUser");
		if (currentEmployee == null) {
		    return "redirect:/api/v1/admin/empLgn";
		}
		
		log.info("收到新增產品請求:{}", product.getProductName());
		productService.saveProduct(product);
		return "redirect:/api/v1/product/list";//存完後跳轉回列表頁
	}
	
	//---------修改---------
	
	//顯示修改頁面
	@RequestMapping(path="/editPage/{id}")
	public String showEditPage(@PathVariable("id") Integer id, HttpSession session, Model model) {
		//安全防護
		Employee currentEmployee = (Employee) session.getAttribute("empLgnUser");
		if (currentEmployee == null) {
		    return "redirect:/api/v1/admin/empLgn";
		        }
		
		log.info("進入修改頁面，目標 ID:{}", id);
		//找出舊資料
		Product product =productService.getProductById(id);
		model.addAttribute("product", product);
		return "product_edit";//指向修改頁面
	}
	
	
	//---------刪除---------
	@RequestMapping(path="/delete/{id}", method= {RequestMethod.GET})
	public String deleteProduct(@PathVariable("id") Integer id) {
		log.warn("準備刪除產品，ID: {}", id);
		productService.deleteProduct(id);
		return "redirect:/api/v1/product/list";
	}
	
	//---------訂單購能---------
	
	//新增一個專門回傳 JSON 的接口
	@RequestMapping(path="/data")
	@ResponseBody //關鍵：這會告訴Spring 回傳 JSON 資料而非網頁
	public List<Product> getProductData(){
		return productService.getAllProduct();
	}
}
