# Fintech wallet simulator

# 📋 Phase 1: Planning & Database Design (การวางแผนและออกแบบ)
​
- เป้าหมาย:ออกแบบโครงสร้างข้อมูลที่ถูกต้องตามหลักบัญชีและการเงิน


- [X] DB     
        
    - [X] Users 
        - [X] Id 
        - [X] Username
        - [X] Email 
        - [X] PasswordHash 
        - [X] Role

    - [X] Wallets
        - [X] Id 
        - [X] UserId 
        - [X] Balance
        - [X] Currency
        
    - [X] Transactions
        - [X] Id 
        - [X] FromWalletId 
        - [X] ToWalletId
        - [X] Amount

        - [X] Type 
            - [X] TRANSFER 
            - [X] DEPOSIT
            - [X] WITHDRAW
            - [X] Status 
                - [X] PENDING
                - [X] SUCCESS
                - [X]FAILED
            - [X]CreatedAt
    - [X] Setup 
    - [X] Spring Boot
​
- Tips: ยอดเงิน (Balance) ในฐานข้อมูลการเงิน ควรใช้ประเภทข้อมูลเป็น Decimal (หรือ BigDecimal ใน Java) ห้ามใช้ Float/Double เด็ดขาดเพื่อป้องกันทศนิยมเพี้ยน


# ​🔐 Phase 2: Authentication & Security (ระบบสมาชิกและความปลอดภัย)
- ​เป้าหมาย: ปกป้องระบบและระบุตัวตนของผู้ใช้ก่อนทำธุรกรรม


- [X] Security 
    - [X] Spring Security 
    - [X] JWT


- ​[X] Auth
    - [X] Register
    - [X] Login
    - [X] Role-Based Access
- ​สร้าง Endpoint /api/auth/register (ต้องเข้ารหัสรหัสผ่านด้วย BCryptPasswordEncoder)
- ​สร้าง Endpoint /api/auth/login (ตรวจสอบรหัสผ่านและคืนค่า JWT Token กลับไป)
​



# 💸 Phase 3: Core Wallet Logic & Transactions (ระบบธุรกรรมหลัก)

-  เป้าหมาย: เขียน Logic การฝาก ถอน โอน โดยเน้นความถูกต้อง 100%

- [X] Wallet API

- ​[X] Transaction 
​
- [X] Crucial 
    - [X] ACID Transaction
​
- [X] Validation




# ​📊 Phase 4: Logging & History (ระบบบันทึกประวัติและตรวจสอบ)
- ​เป้าหมาย: ทุกอย่างที่เกิดขึ้นในระบบต้องมีหลักฐานยืนยัน

- ​[X] History API Transaction
- ​[X] Log 



# ​⚡ Phase 5: Advanced & Optimization (ขั้นแอดวานซ์เพื่อความสมบูรณ์)
- ​เป้าหมาย: ยกระดับโปรเจคให้ทนทานต่อการใช้งานจริง
​
- [X] Concurrency
- ​[X] API Testing 
​



# 🎨 Phase 6: Frontend Integration (เชื่อมต่อหน้าบ้าน)
- เป้าหมาย: สร้าง UI ให้ผู้ใช้งานเห็นภาพ
​
- [X] Frontend  
    - [X] React / Tailwind
    - [X] Login
    - [X] Register
    - [X] Dashboard
    - [X] Transaction

- ​[X] API Connect เชื่อมต่อ Axios: ผูกฟังก์ชันหน้าบ้านเข้ากับ API Spring Boot ที่ทำไว้ (อย่าลืมจัดการเรื่อง CORS ใน Spring Boot ด้วยนะครับ)
