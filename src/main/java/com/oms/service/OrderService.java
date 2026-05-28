package com.oms.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.oms.dto.CartItem;
import com.oms.dto.OrderDetailDTO;
import com.oms.model.Customer;
import com.oms.model.Order;
import com.oms.model.OrderDetail;
import com.oms.model.Product;
import com.oms.repository.OrderDetailRepository;
import com.oms.repository.OrderRepository;

@Service
public class OrderService {
	//定義 Logger 物件
	private static final Logger log =LoggerFactory.getLogger(OrderService.class);
	
	@Autowired
	private OrderRepository orderRepository;
	
	@Autowired
	private OrderDetailRepository orderDetailRepository;
	
	@Autowired
	private ProductService productService;
	

	//注入Spring 內建的 TransactionTemplate 來手動控制事務
	@Autowired
	private TransactionTemplate transactionTemplate;
	
	public void createOrder(Customer customer, List<CartItem> cartItems) {
		log.info("開始處理會員{}的新訂單", customer.getUserName());
		
		//使用tansacationTemplate 執行手動事務
		transactionTemplate.execute(status ->{
			try {
				
				//建立訂單駐檔並先前存取得 orderId
				Order order =new Order();
				order.setCustomer(customer);
				order.setStatus("已下單");
				BigDecimal totalOrderPrice =BigDecimal.ZERO; //用於累加總金額
				order =orderRepository.save(order);
				
				//處理訂單明細與庫存
				for(CartItem item:cartItems) {
					//取得商品並檢查是否存在
					Product product =productService.getProductById(item.getProductId());
					if(product == null) {
						throw new RuntimeException("找不到ID為: " + item.getProductId() +" 的商品!");
					}
					
					//檢查庫存
					int currentStock =product.getStock();
					int orderQuantity =item.getQuantity();
					if(currentStock < orderQuantity) {
						throw new RuntimeException("商品 [" + product.getProductName() +"] 庫存不足!");
					}
					
					//計算金額並累加
					BigDecimal unitPrice =product.getPrice();
					BigDecimal subTotal =unitPrice.multiply(new BigDecimal(orderQuantity));
					totalOrderPrice =totalOrderPrice.add(subTotal);
					
					//扣庫存並回寫資料庫
					product.setStock(currentStock - orderQuantity);
					productService.saveProduct(product); //這裡會更新商品列表
					
					//建立訂單明細
					OrderDetail detail =new OrderDetail();
					detail.setOrder(order);
					detail.setProduct(product);
					detail.setQuantity(orderQuantity);
					detail.setUnitPrice(product.getPrice()); //記錄下單時單價
					orderDetailRepository.save(detail);
				}
				
				//回填總金額到訂單主檔
				order.setTotalPrice(totalOrderPrice); //假設 Order 欄位是 totalPrice
				orderRepository.save(order);
				
				log.info("訂單建立完成，總金額:{}", totalOrderPrice);
				
				return null; //excute 方法需要傳回值，若無特別需求傳回 null 即可
				
			}catch (Exception ex){
				//當博捉到住何異常時，手動觸發回滾
				log.error("建立訂單失敗，執行交易回滾:{}", ex.getMessage());
				status.setRollbackOnly();
				throw ex; //將異常往外丟，讓上層知道失敗了
			}

		});
	}
	
	//訂單刪除邏輯
	public void deleteOrder(Integer orderId, Integer currentCustomerId) {
		//先查出該筆訂單
		Optional<Order> orderOpt =orderRepository.findById(orderId);
		if(!orderOpt.isPresent()) {
			throw new RuntimeException("找不到該訂單!");
		}
		Order order =orderOpt.get();
		//核心安全校驗:檢查這筆訂單是不是目前登入者的
		if(!order.getCustomer().getCustomerId().equals(currentCustomerId)) {
			throw new RuntimeException("權限不足!您只能刪除自己的訂單!");
		}
		//刪除邏輯(如果資料庫有設定 CascadeIdType.REMOVE，刪除 Order 就會自動刪除 OrderDetail)
		//如果沒有設定級聯，需要手動先刪除明細，再刪除主檔;
		List<OrderDetail> details =orderDetailRepository.findByOrderOrderId(orderId);
		orderDetailRepository.deleteAll(details);
		
		orderRepository.delete(order);
		log.info("會員ID:{}已成功刪除訂單ID:{}", currentCustomerId, orderId);
	}
	
	//-----------訂單查詢-----------
	public List<Order> getOrderHistory(Integer customerId){
		return orderRepository.findByCustomerCustomerIdOrderByOrderDateDesc(customerId);
	}
	//負責透過訂單 ID 查詢該筆訂單的所有明細商品
	public List<OrderDetail> getOrderDetail(Integer orderId){
		//透過 orderDetailRepository 去呼叫查詢方法
		return orderDetailRepository.findByOrderOrderId(orderId);
	}
	
	//-----------員工管理-查看會員所有明細-----------
	
	public List<OrderDetailDTO> findAllOrderDetails() {
	    //呼叫 Repository 撈出原始陣列資料
	    List<Object[]> rawList = orderRepository.findAllOrderDetailsRaw();
	    List<OrderDetailDTO> dtoList = new ArrayList<>();
	    
	    //用迴圈一筆一筆把陣列裡面的欄位塞進 DTO 物件中
	    for (Object[] row : rawList) {
	        OrderDetailDTO dto = new OrderDetailDTO();
	        
	        // 依照 SQL 查詢的順序 (0到8) 依序放入 DTO 中
	        // 這裡做了安全的型態轉換，避免 long, int 轉換錯誤
	        dto.setOrderId(row[0] != null ? ((Number) row[0]).longValue() : null);
	        dto.setCustomerId(row[1] != null ? ((Number) row[1]).longValue() : null);
	        dto.setTotalPrice(row[2] != null ? ((Number) row[2]).doubleValue() : null);
	        
	        //處理時間 (如果是 Timestamp 型態轉 LocalDateTime)
	        if (row[3] != null) {
	            if (row[3] instanceof java.sql.Timestamp) {
	                dto.setOrderDate(((java.sql.Timestamp) row[3]).toLocalDateTime());
	            } else {
	                dto.setOrderDate((java.time.LocalDateTime) row[3]);
	            }
	        }
	        
	        dto.setStatus(row[4] != null ? row[4].toString() : null);
	        dto.setDetailId(row[5] != null ? ((Number) row[5]).longValue() : null);
	        dto.setProductId(row[6] != null ? ((Number) row[6]).longValue() : null);
	        dto.setQuantity(row[7] != null ? ((Number) row[7]).intValue() : null);
	        dto.setUnitPrice(row[8] != null ? ((Number) row[8]).doubleValue() : null);
	        
	        dtoList.add(dto);
	    }
	    
	    return dtoList;
	}
	
}
