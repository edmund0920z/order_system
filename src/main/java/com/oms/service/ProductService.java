package com.oms.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.oms.model.Product;
import com.oms.repository.ProductRepository;

@Service
public class ProductService {
	//定義 Logger 物件
	private static final Logger log =LoggerFactory.getLogger(ProductService.class);
	
	@Autowired //實現 依賴注入 (Dependency Injection,DI)
	private ProductRepository productRepository;
	
	//查詢所有產品
	public List<Product> getAllProduct(){
		log.info("正在獲取所有產品列表");
		return productRepository.findAll();
	}
	
	//新增或更新產品
	public void saveProduct(Product product) {
		log.info("正在存入產品:{}", product.getProductName());
		productRepository.save(product);
	}
	
	//刪除產品
	public void deleteProduct(Integer id) {
		log.warn("正在刪除產品ID:{}",id);
		productRepository.deleteById(id);
	}
	
	//查詢單筆
	public Product getProductById(Integer id) {
		return productRepository.findById(id).orElse(null);
	}
	
}
