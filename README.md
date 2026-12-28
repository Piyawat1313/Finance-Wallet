# Finance Wallet

[![Test](https://github.com/Piyawat1313/Finance-Wallet/actions/workflows/test.yml/badge.svg)](https://github.com/Piyawat1313/Finance-Wallet/actions/workflows/test.yml)

ระบบกระเป๋าเงินออนไลน์ ผู้ใช้สมัครสมาชิก ฝากเงิน โอนเงินให้กระเป๋าอื่น และดูประวัติธุรกรรมได้

โปรเจกต์นี้สร้างเพื่อฝึก Spring Boot และเน้น **ความถูกต้องของการโอนเงิน** ไม่ได้เชื่อมต่อกับธนาคารหรือเงินจริง

![หน้ากระเป๋าเงิน](docs/images/dashboard.png)

## ฟีเจอร์

- สมัครสมาชิกและเข้าสู่ระบบด้วย JWT
- ดูยอดเงิน ฝากเงิน และโอนเงินผ่านหน้าเว็บ
- ดูประวัติธุรกรรมล่าสุด (API รองรับการแบ่งหน้า)
- ถอนเงินผ่าน API

## Tech stack

| ส่วน | เครื่องมือ |
|---|---|
| Backend | Java 17, Spring Boot 3.5, Spring Security, Spring Data JPA |
| ฐานข้อมูล | MySQL 8.4 |
| Frontend | React 19, TypeScript, Vite, Tailwind CSS |
| Test และ CI | JUnit 5, Mockito, MockMvc, GitHub Actions |
| Environment | Docker Compose |

## ปัญหาที่เจอและวิธีแก้

**โอนเงินเข้ากระเป๋าผิดคน**

- **อาการ:** โอนไปกระเป๋าเลข 3 แต่เงินอาจเข้ากระเป๋าของผู้ใช้เลข 3 แทน
- **สาเหตุ:** โค้ดรับเลขกระเป๋า แต่นำไปค้นด้วยเลขผู้ใช้ ปกติสองเลขมักตรงกันจึงไม่เห็นปัญหา
- **วิธีแก้:** ค้นด้วยเลขกระเป๋า และสร้างผู้ใช้กับกระเป๋าใน transaction เดียวกัน
- **พิสูจน์:** test ทำให้เลขทั้งสองเหลื่อมกัน แล้วเช็กว่าเงินเข้าถูกคน และคนอื่นยอดไม่เปลี่ยน

**เรื่องอื่นที่ปรับปรุง**

- ย้าย JWT secret จากโค้ดไปไว้ใน environment variable
- ลบ token และ hash รหัสผ่านออกจาก log
- ล็อกแถวกระเป๋าเงินระหว่างฝาก ถอน และโอน เพื่อกันยอดผิดเมื่อมีคำสั่งเข้ามาพร้อมกัน
- เก็บจำนวนเงินเป็น `BigDecimal` และ `DECIMAL(15,2)` ไม่ใช้ทศนิยมแบบ floating point

## วิธีรัน

ต้องมี JDK 17 ขึ้นไป, Node.js 22 และ Docker

### 1. Backend

รันใน Command Prompt ที่โฟลเดอร์ `wallet`:

```bat
docker compose up -d
node -e "console.log(require('crypto').randomBytes(32).toString('hex'))"
set "JWT_SECRET=วางค่าที่ได้จากคำสั่งก่อนหน้า"
mvnw.cmd spring-boot:run
```

`JWT_SECRET` ต้องยาวอย่างน้อย 32 ตัวอักษร ถ้าใช้ macOS หรือ Linux ให้เปลี่ยน `set` เป็น `export` และใช้ `bash mvnw`

### 2. Frontend

เปิดอีกหน้าต่างที่โฟลเดอร์ `wallet-frontend`:

```bat
npm install
npm run dev
```

เปิด http://localhost:5173

## API

ทุก endpoint ยกเว้น `/api/auth` ต้องส่ง header `Authorization: Bearer <token>`

| Method | Endpoint | ใช้ทำอะไร |
|---|---|---|
| POST | `/api/auth/register` | สมัครสมาชิก |
| POST | `/api/auth/login` | เข้าสู่ระบบและรับ token |
| GET | `/api/wallets/me` | ดูยอดเงิน |
| POST | `/api/wallets/deposit` | ฝากเงิน |
| POST | `/api/wallets/withdraw` | ถอนเงิน |
| POST | `/api/wallets/transfer` | โอนเงิน |
| GET | `/api/transactions/history?page=0&size=10` | ดูประวัติธุรกรรม |

## Test

สร้างฐานข้อมูลสำหรับ test ครั้งแรก ในโฟลเดอร์ `wallet`:

```bat
docker compose exec mysql mysql -uroot -proot1234 -e "CREATE DATABASE IF NOT EXISTS wallet_test; GRANT ALL ON wallet_test.* TO 'wallet'@'%';"
```

แล้วรัน:

```bat
mvnw.cmd test
```

- **Unit test:** ตรวจการโอนเงินใน `WalletService` ด้วย Mockito
- **Integration test:** สมัคร ล็อกอิน ฝาก และโอนผ่าน API กับ MySQL จริง

GitHub Actions รัน test ของ Backend และ build ของ Frontend ทุกครั้งที่ push เข้า `main` หรือเปิด pull request

## โครงสร้าง

```text
wallet/            Backend (Spring Boot) และ docker-compose.yml
wallet-frontend/   Frontend (React)
.github/workflows/ CI
```

## ข้อจำกัดและสิ่งที่จะทำต่อ

- แสดงชื่อผู้รับให้ยืนยันก่อนโอน
- ล็อกกระเป๋าตามลำดับเลขเสมอ เพื่อกัน deadlock เมื่อสองคนโอนหากันพร้อมกัน
- ให้ API ตอบรหัสและข้อความ error ที่ชัดเจนขึ้น
- ยกเลิก token ได้ทันทีเมื่อออกจากระบบ ปัจจุบัน token ใช้ได้จนครบ 1 วัน
