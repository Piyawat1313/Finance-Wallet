# Setup Project
```
https://start.spring.io
```
- Project --> Maven
- Language --> Java
- Spring Boot --> 3.5.14
- Group --> com.yourapp
- Artifact --> wallet
- Dependency
    - Spring Web
    - Spring Data JPA
    - MySQL Driver
    - Lombok
    - Spring Security
- generate 
    - จะได้โฟลเดอร์เป็น zip 


# Design Entity
- User: เก็บข้อมูลเป็น username email password role
- Wallet: เก็บข้อมูลเกี่ยวกับการเงิน
- Transaction: เก็บข้อมูลเกี่ยวกับธุรกรรมทางการเงิน การโอน จำนวนเงิน สถานะ  และโอนเงินเมื่อไร
- TransactionType: เก็บสถานะการ โอนเงิน จ่ายเงิน ถอนเงิน
- TransactionStatus: เก็บสถานะการทำธุรกรรม


# Authentication JWT
- เพิ่ม Denpendency
```
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.11.5</version>
</dependency>
```

# Security
### security/
- JwtUtil.java: สร้างและตรวจสอบ Token
- JwtFilter.java: ดัก Request ทุกอันที่เข้ามา
- SecurityConfig.java: ตั้งค่า Spring Security 


### dto/
- RegisterRequest.java: รับข้อมูลการสมัครของผู้ใช้
- LoginRequest.java: รับข้อมูลการล็อกอิน
- TokenResponse.java: ส่ง Token กลับไปหา  JwtUtil.java


### service/
- AuthService.java: Logic Register / Login

### controller/
- AuthController.java: endpoint Path /api/auth
