package com.oms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.oms.model.OrderDetail;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Integer>{
	//基本的 CRUD 已經內建，不需要寫程式碼
	
	
	//使用JPQL語法:o.order.orderId 代表透過 OrderDetail 內的 order 物件，再去比對它的orderId
	@Query("SELECT o FROM OrderDetail o WHERE o.order.orderId=:orderId")
	List<OrderDetail> findByOrderOrderId(@Param("orderId") Integer orderId);
}
