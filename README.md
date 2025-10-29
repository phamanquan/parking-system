# Smart Parking Management System
## Giới thiệu
Dự án được xây dựng nhằm quản lý hoạt động của bãi đỗ xe, bao gồm:
- Ghi nhận xe vào / ra.
- Tự động nhận diện biển số xe thông qua mô hình ANPR.(Vẫn đang phát triển và vẫn còn lỗi)
- Tính toán thời gian và chi phí đỗ xe.

Dự án được phát triển bằng **Java (Spring Boot)** và **Maven**.
##  Công nghệ sử dụng
- **Ngôn ngữ:** Java  
- **Framework:** Spring Boot  
- **CSDL:** MySQL  
- **Build tool:** Maven  
- **Thư viện:** OpenCV / Tesseract OCR (nhận diện biển số)
##  Cấu trúc project
system/
├── src/
│ ├── main/
│ │ ├── java/
│ │ └── resources/
│ └── test/
├── pom.xml
└── README.md
## 💻 Hướng dẫn chạy project
1. Clone project về:
   ```bash
   git clone https://github.com/<username>/smart-parking-system.git
Mở project trong IDE (IntelliJ, Eclipse, VS Code).

2.Mở project trong IDE (IntelliJ, Apache Netbean, VS Code).
3.Sự dung xampp chạy MySQL ,Apache  
4.Mở project chạy file SmartParkingSystemApplication.java
5.mở trang web http://localhost:8080/swagger-ui/index.html
6.test demo chạy