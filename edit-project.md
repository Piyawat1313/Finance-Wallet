## โอนเงินผิดคน 
1. ใน WalletService.java บรรทัด 85 รับ เลขกระเป๋า มา แต่เอาไปค้นด้วย เลขผู้ใช้
    - ทำไมไม่เคยเจอ: สมัครหนึ่งคนได้กระเป๋าหนึ่งใบ เลขจึงมักตรงกัน แต่ register() ไม่มี @Transactional ถ้าสร้างผู้ใช้สำเร็จแล้วสร้างกระเป๋าพลาด เลขจะเริ่มเหลื่อม ให้ใส่ @Transactional เหนือ register() ด้วย

## ลบความลับออกจาก log
ใน AuthService.java ลบ System.out.println ใน login() ทั้ง 5 บรรทัด เพราะมันพิมพ์ hash รหัสผ่านและ token ซึ่งใครได้ไปก็ล็อกอินแทนผู้ใช้ได้


## ย้าย JWT secret ออกจากโค้ด
ใน JwtUtil.java
```java
import org.springframework.beans.factory.annotation.Value;

@Value("${jwt.secret}")
private String secret;    
```
ลบ SECRET เดิม แล้วเปลี่ยน SECRET.getBytes() เป็น secret.getBytes() จากนั้นเพิ่มใน application.properties
```java
    jwt.secret=${JWT_SECRET}
```