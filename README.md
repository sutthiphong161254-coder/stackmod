# Stack Mod (Minecraft Java 26.4.1, Fabric)

ยังไม่ได้ทดลอง compile หรือเล่นจริง ให้สำรองโลกก่อนใช้

## สร้างไฟล์ .jar ด้วย GitHub (ไม่ต้องลงโปรแกรม)
1. สร้าง repository ใหม่บน github.com
2. แตกไฟล์ zip แล้วอัปโหลดทุกอย่างข้างในโฟลเดอร์ stackmod ขึ้นไป
   โฟลเดอร์ `.github` อาจถูกซ่อน ถ้าอัปไม่ติด ให้กด Add file > Create new file
   ตั้งชื่อ `.github/workflows/build.yml` แล้ววางเนื้อหาของไฟล์นั้น
3. เปิดแท็บ Actions > build รอจนเสร็จ แล้วดาวน์โหลด `stackmod` จาก Artifacts

## หรือ build ในเครื่อง
ติดตั้ง JDK 25 และ Gradle 9.9.4 แล้วรัน `gradle build` ไฟล์จะอยู่ใน `build/libs/`

## ติดตั้ง
ติดตั้ง Fabric Loader 0.20.1 สำหรับ 26.4.1 แล้วใส่ stackmod-1.0.0.jar
และ Fabric API 0.170.1+26.4.1 ในโฟลเดอร์ `mods`

## ปรับค่า
อยู่ด้านบนของ `Stacks.java`: MAX_MOBS, MAX_ITEMS, MOB_RADIUS, ITEM_RADIUS
