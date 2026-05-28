package com.oms.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.oms.model.Customer;

@Repository //專門負責與資料庫進行互動的類別
public interface CustomerRepository extends JpaRepository<Customer,Integer>{
	
	//-----------會員管理-註冊會員-----------
	
	//下面 Show AOT-generate Implementation,Query,etc...，是 Spring Data JPA 的 Repository魔法
	boolean existsByUserName(String userName);
	
	
	//-----------會員管理-登入驗證(Login)-----------
	
	//根據帳號查詢會員
	Optional<Customer>findByUserName(String userName);

}


