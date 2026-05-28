package com.oms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.oms.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer>{
	//這裡暫時不需要寫任何程式碼，JPA 會幫你處理好一切
}
