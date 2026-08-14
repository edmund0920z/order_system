# 線上訂單系統 (Order System)

這是一個基於 **Spring Boot** 框架開發的線上訂單系統，旨在提供業者與消費者一個直覺、穩定的下單與訂單管理平台。本專案整合了後端商業邏輯與前端網頁互動，展現完整的 Web 開發流程。

---
## 專案結構 (Project Structure)

```text
├── src/                      # Spring Boot 後端程式碼與控制器
├── pom.xml                   # Maven 依賴管理與專案配置
└── README.md                 # 專案說明文件與核心功能介紹
```

---

## 核心技術棧 (Tech Stack)
- **後端 (Backend):** Java, Spring Boot, Spring MVC
- **專案管理 (Build Tool):** Maven
- **資料庫/資料儲存 (Database):** SQL Server / Spring Data JPA
- **前端 (Frontend):** HTML5, CSS3, JavaScript

---

## 核心功能 (Features)
- **商品瀏覽：** 使用者可即時查看最新的商品列表、價格與描述。
- **購物車/明細功能：** 支援下單加入購物車、數量修改，並計算總金額。
- **訂單成立與管理：** 送出訂單後，後端能正確記錄並處置訂單狀態。

---

## 專案亮點與學習心得
- **架構設計：** 採用經典的 MVC 架構，將業務邏輯 (Service)、資料存取 (Repository/DAO) 與 Controller 層次分離，提升程式碼的可維護性。
- **實務與認證結合：** 本專案之開發邏輯亦融入了先前通過 **1Z0-819 (Java SE 11 Developer)** 國際認證之核心觀念（如物件導向設計、例外處理安全機制等）。

---

## 如何在本地端運行 (How to Run)
1. 複製本專案：`git clone https://github.com/edmund0920z/order_system.git`
2. 使用 IntelliJ IDEA 或 Eclipse 開啟專案。
3. 確認 Maven 相依性載入完成。
4. 運行主程式（Application）即可啟動服務。
5. 於瀏覽器輸入 `http://localhost:8080` 即可開啟系統。
