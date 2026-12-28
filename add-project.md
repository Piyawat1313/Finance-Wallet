## เพิ่มการใช้ Docker ใน Mysql
1. สร้าง docker-compose.yml  วางในโฟลเดอร์ wallet ข้าง pom.xml
    |ส่วน|ความหมาย|
    |---|--------|
    |`3307:3306`|เครื่องคุณใช้ 3307 ต่อเข้า 3306 ใน Docker ซึ่งตรงกับที่โปรเจกต์ตั้งไว้แล้ว|
    |`MYSQL_DATABASE`|สร้าง wallet_db ให้ตอนเปิดครั้งแรก|
    |`MYSQL_USER`|แอปใช้บัญชีนี้แทน root ซึ่งมีสิทธิ์มากเกินจำเป็น|
    |`volumes`|เก็บข้อมูลไว้ใน Docker จึงไม่หลุดเข้า Git เหมือน Ecomerce|
2. แก้ application.properties    
    - ${ชื่อ:ค่า} แปลว่า ถ้ามี environment variable ให้ใช้ค่านั้น ถ้าไม่มีให้ใช้ค่าหลัง : ตอน deploy จึงเปลี่ยนรหัสได้โดยไม่แก้โค้ด
3. รัน Docker
    ```bash
        docker compose up -d
        docker compose ps
    ```

## จำลองการยิงข้อมูล
1. สมัคร A แล้วจำลองการสมัครที่พังกลางทาง
    ```bash
        curl -X POST http://localhost:8080/api/auth/register -H "Content-Type: application/json" -d "{\"username\":\"a\",\"email\":\"a@test.com\",\"password\":\"test1234\"}"

        docker compose exec mysql mysql -uwallet -pwallet1234 wallet_db -e "INSERT INTO users (username,email,password_hash,role) VALUES ('broken','x@test.com','x','ROLE_USER');"
    ```

2. สมัคร B และ C
    ```bash
        curl -X POST http://localhost:8080/api/auth/register -H "Content-Type: application/json" -d "{\"username\":\"b\",\"email\":\"b@test.com\",\"password\":\"test1234\"}"

        curl -X POST http://localhost:8080/api/auth/register -H "Content-Type: application/json" -d "{\"username\":\"c\",\"email\":\"c@test.com\",\"password\":\"test1234\"}"
        
    ```

3. ดูผลที่ได้
    ```bash
        docker compose exec mysql mysql -uwallet -pwallet1234 wallet_db -e "SELECT u.id AS user_id, u.username, w.id AS wallet_id, w.balance FROM users u LEFT JOIN wallets w ON w.user_id = u.id ORDER BY u.id;"
    ```
    - ผลที่ได้ต้องเป็นแบบนี้ 
    ```bash 
        mysql: [Warning] Using a password on the command line interface can be insecure.
        +---------+----------+-----------+---------+
        | user_id | username | wallet_id | balance |
        +---------+----------+-----------+---------+
        |       1 | a        |         1 |    0.00 |
        |       2 | broken   |      NULL |    NULL |
        |       3 | b        |         2 |    0.00 |
        |       4 | c        |         3 |    0.00 |
        +---------+----------+-----------+---------+
    ```
    - เพิ่งใช้ JOIN แล้วครับ LEFT JOIN เก็บผู้ใช้ทุกคนไว้ แม้ไม่มีกระเป๋า จึงเห็น broken เป็น NULL ถ้าเปลี่ยนเป็น JOIN เฉย ๆ แถวนี้จะหายไป ลองดูได้เลย

4. ฝากเงินให้ A แล้วโอนเข้ากระเป๋าเลข 3
    1. ล็อกอินเพิ่มรับบัตร
        ```bash
            curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d "{\"username\":\"a\",\"password\":\"test1234\"}"
        ```
    2. เก็บ key เอามาใส่ไว้
        ```bash
            set "TOKEN=ค่าที่เราได้จากข้างบน"

            echo %TOKEN%
        ```
    3. ฝาก 1,000 เข้ากระเป๋า A
        ```bash
            curl -X POST http://localhost:8080/api/wallets/deposit -H "Authorization: Bearer %TOKEN%" -H "Content-Type: application/json" -d "{\"amount\":1000}"
        ```
        - ต้องขึ้นว่าฝากเงินสำเร็จ
    
    4. โอน 300 ไปกระเป๋าเลข 3
        ```bash
            curl -X POST http://localhost:8080/api/wallets/transfer -H "Authorization: Bearer %TOKEN%" -H "Content-Type: application/json" -d "{\"toWalletId\":3,\"amount\":300}"
        ```
        - ต้องขึ้นว่าโอนเงินสำเร็จ

    5. ดูว่าใครได้เงิน
        ```bash
            docker compose exec mysql mysql -uwallet -pwallet1234 wallet_db -e "SELECT u.id AS user_id, u.username, w.id AS wallet_id, w.balance FROM users u LEFT JOIN wallets w ON w.user_id = u.id ORDER BY u.id;"
        ```
        - ถ้าแก้โค้ดถูก A จะเหลือ 700 และ C ได้ 300


## สร้าง Test กันบั๊กทุกรูปแบบ
1. รู้จัก Mock ก่อน 
    - Mock คือของปลอมที่เรากำหนดคำตอบไว้เอง จึงเร็วและไม่ต้องเปิด Docker
    ```java
        when(ถามแบบนี้).thenReturn(ให้ตอบแบบนี้);
    ```
2. สร้างไฟล์ wallet/src/test/java/com/yourapp/wallet/service/WalletServiceTest.java
3. รันโปรแกรม ในโฟลเดอร์ wallet
    ```bash
        mvnw.cmd test -Dtest=WalletServiceTest
    ```


## Integration test
1. สร้างฐานข้อมูลแยก เพื่อไม่ให้ test ลบข้อมูลที่ใช้อยู่ (รันในโฟลเดอร์ wallet)
    ```bash
        docker compose up -d
        docker compose exec mysql mysql -uroot -proot1234 -e "CREATE DATABASE IF NOT EXISTS wallet_test; GRANT ALL ON wallet_test.* TO 'wallet'@'%';"
    ```
2. สร้าง src/test/resources/application-test.properties
    ```properties
        spring.datasource.url=jdbc:mysql://localhost:3307/wallet_test?allowPublicKeyRetrieval=true
        spring.datasource.username=wallet
        spring.datasource.password=wallet1234
        spring.jpa.hibernate.ddl-auto=create-drop
        jwt.secret=test-only-secret-not-for-production-1234567890
    ```
    - create-drop สร้างตารางใหม่ทุกครั้งและลบเมื่อจบ ห้ามใส่ในไฟล์ properties หลัก เพราะข้อมูลจริงจะหาย

3. สร้าง src/test/java/com/yourapp/wallet/WalletFlowTest.java
    - MockMvc ยิง API ให้โดยไม่ต้องเปิด Spring Boot ค้างไว้
4. แก้ WalletApplicationTests.java ให้ใช้ฐานข้อมูล test ด้วย



## กดผ่านหน้าเว็บ
1. เปิด 2 หน้าต่าง 
    ```bash
        :: หน้าต่างที่ 1 ในโฟลเดอร์ wallet
        set "JWT_SECRET=ค่าสุ่ม64ตัว"
        mvnw.cmd spring-boot:run

        :: หน้าต่างที่ 2 ในโฟลเดอร์ wallet-frontend
        npm install
        npm run dev
    ```
2. เปิด http://localhost:5173 แล้วลอง
    - [X] สมัคร ล็อกอิน และเห็นยอดเงิน
    - [X] ฝาก 1,000 แล้วยอดเพิ่มถูกต้อง
    - [X] โอนให้อีกบัญชี แล้วล็อกอินบัญชีนั้นดูว่าเงินเข้า
    - [X] โอนเกินยอด และโอนให้ตัวเอง ต้องไม่ผ่าน
    - [X] ออกจากระบบแล้วดูยอดเงินไม่ได้


## Test CI  Github
1. Commit งานที่ค้างก่อน
    - CI เห็นเฉพาะโค้ดที่ push แล้ว ตอนนี้ของคุณยังค้างอยู่ในเครื่อง:
    |งาน|สถานะ|
    |---|-----|
    |แก้ App.tsx|แก้แล้ว ยังไม่ commit|
    |Test ใหม่ 1 ไฟล์ และค่าตั้งของ test|ยังไม่ commit|
    |createAt → createdAt|ยังไม่ได้แก้ 2 ที่: Dashboard.tsx บรรทัด 232 และ types/index.ts บรรทัด 29|

2. วางไฟล์ CI
    ```bash
        mkdir .github\workflows
    ```
3. สร้างไฟล์ test.yml 
4. push 
    ```bash
        git add .github
        git commit -m "ci: test backend and build frontend"
        git push
    ```