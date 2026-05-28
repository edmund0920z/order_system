package com.oms.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oms.model.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Integer>{
	//-----------員工管理-註冊員工-----------
	
		//下面 Show AOT-generate Implementation,Query,etc...，是 Spring Data JPA 的 Repository魔法
		boolean existsByAccount(String Account);
	
	
	//-----------員工管理-登入驗證(empLgn)-----------
	
		//根據帳號查詢員工
		Optional<Employee> findByAccount(String account);
}
