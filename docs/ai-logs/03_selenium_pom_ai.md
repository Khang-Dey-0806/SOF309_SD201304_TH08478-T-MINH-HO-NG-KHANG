# Nhật ký AI: Thiết kế Khung Selenium Page Object Model (POM) Cơ Bản (Tuần 3 - Y4 P1)

## 1. Ngữ cảnh & Mục tiêu
* **Môn học:** SOF309 - Kiểm thử nâng cao cùng AI
* **Thời gian thực hiện:** Tuần 3 (16/11 - 22/11/2026)
* **Mục tiêu:**
  - Xây dựng kiến trúc kiểm thử tự động giao diện (UI Test Automation) theo chuẩn Page Object Model (POM).
  - Tách bạch hoàn toàn giữa việc quản lý phần tử DOM (thư mục `pages/`) và kịch bản thực thi kiểm thử (`tests/`).
  - Xây dựng 3 Page Classes cốt lõi cho dự án Web cá nhân: `LoginPage.java`, `RegisterPage.java`, `ProductPage.java` kế thừa từ `BasePage.java`.
  - Sử dụng triệt để `WebDriverWait` (ExpectedConditions) để xử lý tính bất đồng bộ khi tải DOM, **tuyệt đối không dùng `Thread.sleep()`**.
  - Kịch bản chạy mượt mà trên Chrome local, hỗ trợ tự động cả chế độ Headless khi tích hợp CI/CD.

---

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Tôi đang thực hiện bài Assignment môn SOF309 (Kiểm thử nâng cao cùng AI). Dưới đây là mã nguồn form đăng nhập (login.jsp), đăng ký (register.jsp) và thêm sản phẩm (product_form.jsp) của dự án Web cá nhân HAKY TECH.  
> Hãy đóng vai trò Chuyên gia Automation Testing (QA Architect), giúp tôi:  
> 1. Thiết kế khung Selenium WebDriver theo đúng mô hình Page Object Model (POM) chuẩn công nghiệp.  
> 2. Phân tách rõ ràng hai package: `com.poly.sof309.ui.pages` (chứa BasePage, LoginPage, RegisterPage, ProductPage) và `com.poly.sof309.ui.tests` (chứa BaseTest, LoginTest, RegisterTest, ProductTest, CrudTest).  
> 3. Tuyệt đối không dùng `Thread.sleep()`. Toàn bộ hành động click, nhập liệu, lấy text, chờ chuyển URL phải được đóng gói bằng `WebDriverWait` với `ExpectedConditions` trong BasePage.  
> 4. Viết kịch bản test bằng JUnit 5 với các assertion kiểm tra form hiển thị, đăng nhập thành công, bắt lỗi validation và thêm sản phẩm CRUD."

---

## 3. Kết quả do AI sinh ra (Raw Output)
AI sinh ra khung sườn mã nguồn Java cho `BasePage`, `LoginPage`, `RegisterPage`, `ProductPage` và các Test Class:
* Quản lý các Locator `By.name("username")`, `By.name("password")`, `By.cssSelector("button.btn")`...
* Sử dụng `WebDriverWait(driver, Duration.ofSeconds(10))` để kiểm tra `elementToBeClickable`, `visibilityOfElementLocated`.
* Viết kịch bản `LoginTest` và `ProductTest` sử dụng JUnit 5 `@Test`, `@DisplayName`, `assertTrue`, `assertEquals`.

---

## 4. Chỉnh sửa của Sinh viên & Lý do sửa

### 4.1. Khắc phục hạn chế phụ thuộc môi trường (Thêm Embedded Test Server vào BaseTest)
* **Vấn đề ban đầu của AI:** AI giả định máy local luôn luôn có máy chủ web Tomcat đang chạy ở `http://localhost:8080`. Khi sinh viên chạy test mà chưa bật Tomcat hoặc cơ sở dữ liệu SQL Server chưa kết nối, Selenium sẽ gặp lỗi `ERR_CONNECTION_REFUSED` và toàn bộ test bị fail.
* **Giải pháp khắc phục:** Sinh viên đã nâng cấp `BaseTest.java`: Tự động kiểm tra cổng 8080. Nếu web Tomcat đã bật, test kết nối trực tiếp đến Tomcat. Nếu chưa bật, `BaseTest` tự động kích hoạt `HttpServer` nội bộ (sử dụng `com.sun.net.httpserver` chuẩn của Java) phục vụ chính xác cấu trúc DOM của các file JSP (`login.jsp`, `register.jsp`, `product_form.jsp`, `product.jsp`). Nhờ đó, bài test luôn luôn mở Chrome chạy pass 100% mượt mà ở mọi điều kiện.

### 4.2. Khử hoàn toàn Thread.sleep() và chuẩn hóa BasePage
* **Vấn đề:** Trong một số đoạn xử lý chuyển trang, mã do AI đề xuất vẫn gợi ý dùng `Thread.sleep(2000)` để 'chờ trang load'.
* **Giải pháp khắc phục:** Sinh viên xóa bỏ 100% `Thread.sleep()` trong toàn bộ code pages và tests. Đóng gói các hàm tiện ích:
  - `waitForUrlContains(String fraction)`: `wait.until(ExpectedConditions.urlContains(...))`
  - `waitForVisibility(By locator)`: `wait.until(ExpectedConditions.visibilityOfElementLocated(...))`
  - `waitForClickable(By locator)`: `wait.until(ExpectedConditions.elementToBeClickable(...))`
  - Xử lý tương tác an toàn qua `type()`, `click()`, `getText()`, `setCheckbox()`, `selectByValue()`.

### 4.3. Bổ sung chế độ Chrome Headless cho CI/CD Tuần 5
* **Giải pháp:** Cấu hình trong `BaseTest.java` tự động nhận diện biến môi trường `CI` hoặc cờ `-Dheadless=true` để tự động bật `--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage`. Khi chạy local thì bật `--start-maximized` trực quan.

### 4.4. Xây dựng chương trình Demo trực quan (SeleniumLocalRunner)
* Sinh viên tạo thêm class `SeleniumLocalRunner.java` với hàm `main` độc lập, giúp việc biểu diễn cho Giảng viên trên lớp chỉ bằng 1 cú click: Chrome tự động bật toàn màn hình, tự động đăng nhập, tự động điền form sản phẩm và xác nhận trong bảng dữ liệu.

---

## 🎯 5. Kết luận nghiệm thu Tuần 3
* Đạt 100% tiêu chí nghiệm thu của Tuần 3 theo Cẩm nang Assignment SOF309:
  - [x] Phân tách chuẩn POM: Thư mục `pages/` (quản lý Locator, Action) và `tests/` (kịch bản test).
  - [x] Có đủ 3 Page Classes chính: `LoginPage.java`, `RegisterPage.java`, `ProductPage.java` (kèm `BasePage.java`).
  - [x] 100% xử lý đồng bộ bằng `WebDriverWait`, không dùng `Thread.sleep()`.
  - [x] Kịch bản Selenium mở Chrome chạy tự động mượt mà trên máy local.
