package com.oms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.oms.dto.OrderDetailDTO;
import com.oms.model.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order,Integer>{
	//基本的 CRUD 已經內建，不需要寫程式碼
	
	//-----------訂單查詢-----------
	
	//透過 Customer 物件內的 customerid 進行查詢，並按時間降序排列 (最新訂單在前)
	List<Order> findByCustomerCustomerIdOrderByOrderDateDesc(Integer customerId);
	
	@Query(value = "SELECT o.orderid, o.customer_id, o.total_price, o.order_date, o.status, " +
            "d.detailid, d.product_id, d.quantity, d.unit_price " +
            "FROM orders o JOIN order_details d ON o.orderid = d.order_id", 
    nativeQuery = true)
	List<Object[]> findAllOrderDetailsRaw();

}
