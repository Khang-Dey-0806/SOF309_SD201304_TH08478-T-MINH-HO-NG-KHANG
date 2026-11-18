# KẾ HOẠCH KIỂM THỬ (TEST PLAN)
## Dự án: HakyTech – Website Thương Mại Điện Tử Linh Kiện Điện Tử

---

## 1. THÔNG TIN DỰ ÁN

| Trường | Giá trị |
|---|---|
| **Tên dự án** | HakyTech – Website Bán Linh Kiện Điện Tử |
| **Mã lớp / MSSV** | SOF309 – SD201304 – TH08478 |
| **Sinh viên thực hiện** | T. Minh Hồ Ng. Khang |
| **Phiên bản tài liệu** | v1.0 |
| **Ngày lập** | 17/11/2026 |
| **Ngày cập nhật gần nhất** | 17/11/2026 |
| **Nhóm thực hiện** | Nhóm 3 (nhom3) |
| **Công nghệ** | Java 17, Hibernate 7 (JPA), Jakarta Servlet/JSP, JSTL, MS SQL Server |
| **Môi trường chạy** | Apache Tomcat (localhost), WAR artifact `sof309-assignment-1.0-SNAPSHOT.war` |
| **URL demo** | `http://localhost:8080/sof309-assignment-1.0-SNAPSHOT/` |
| **Loại kiểm thử** | Manual Functional Test, RBAC/Authorization Test, Boundary/Negative Test, State Transition Test, Security Basics Test |

---

## 2. MỤC TIÊU KIỂM THỬ

### 2.1 Mục tiêu tổng quát

Đảm bảo toàn bộ chức năng nghiệp vụ của website HakyTech hoạt động đúng đặc tả trước khi trình bày và bảo vệ assignment.

### 2.2 Mục tiêu cụ thể

| # | Loại kiểm thử | Mục tiêu |
|---|---|---|
| 1 | **Functional (Chức năng)** | Xác minh mỗi use-case thực hiện đúng logic nghiệp vụ: đăng ký, đăng nhập, giỏ hàng, thanh toán, quản lý đơn hàng, đánh giá sản phẩm, khuyến mãi, nhật ký hệ thống, thống kê. |
| 2 | **RBAC / Phân quyền** | Xác minh mỗi vai trò (Guest, Customer, Employee/Staff, Admin) chỉ truy cập được đúng tài nguyên được phép. Kiểm tra `AdminFilter (/admin/*)` và `EmployeeFilter (/employee/*)` chặn truy cập trái phép bằng cách redirect về `/login.jsp`. |
| 3 | **Boundary (Biên)** | Kiểm thử giá trị biên trên/dưới cho các trường dữ liệu quan trọng: số sao đánh giá (1–5), số lượng sản phẩm trong giỏ hàng (≥ 1), phần trăm giảm giá khuyến mãi, OTP 6 chữ số. |
| 4 | **Negative (Âm)** | Kiểm thử các trường hợp dữ liệu không hợp lệ: đăng nhập sai tài khoản/mật khẩu, đăng ký email/SĐT trùng, đặt hàng vượt tồn kho, đánh giá không mua hàng, OTP sai/hết hạn. |
| 5 | **State Transition (Chuyển trạng thái đơn hàng)** | Xác minh vòng đời đơn hàng: `CHO_XAC_NHAN → DANG_XU_LY → DANG_GIAO → DA_GIAO` và `CHO_XAC_NHAN → DA_HUY`. Kiểm tra tự động xác nhận đơn sau 60 phút (OrderAutoConfirmListener). |
| 6 | **Security Basics** | Kiểm tra bảo vệ direct-access JSP (truy cập thẳng URL `/admin/*.jsp` không qua filter), session hijack cơ bản, và xác minh rằng servlet thực hiện kiểm tra session phía server (không chỉ ở client). |

---

## 3. PHẠM VI KIỂM THỬ

### 3.1 In-Scope (Trong phạm vi kiểm thử)

Các module được kiểm thử dựa trên mã nguồn thực tế (Servlet + DAO + JSP):

| STT | Module | Mô tả | Servlet / Entry point chính |
|---|---|---|---|
| 01 | **AUTH – Xác thực** | Đăng nhập (3 vai trò: Admin, Employee, Customer), Đăng ký (OTP xác minh email), Quên mật khẩu (OTP reset), Đăng xuất | `LoginServlet`, `RegisterServlet`, `VerifyRegisterOtpServlet`, `ForgotPasswordServlet`, `VerifyOtpServlet`, `ResetPasswordServlet`, `LogoutServlet` |
| 02 | **PROD – Sản phẩm** | Hiển thị danh sách sản phẩm, lọc theo danh mục, xem chi tiết sản phẩm | `SanphamServlet`, `SanphamCTServlet`, `index.jsp`, `products.jsp`, `product-detail.jsp` |
| 03 | **CART – Giỏ hàng** | Thêm vào giỏ, cập nhật số lượng, xóa sản phẩm khỏi giỏ, xem giỏ hàng | `AddToCartServlet`, `CartServlet`, `UpdateCartServlet`, `RemoveCartServlet`, `cart.jsp` |
| 04 | **ORDER – Đặt hàng & Lịch sử** | Checkout (COD / QR), áp dụng khuyến mãi, kiểm tra tồn kho, tạo hóa đơn, xem lịch sử & chi tiết đơn hàng, hủy đơn (trong 60 phút) | `CheckoutServlet`, `OrderHistoryServlet`, `OrderDetailServlet` |
| 05 | **INV – Quản lý tồn kho** | Trừ tồn kho khi đặt hàng, cộng tồn kho khi hủy đơn, xem số lượng tồn kho trong form sản phẩm | `SanphamDao.truTonKho()`, `SanphamDao.congTonKho()` |
| 06 | **PAY – Thanh toán** | Tạo bản ghi thanh toán (COD: `CHUA_THANH_TOAN`, QR: `CHO_THANH_TOAN`), cập nhật trạng thái thanh toán khi hủy đơn | `ThanhtoanDao`, `CheckoutServlet` |
| 07 | **SHIP – Vận chuyển / Quản lý đơn (Employee)** | Nhân viên xem danh sách đơn, lọc theo trạng thái, duyệt đơn (`process`), giao hàng (`ship`), hoàn thành (`done`), hủy đơn (`cancel`) | `OrderManagementServlet` (`/employee/orders`), `employee/order-management.jsp` |
| 08 | **PROMO – Khuyến mãi** | Hiển thị danh sách khuyến mãi (Customer), áp dụng mã KM khi checkout, quản lý CRUD khuyến mãi (Admin/Employee) | `KhuyenmaiServlet`, `EmployeeKhuyenmaiServlet`, `CheckoutServlet`, `khuyenmai.jsp` |
| 09 | **REV – Đánh giá sản phẩm** | Khách hàng đã mua & đã nhận hàng mới được đánh giá (server-side check), 1–5 sao, nội dung bắt buộc, cập nhật đánh giá cũ | `DanhgiaServlet`, `EmployeeDanhgiaServlet` |
| 10 | **NOTI – Thông báo / Email OTP** | Gửi OTP qua email khi đăng ký, quên mật khẩu; nhận và xác minh OTP | `MailUtil`, `VerifyRegisterOtpServlet`, `VerifyOtpServlet` |
| 11 | **AUTO – Tự động xác nhận đơn** | Background job (ScheduledExecutorService) tự động chuyển đơn `CHO_XAC_NHAN → DANG_XU_LY` sau 60 phút | `OrderAutoConfirmListener` |
| 12 | **ADMIN-USER – Quản lý người dùng (Admin)** | Admin CRUD khách hàng, CRUD nhân viên, kích hoạt/khóa tài khoản (toggle trangThai) | `EmployeeServlet` (`/admin/EmployeeServlet`), `EmployeeUserServlet`, `UsersServlet` |
| 13 | **ADMIN-ORDER – Quản lý đơn hàng (Admin)** | Admin xem, cập nhật trạng thái đơn hàng (tương tự Employee) | `AdminOrderServlet` (`/admin/orders`) |
| 14 | **ADMIN-PROD – Quản lý sản phẩm (Employee/Admin)** | Nhân viên CRUD sản phẩm, danh mục, toggle hiển thị | `EmployeeSanphamServlet` (`/employee/EmployeeSanphamServlet`) |
| 15 | **REPORT – Thống kê (Admin)** | Admin xem tổng hóa đơn, doanh thu, biểu đồ hóa đơn theo tháng, thống kê sản phẩm bán chạy | `AdminThongkeServlet` (`/admin/ThongkeServlet`), `ThongkeServlet`, `admin/thongke.jsp` |
| 16 | **LOG – Nhật ký hệ thống** | Ghi log hành động Admin/Employee khi đăng nhập; xem nhật ký | `NhatkyServlet` (`/admin/NhatkyServlet`), `NhatkyDao`, `EmployeeNhatkyServlet` |
| 17 | **RBAC – Phân quyền Filter** | `AdminFilter` chặn `/admin/*`, `EmployeeFilter` chặn `/employee/*`; kiểm tra session-side tại từng servlet | `AdminFilter`, `EmployeeFilter` |

### 3.2 Out-of-Scope (Ngoài phạm vi kiểm thử)

| Hạng mục | Lý do loại trừ |
|---|---|
| Tích hợp cổng thanh toán thật (VNPay, Momo, v.v.) | Hệ thống chỉ lưu trạng thái nội bộ; không tích hợp gateway thật trong demo |
| Gửi email OTP thật trong CI/CD | Phụ thuộc SMTP ngoài, không hoạt động trong pipeline GitHub Actions không có credential |
| Kiểm thử mobile / responsive | Phạm vi demo chỉ xác nhận trên trình duyệt desktop |
| Performance / Load Test | Nằm ngoài yêu cầu assignment SOF309 |
| Penetration Test chuyên sâu | Nằm ngoài phạm vi khóa học |
| Backup / restore database tự động | Chưa triển khai trong mã nguồn hiện tại |
| FAV – Danh sách yêu thích (Favorites) | Chưa tìm thấy Servlet/DAO tương ứng trong mã nguồn hiện tại |
| RET – Trả hàng / hoàn tiền | Chưa tìm thấy logic xử lý hoàn hàng trong mã nguồn hiện tại |

### 3.3 Các mục TBD (To Be Defined – Cần xác nhận trước khi test)

| Mã TBD | Nội dung chưa xác định | Ảnh hưởng kiểm thử |
|---|---|---|
| TBD-01 | Quy tắc validation email/SĐT phía server (regex, độ dài) chưa được ghi rõ trong spec | Không thể xác định boundary chính xác cho field email và SĐT |
| TBD-02 | Thời gian sống (TTL) của OTP chưa được định nghĩa trong code (không thấy logic expired) | Không thể test trường hợp OTP hết hạn |
| TBD-03 | Phương thức thanh toán QR (ngoài COD): luồng xác nhận thanh toán QR chưa rõ (trạng thái `CHO_THANH_TOAN` → ai/khi nào cập nhật?) | Không thể test luồng hoàn chỉnh cho phương thức QR |
| TBD-04 | Giới hạn số lần nhập sai OTP chưa được định nghĩa | Không thể test brute-force OTP |
| TBD-05 | Quy tắc validation mật khẩu (độ dài tối thiểu, ký tự đặc biệt) chưa được kiểm tra phía server (chỉ thấy so sánh `confirmPassword`) | Không thể test boundary mật khẩu phía server |
| TBD-06 | Module FAV (Danh sách yêu thích) chưa thấy trong mã nguồn – cần xác nhận có triển khai không | Nếu có, cần bổ sung test case |
| TBD-07 | Module RET (Trả hàng) chưa thấy trong mã nguồn – cần xác nhận có triển khai không | Nếu có, cần bổ sung test case |
| TBD-08 | Quy tắc phân quyền Employee vs Manager (nếu có 2 cấp nhân viên) chưa rõ; hiện tại chỉ thấy 1 loại `Employee` | Có thể ảnh hưởng đến RBAC matrix |

> **Lưu ý:** Với tất cả các mục TBD ở trên, tester **KHÔNG tự điền giá trị giả định**. Các test case liên quan phải được đánh dấu `[TBD-XX – Chờ xác nhận]` và không được tính vào exit criteria cho đến khi stakeholder cung cấp thông tin.

---

## 4. CHIẾN LƯỢC KIỂM THỬ

### 4.1 Phương pháp kiểm thử

**Manual Testing** là phương pháp chính trong giai đoạn này (tuần 1–2 của assignment). Kiểm thử được thực hiện ở **cả hai tầng**:

| Tầng | Phương pháp | Mô tả |
|---|---|---|
| **UI (Giao diện)** | Manual browser testing | Điều hướng qua JSP, nhập form, quan sát phản hồi HTTP (redirect, error message) |
| **Server-side (Logic)** | Trực tiếp gọi servlet URL / DevTools / Network tab | Xác minh servlet thực sự kiểm tra session trước khi xử lý (không chỉ ẩn nút UI) |
| **Database** | Truy vấn SQL trực tiếp trên MS SQL Server | Xác minh dữ liệu được lưu/cập nhật/xóa đúng trong DB sau mỗi thao tác |

### 4.2 Kỹ thuật thiết kế test case

| Kỹ thuật | Áp dụng cho |
|---|---|
| **Equivalence Partitioning** | Phân vùng hợp lệ / không hợp lệ cho form đăng ký, đăng nhập |
| **Boundary Value Analysis** | Số sao đánh giá (0, 1, 5, 6), số lượng giỏ hàng (0, 1, MAX), thời gian hủy đơn (60 phút biên) |
| **State Transition Testing** | Vòng đời đơn hàng: 6 trạng thái × 4–5 chuyển đổi hợp lệ + các chuyển đổi không hợp lệ |
| **Decision Table Testing** | Ma trận phân quyền Role × Resource |
| **Error Guessing** | Truy cập trực tiếp URL admin/employee khi chưa đăng nhập, gửi request thiếu param bắt buộc |

### 4.3 Phân loại test case

- **Positive (P):** Dữ liệu hợp lệ, kết quả mong đợi là thành công
- **Negative (N):** Dữ liệu không hợp lệ hoặc hành vi không được phép, kết quả mong đợi là lỗi/từ chối
- **Boundary (B):** Giá trị biên trên/dưới/đúng biên
- **State (S):** Chuyển trạng thái hợp lệ / không hợp lệ
- **Security (SEC):** Truy cập trái phép, bypass filter

---

## 5. MÔI TRƯỜNG KIỂM THỬ

| Thành phần | Thông số |
|---|---|
| **Hệ điều hành** | Windows 10/11 |
| **Application Server** | Apache Tomcat 10.x (Jakarta EE 10) |
| **JDK** | Java 17 |
| **Database** | Microsoft SQL Server (local instance) |
| **ORM** | Hibernate 7.0.6.Final |
| **Trình duyệt kiểm thử** | Google Chrome (latest), Microsoft Edge (latest) |
| **Build tool** | Apache Maven 3.x (`mvn package` → WAR deploy) |
| **URL ứng dụng** | `http://localhost:8080/sof309-assignment-1.0-SNAPSHOT/` |
| **URL admin** | `http://localhost:8080/sof309-assignment-1.0-SNAPSHOT/admin/` |
| **URL employee** | `http://localhost:8080/sof309-assignment-1.0-SNAPSHOT/employee/` |
| **Công cụ hỗ trợ** | Browser DevTools (Network tab), SQL Server Management Studio (SSMS) |

> **Điều kiện tiên quyết:**
> - Tomcat đã được deploy WAR thành công
> - Hibernate kết nối được MSSQL (kiểm tra `hibernate.cfg.xml`)
> - Database đã có dữ liệu seed ban đầu (ít nhất 1 Admin, 1 Employee, 1 Customer, một vài sản phẩm)
> - Cấu hình `MailUtil` (SMTP) hoạt động hoặc được mock cho test OTP

---

## 6. VAI TRÒ NGƯỜI DÙNG VÀ TÀI KHOẢN KIỂM THỬ

### 6.1 Danh sách vai trò

| Vai trò | Mô tả | Lưu trữ session | Phạm vi truy cập |
|---|---|---|---|
| **Guest (Khách vãng lai)** | Chưa đăng nhập | Không có session user | Trang chủ, danh sách SP, chi tiết SP, trang đăng nhập/đăng ký |
| **Customer (Khách hàng)** | Đã đăng nhập, session `user` | `session.getAttribute("user")` | Giỏ hàng, checkout, lịch sử đơn hàng, đánh giá, thông tin cá nhân |
| **Employee (Nhân viên)** | Đã đăng nhập, session `employee` | `session.getAttribute("employee")` | `/employee/*` – quản lý sản phẩm, đơn hàng, khuyến mãi, nhật ký |
| **Admin (Quản trị viên)** | Đã đăng nhập, session `admin` | `session.getAttribute("admin")` | `/admin/*` – toàn bộ chức năng quản trị (nhân viên, KH, đơn, thống kê, nhật ký) |

### 6.2 Tài khoản demo kiểm thử

> **Lưu ý:** Các tài khoản dưới đây là **mẫu demo**. Tester cần kiểm tra / tạo tài khoản tương ứng trong database trước khi chạy test. Đảm bảo cột `trangThai = true` cho tất cả tài khoản test.

| Vai trò | Tên đăng nhập (username / email / SĐT) | Mật khẩu | Trạng thái |
|---|---|---|---|
| **Admin** | `admin` | `Admin@123` | `trangThai = true` |
| **Employee** | `nhanvien01` | `Nv@12345` | `trangThai = true` |
| **Customer (hợp lệ, đã mua)** | `khachhang@gmail.com` | `Kh@12345` | `trangThai = true` |
| **Customer (hợp lệ, chưa mua)** | `khmoi@gmail.com` | `Khmoi@123` | `trangThai = true` |
| **Customer (bị khóa)** | `blocked@gmail.com` | `Block@123` | `trangThai = false` |

---

## 7. MA TRẬN BAO PHỦ MODULE × LOẠI TEST

Ký hiệu: ✅ = Có test case | ⚠️ = Phụ thuộc TBD | ❌ = Ngoài phạm vi

| Module | Functional | RBAC/AuthZ | Negative | Boundary | State Transition | Security |
|---|:---:|:---:|:---:|:---:|:---:|:---:|
| **AUTH – Xác thực** | ✅ | ✅ | ✅ | ⚠️ TBD-05 | ❌ | ✅ |
| **AUTH – OTP** | ✅ | ✅ | ✅ | ⚠️ TBD-02 | ✅ | ⚠️ TBD-04 |
| **PROD – Sản phẩm** | ✅ | ✅ | ✅ | ❌ | ❌ | ✅ |
| **CART – Giỏ hàng** | ✅ | ✅ | ✅ | ✅ | ❌ | ✅ |
| **ORDER – Đặt hàng** | ✅ | ✅ | ✅ | ❌ | ✅ | ✅ |
| **INV – Tồn kho** | ✅ | ✅ | ✅ | ✅ | ❌ | ❌ |
| **PAY – Thanh toán** | ✅ | ✅ | ⚠️ TBD-03 | ❌ | ✅ | ❌ |
| **SHIP – Vận chuyển (Employee)** | ✅ | ✅ | ✅ | ❌ | ✅ | ✅ |
| **PROMO – Khuyến mãi** | ✅ | ✅ | ✅ | ✅ | ❌ | ❌ |
| **REV – Đánh giá** | ✅ | ✅ | ✅ | ✅ | ❌ | ✅ |
| **NOTI – Email OTP** | ✅ | ❌ | ✅ | ⚠️ TBD-02 | ❌ | ⚠️ TBD-04 |
| **AUTO – Tự động xác nhận** | ✅ | ❌ | ❌ | ✅ | ✅ | ❌ |
| **ADMIN-USER – Quản lý người dùng** | ✅ | ✅ | ✅ | ❌ | ❌ | ✅ |
| **ADMIN-ORDER – Quản lý đơn (Admin)** | ✅ | ✅ | ✅ | ❌ | ✅ | ✅ |
| **ADMIN-PROD – Quản lý sản phẩm** | ✅ | ✅ | ✅ | ❌ | ❌ | ✅ |
| **REPORT – Thống kê** | ✅ | ✅ | ❌ | ❌ | ❌ | ✅ |
| **LOG – Nhật ký** | ✅ | ✅ | ❌ | ❌ | ❌ | ✅ |
| **RBAC – Filter** | ❌ | ✅ | ✅ | ❌ | ❌ | ✅ |

---

## 8. TIÊU CHÍ VÀO / RA (ENTRY / EXIT CRITERIA)

### 8.1 Entry Criteria – Điều kiện bắt đầu kiểm thử

Kiểm thử chỉ được tiến hành khi **TẤT CẢ** các điều kiện sau đều đạt:

- [ ] Ứng dụng đã được deploy lên Tomcat và truy cập được tại `http://localhost:8080/sof309-assignment-1.0-SNAPSHOT/`
- [ ] Database MSSQL đang chạy, kết nối Hibernate không báo lỗi trong Tomcat console
- [ ] Dữ liệu seed đã được nạp: ít nhất 1 Admin, 1 Employee, 2 Customer, 5 sản phẩm (có tồn kho > 0), 1 khuyến mãi active
- [ ] Tài khoản demo (mục 6.2) đã được tạo và xác minh đăng nhập được
- [ ] File test case (`TEST_CASES.md`) đã được review và phê duyệt
- [ ] Môi trường mail SMTP đã được cấu hình (hoặc có phương án mock OTP)

### 8.2 Exit Criteria – Điều kiện hoàn thành kiểm thử

Kiểm thử được coi là **hoàn thành** khi đạt **TẤT CẢ** các tiêu chí sau:

- [ ] ≥ 95% test case có trạng thái **Pass** (không tính test case có nhãn `[TBD-XX]`)
- [ ] 0 lỗi mức **Critical** (chức năng không hoạt động) và **Blocker** (không thể tiếp tục test)
- [ ] Tất cả test case RBAC đều **Pass** (không có lỗ hổng phân quyền)
- [ ] Tất cả test case State Transition đơn hàng đều **Pass**
- [ ] Tất cả lỗi mức **High** đã được ghi nhận trong báo cáo lỗi và đội dev đã xem xét
- [ ] Tài liệu kiểm thử (TEST_PLAN.md, TEST_CASES.md) được cập nhật với kết quả thực tế
- [ ] Đội QA đã sign-off tài liệu

---

## 9. RỦI RO VÀ GIẢ ĐỊNH

### 9.1 Rủi ro và biện pháp giảm thiểu

| # | Rủi ro | Mức độ | Biện pháp giảm thiểu |
|---|---|---|---|
| R-01 | Email SMTP không gửi được trong môi trường test → không test được luồng OTP | Cao | Mock OTP bằng cách ghi nhật ký / dùng email test thực tế |
| R-02 | Timeout 60 phút của OrderAutoConfirmListener khó test trong thời gian thực | Trung bình | Tạm thời sửa `AUTO_CONFIRM_MINUTES` thành 1–2 phút trong môi trường test |
| R-03 | Dữ liệu test bị ô nhiễm giữa các test case (ví dụ: đánh giá đã tồn tại) | Trung bình | Reset/teardown database sau mỗi nhóm test; hoặc dùng tài khoản test riêng biệt |
| R-04 | Các TBD còn mở (TBD-01 đến TBD-08) làm chậm tiến độ test | Cao | Ưu tiên test các module đã rõ; đánh dấu TBD và chờ xác nhận |
| R-05 | Luồng QR payment (trạng thái `CHO_THANH_TOAN`) chưa có logic xác nhận hoàn chỉnh | Cao | Chỉ test đến bước tạo bản ghi; đánh dấu TBD-03 |
| R-06 | Mật khẩu lưu dạng plain text trong DB (không hash) → rủi ro bảo mật | Cao | Ghi nhận là defect bảo mật; test case SEC vẫn được thực hiện |
| R-07 | Direct access JSP không qua servlet (ví dụ: `/admin/thongke.jsp` trực tiếp) có thể bypass filter | Trung bình | Tạo test case security kiểm tra redirect đúng cách |

### 9.2 Giả định

- Giả định hệ thống chạy trên máy local của tester với quyền admin OS
- Giả định không có multi-user concurrent test (chỉ 1 tester tại 1 thời điểm)
- Giả định dữ liệu DB không bị thay đổi bởi background job trong khi test (trừ khi đang test OrderAutoConfirmListener)
- Giả định `MailUtil.sendOTP()` hoạt động đúng nếu SMTP được cấu hình; nếu không, cần có phương án thay thế
- Giả định các TBD items **chưa được xác nhận** → các test case liên quan được đánh dấu `[Blocked – TBD-XX]` và không tính vào tỷ lệ pass

---

## 10. LỊCH TRÌNH KIỂM THỬ

### 10.1 Tổng quan thời gian (ước tính theo phạm vi assignment)

| Giai đoạn | Nội dung | Ước tính | Thời hạn gợi ý |
|---|---|---|---|
| **Chuẩn bị** | Setup môi trường, seed data, review test case | 0.5 ngày | Trước Tuần 2 |
| **Sprint 1 – AUTH & RBAC** | Test đăng nhập/đăng ký/OTP/filter phân quyền | 1 ngày | Tuần 2, ngày 1–2 |
| **Sprint 2 – PROD, CART, ORDER** | Test sản phẩm, giỏ hàng, đặt hàng, tồn kho | 1.5 ngày | Tuần 2, ngày 2–4 |
| **Sprint 3 – SHIP, PAY, PROMO, REV** | Test nhân viên xử lý đơn, thanh toán, KM, đánh giá | 1 ngày | Tuần 2, ngày 4–5 |
| **Sprint 4 – ADMIN & REPORT & LOG** | Test quản trị (nhân viên, KH, thống kê, nhật ký) | 1 ngày | Tuần 3, ngày 1–2 |
| **Sprint 5 – Security & State Transition** | Test RBAC tổng thể, state machine đơn hàng | 0.5 ngày | Tuần 3, ngày 2–3 |
| **Tổng hợp & Báo cáo** | Ghi kết quả, phân loại lỗi, cập nhật tài liệu | 0.5 ngày | Tuần 3, ngày 3–4 |
| **Sign-off** | Review cuối, sign-off, chuẩn bị bảo vệ | 0.5 ngày | Trước buổi bảo vệ |

**Tổng ước tính:** ~6 ngày làm việc (tương đương 2–3 tuần assignment)

### 10.2 Phân chia test case ước tính theo module

| Module | Positive | Negative/Boundary | RBAC/Security | Tổng ước tính |
|---|:---:|:---:|:---:|:---:|
| AUTH (Đăng nhập/Đăng ký/OTP) | 6 | 8 | 4 | **~18** |
| PROD (Sản phẩm) | 4 | 3 | 3 | **~10** |
| CART (Giỏ hàng) | 5 | 4 | 2 | **~11** |
| ORDER (Đặt hàng & Lịch sử) | 5 | 5 | 2 | **~12** |
| INV (Tồn kho) | 3 | 2 | 1 | **~6** |
| PAY (Thanh toán) | 3 | 2 | 1 | **~6** |
| SHIP (Vận chuyển – Employee) | 5 | 3 | 2 | **~10** |
| PROMO (Khuyến mãi) | 4 | 3 | 2 | **~9** |
| REV (Đánh giá) | 4 | 4 | 2 | **~10** |
| AUTO (Tự động xác nhận) | 2 | 1 | 0 | **~3** |
| ADMIN-USER | 5 | 3 | 2 | **~10** |
| ADMIN-ORDER | 4 | 2 | 2 | **~8** |
| ADMIN-PROD | 5 | 3 | 2 | **~10** |
| REPORT | 3 | 1 | 2 | **~6** |
| LOG | 3 | 1 | 2 | **~6** |
| RBAC Filter (tổng thể) | 0 | 4 | 6 | **~10** |
| **TỔNG** | **61** | **49** | **35** | **~145** |

---

## 11. CÔNG CỤ VÀ TÀI LIỆU LIÊN QUAN

| Tài liệu / Công cụ | Mô tả |
|---|---|
| `docs/TEST_CASES.md` | Bộ test case chi tiết (ID, mô tả, bước thực hiện, dữ liệu, kết quả mong đợi, trạng thái) |
| `docs/SPECIFICATIONS.md` | Đặc tả nghiệp vụ gốc (nguồn thông tin cho test plan này) |
| `src/main/java/nhom3/` | Mã nguồn Servlet/DAO/Model/Filter |
| `src/main/webapp/` | File JSP và tài nguyên web |
| Browser DevTools (F12) | Kiểm tra network request/response, session cookie |
| SQL Server Management Studio | Truy vấn và xác minh dữ liệu DB |
| GitHub Actions (`test.yml`) | Pipeline CI/CD – chạy JUnit test tự động |

---

## PHỤ LỤC A: Sơ đồ State Transition – Vòng đời đơn hàng

```
                    ┌─────────────────────┐
        [Đặt hàng]  │                     │
   ─────────────── ▶│    CHO_XAC_NHAN    │──── [Hủy bởi KH/NV] ───▶ DA_HUY
   (COD → trang TB  │   (Customer/Auto)   │        (tồn kho cộng lại)
    CHO_THANH_TOAN) │                     │
    (QR)            └──────────┬──────────┘
                               │ [NV: action=process]
                               │  hoặc [Auto sau 60 phút]
                               ▼
                    ┌─────────────────────┐
                    │                     │
                    │    DANG_XU_LY       │
                    │   (Employee)        │
                    │                     │
                    └──────────┬──────────┘
                               │ [NV: action=ship]
                               ▼
                    ┌─────────────────────┐
                    │                     │
                    │     DANG_GIAO       │
                    │   (Employee)        │
                    │                     │
                    └──────────┬──────────┘
                               │ [NV: action=done]
                               ▼
                    ┌─────────────────────┐
                    │                     │
                    │      DA_GIAO        │◀── Cho phép đánh giá sản phẩm
                    │  (Hoàn thành)       │
                    │                     │
                    └─────────────────────┘
```

**Các chuyển đổi không hợp lệ cần kiểm thử (Negative State Transition):**
- `DANG_XU_LY → DA_HUY` (không được phép – đã qua giai đoạn hủy)
- `DANG_GIAO → CHO_XAC_NHAN` (không được phép – không lùi trạng thái)
- `DA_GIAO → DA_HUY` (không được phép – đã giao xong)
- Hủy đơn khi trạng thái `DANG_XU_LY` (không được phép theo business rule)

---

## PHỤ LỤC B: Ma trận RBAC Chi tiết

| Tài nguyên / Chức năng | Guest | Customer | Employee | Admin |
|---|:---:|:---:|:---:|:---:|
| Xem trang chủ, danh sách SP | ✅ | ✅ | ✅ | ✅ |
| Xem chi tiết sản phẩm | ✅ | ✅ | ✅ | ✅ |
| Đăng ký / Đăng nhập | ✅ | ✅ | ✅ | ✅ |
| Giỏ hàng (thêm/sửa/xóa) | ❌ | ✅ | ❌ | ❌ |
| Checkout / Đặt hàng | ❌ | ✅ | ❌ | ❌ |
| Lịch sử đơn hàng (cá nhân) | ❌ | ✅ | ❌ | ❌ |
| Hủy đơn hàng (trong 60 phút) | ❌ | ✅ | ❌ | ❌ |
| Đánh giá sản phẩm | ❌ | ✅ (đã mua & đã nhận) | ❌ | ❌ |
| Xem khuyến mãi (public) | ✅ | ✅ | ✅ | ✅ |
| `/employee/*` – Quản lý đơn | ❌ | ❌ | ✅ | ❌ |
| `/employee/*` – CRUD sản phẩm | ❌ | ❌ | ✅ | ❌ |
| `/employee/*` – CRUD khuyến mãi | ❌ | ❌ | ✅ | ❌ |
| `/admin/*` – Toàn bộ | ❌ | ❌ | ❌ | ✅ |
| `/admin/orders` – Quản lý đơn | ❌ | ❌ | ❌ | ✅ |
| `/admin/ThongkeServlet` – Thống kê | ❌ | ❌ | ❌ | ✅ |
| `/admin/NhatkyServlet` – Nhật ký | ❌ | ❌ | ❌ | ✅ |
| `/admin/EmployeeServlet` – Quản lý NV | ❌ | ❌ | ❌ | ✅ |

---

*Tài liệu này được tạo bởi chuyên gia QA phục vụ Assignment SOF309. Mọi thay đổi phải được ghi nhận vào mục "Lịch sử thay đổi" và cập nhật ngày sửa đổi ở đầu tài liệu.*
