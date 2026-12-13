# TRIV Mobile Automation Testing

VIDEO EVIDENCE RUNNING AUTOMATION APPIUM : https://drive.google.com/file/d/1POQhhYwHfPCzKtEaHEWCVnruB2h5_xg0/view?usp=sharing

## 1. Deskripsi Project
Project ini merupakan automation testing untuk aplikasi Android TRIV, khususnya pada fitur Login dan Register. Automation dibuat menggunakan Java, Appium, Cucumber, dan Maven dengan pendekatan Page Object Model (POM)

## 2. Tools dan Dependencies
- Java JDK 17
- Appium 4.1.0
- Appium Java Client
- UiAutomator2 Driver 10.7.1
- Selenium WebDriver
- Cucumber
- JUnit
- Maven
- Android Emulator
- Appium Inspector
- Visual Studio Code

## 3. Environment
- OS: macOS
- Java: OpenJDK 17
- Node.js: v26.10.0
- Appium: 4.1.0
- Android Platform: Android Emulator

Pengujian dilakukan menggunakan Android Emulator karena keterbatasan perangkat Android fisik yang tersedia

## 4. Cara Menjalankan Test

**1. Jalankan Android Emulator** dan check devices yang terkoneksi:

```bash
adb devices
```

**2. Jalankan Appium Server:**

```bash
appium
```

**3. Masuk ke direktori project:**

```bash
cd ~/Downloads/qa-technical-assessment-triv
```

**4. Atur environment variables:**

```bash
export TRIV_APP_PACKAGE="nama.package.aplikasi"
export TRIV_APP_ACTIVITY="nama.activity.aplikasi"
```

**5. Jalankan automation:**

```bash
mvn clean test
```

## 5. Hasil Test Scenario

| Test ID | Scenario | Status |
|---|---|---|
| REG-001 | Open Register Screen | Passed |
| REG-002 | Empty Register Form Validation | Passed |
| REG-003 | Empty Register Form Validation | Passed |
| LOG-001 | Open Login Screen | Passed |
| LOG-002 | Login with PIN Verification | Blocked |
| LOG-003 | Invalid Login Credentials | Passed |

**Catatan LOG-002:** Secara fungsional, skenario diharapkan Passed. Namun, proses input PIN masih dilakukan secara manual sehingga automation belum dapat menyelesaikan skenario secara otomatis. Diperlukan penyesuaian timeout dan pendefinisian locator untuk halaman PIN

## 6. Kendala dan Keterbatasan

- Pengalaman menggunakan Appium masih terbatas sehingga diperlukan waktu untuk mempelajari konfigurasi, locator, dan implementasi automation
- Terdapat keterbatasan perangkat Android fisik, sehingga pengujian dilakukan menggunakan Android Emulator
- Proses verifikasi PIN Email maupun PIN Aplikasi masih membutuhkan input manual
- Beberapa locator dan konfigurasi timeout masih perlu disesuaikan untuk meningkatkan stabilitas automation
- Beberapa akun yang sudah dibuat daftar, terkena "User Blocked" dan nomor yang sudah diinputkan pada Register menjadi nomor yang dianggap terdaftar meskipun user tersebut belum selesai Register

---

**Framework:** Java, Appium, Cucumber, Maven  
**Platform:** Android  
**Testing Type:** Functional, Positive, dan Negative Testing
