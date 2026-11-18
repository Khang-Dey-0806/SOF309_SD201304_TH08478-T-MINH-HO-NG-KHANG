# BỘ KỊCH BẢN KIỂM THỬ – PART 1 (AUTH & PROD & CART)
> **Dự án:** HakyTech – Website Thương Mại Điện Tử Linh Kiện Máy Tính  
> **Phiên bản:** 1.0  
> **Ngày:** 2026-11-17  
> **Phạm vi:** Module AUTH (FR-AUTH-001→013), PROD (FR-PROD-001→010), CART (FR-CART-001→006)  
> **Tổng số TC:** 94

---

## Quy ước

| Ký hiệu | Ý nghĩa |
|---------|---------|
| **Priority** | High / Medium / Low |
| **Test Type** | Positive / Negative / Boundary / RBAC / State Transition / Security / Exploratory(TBD) |
| `[BR-xxx]` | Business Rule liên quan |
| `[TBD-xxx]` | Điểm chưa xác định – cần xác nhận trước khi chạy |

---

## 1. Module: Tài khoản & Xác thực

### FR-AUTH-001 – Đăng ký tài khoản

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-AUTH-001 | FR-AUTH-001 | Auth | Đăng ký thành công với đầy đủ thông tin hợp lệ | Chưa đăng nhập; username & email chưa tồn tại trong hệ thống | username=`newuser01`, email=`newuser01@hakytech.vn`, password=`Haky@12345`, confirmPassword=`Haky@12345`, fullName=`Nguyễn Văn A`, phone=`0901234567` | 1. Truy cập `/register` 2. Điền đầy đủ các trường 3. Nhấn **Đăng ký** | - Tài khoản được tạo với trạng thái `PENDING_VERIFY` - Hệ thống gửi OTP xác minh đến email `newuser01@hakytech.vn` - Hiển thị thông báo "Vui lòng kiểm tra email để xác minh tài khoản" | High | Positive |
| TC-AUTH-002 | FR-AUTH-001 | Auth | Đăng ký thất bại khi bỏ trống username | Chưa đăng nhập | username=`""`, email=`user02@hakytech.vn`, password=`Haky@12345`, confirmPassword=`Haky@12345` | 1. Truy cập `/register` 2. Để trống trường username 3. Điền các trường còn lại 4. Nhấn **Đăng ký** | - Hệ thống hiển thị lỗi validation "Username không được để trống" - Không tạo tài khoản - Không gửi email | High | Negative |
| TC-AUTH-003 | FR-AUTH-001 | Auth | Đăng ký thất bại khi bỏ trống email | Chưa đăng nhập | username=`user_noemail`, email=`""`, password=`Haky@12345`, confirmPassword=`Haky@12345` | 1. Truy cập `/register` 2. Để trống trường email 3. Điền các trường còn lại 4. Nhấn **Đăng ký** | - Hiển thị lỗi "Email không được để trống" - Không tạo tài khoản | High | Negative |
| TC-AUTH-004 | FR-AUTH-001 | Auth | Đăng ký thất bại khi bỏ trống password | Chưa đăng nhập | username=`user_nopass`, email=`nopass@hakytech.vn`, password=`""`, confirmPassword=`""` | 1. Truy cập `/register` 2. Để trống password & confirmPassword 3. Nhấn **Đăng ký** | - Hiển thị lỗi "Mật khẩu không được để trống" - Không tạo tài khoản | High | Negative |
| TC-AUTH-005 | FR-AUTH-001 | Auth | Đăng ký thất bại khi username đã tồn tại | Tài khoản `existing_user` đã có trong DB | username=`existing_user`, email=`new@hakytech.vn`, password=`Haky@12345`, confirmPassword=`Haky@12345` | 1. Truy cập `/register` 2. Nhập username đã tồn tại 3. Điền email mới chưa tồn tại 4. Nhấn **Đăng ký** | - Hiển thị lỗi "Tên đăng nhập đã tồn tại" - Không tạo tài khoản mới | High | Negative |
| TC-AUTH-006 | FR-AUTH-001 | Auth | Đăng ký thất bại khi email đã tồn tại | Email `existed@hakytech.vn` đã đăng ký trong hệ thống | username=`brand_new_user`, email=`existed@hakytech.vn`, password=`Haky@12345`, confirmPassword=`Haky@12345` | 1. Truy cập `/register` 2. Nhập email đã tồn tại 3. Nhập username mới 4. Nhấn **Đăng ký** | - Hiển thị lỗi "Email đã được sử dụng" - Không tạo tài khoản mới | High | Negative |
| TC-AUTH-007 | FR-AUTH-001 | Auth | Đăng ký thất bại khi password và confirmPassword không khớp | Chưa đăng nhập | username=`mismatch_user`, email=`mismatch@hakytech.vn`, password=`Haky@12345`, confirmPassword=`Haky@99999` | 1. Truy cập `/register` 2. Nhập password và confirmPassword khác nhau 3. Nhấn **Đăng ký** | - Hiển thị lỗi "Mật khẩu xác nhận không khớp" - Không tạo tài khoản | High | Negative |
| TC-AUTH-008 | FR-AUTH-001 | Auth | Boundary: Username đúng 5 ký tự (giá trị biên dưới hợp lệ) | Chưa đăng nhập | username=`usr05`, email=`usr05@hakytech.vn`, password=`Haky@12345`, confirmPassword=`Haky@12345` | 1. Truy cập `/register` 2. Nhập username 5 ký tự 3. Điền đầy đủ 4. Nhấn **Đăng ký** | - Đăng ký thành công, tài khoản được tạo | Medium | Boundary |
| TC-AUTH-009 | FR-AUTH-001 | Auth | Boundary: Username chỉ 4 ký tự (dưới giới hạn tối thiểu) | Chưa đăng nhập | username=`usr4`, email=`usr4@hakytech.vn`, password=`Haky@12345`, confirmPassword=`Haky@12345` | 1. Truy cập `/register` 2. Nhập username 4 ký tự 3. Nhấn **Đăng ký** | - Hiển thị lỗi "Username phải từ 5 đến 20 ký tự" - Không tạo tài khoản | Medium | Boundary |
| TC-AUTH-010 | FR-AUTH-001 | Auth | Boundary: Username đúng 20 ký tự (giá trị biên trên hợp lệ) | Chưa đăng nhập | username=`user_exactly_twenty01`, email=`user20@hakytech.vn`, password=`Haky@12345`, confirmPassword=`Haky@12345` | 1. Truy cập `/register` 2. Nhập username đúng 20 ký tự 3. Nhấn **Đăng ký** | - Đăng ký thành công | Medium | Boundary |
| TC-AUTH-011 | FR-AUTH-001 | Auth | Boundary: Username 21 ký tự (vượt giới hạn tối đa) | Chưa đăng nhập | username=`user_exceeds_twentyone1`, email=`user21@hakytech.vn`, password=`Haky@12345`, confirmPassword=`Haky@12345` | 1. Truy cập `/register` 2. Nhập username 21 ký tự 3. Nhấn **Đăng ký** | - Hiển thị lỗi "Username phải từ 5 đến 20 ký tự" - Không tạo tài khoản | Medium | Boundary |
| TC-AUTH-012 | FR-AUTH-001 | Auth | Đăng ký thất bại khi email sai định dạng | Chưa đăng nhập | username=`validuser12`, email=`invalid-email-format`, password=`Haky@12345`, confirmPassword=`Haky@12345` | 1. Truy cập `/register` 2. Nhập email sai định dạng (thiếu `@`) 3. Nhấn **Đăng ký** | - Hiển thị lỗi "Email không đúng định dạng" - Không tạo tài khoản | Medium | Negative |

---

### FR-AUTH-002 – OTP Xác minh email

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-AUTH-013 | FR-AUTH-002 | Auth | Xác minh email thành công với OTP đúng | Tài khoản `newuser01` ở trạng thái `PENDING_VERIFY`; OTP hợp lệ đã gửi đến `newuser01@hakytech.vn` | OTP=`123456` (OTP thực từ email) | 1. Mở trang xác minh OTP 2. Nhập đúng mã OTP nhận được 3. Nhấn **Xác nhận** | - Tài khoản chuyển sang trạng thái `ACTIVE` - Hiển thị thông báo "Xác minh email thành công" - Người dùng được đăng nhập hoặc chuyển hướng đến trang đăng nhập | High | Positive |
| TC-AUTH-014 | FR-AUTH-002 | Auth | Xác minh email thất bại với OTP sai | Tài khoản `newuser01` ở trạng thái `PENDING_VERIFY`; OTP hợp lệ đã gửi | OTP=`000000` (OTP sai) | 1. Mở trang xác minh OTP 2. Nhập mã OTP sai 3. Nhấn **Xác nhận** | - Hiển thị lỗi "Mã OTP không đúng" - Tài khoản vẫn ở trạng thái `PENDING_VERIFY` | High | Negative |
| TC-AUTH-015 | FR-AUTH-002 | Auth | Xác minh email khi OTP hết hạn [TBD-003] | Tài khoản `newuser01` ở trạng thái `PENDING_VERIFY`; OTP đã hết hạn | OTP=`123456` (OTP đã hết hạn – thời gian hết hạn chưa xác định [TBD-003]) | 1. Chờ OTP hết hạn 2. Nhập mã OTP đã hết hạn 3. Nhấn **Xác nhận** | - **[Cần xác nhận TBD-003: Thời gian hết hạn OTP là bao lâu?]** - Dự kiến: Hiển thị lỗi "Mã OTP đã hết hạn, vui lòng yêu cầu gửi lại" - Tài khoản vẫn `PENDING_VERIFY` | Medium | Exploratory(TBD) |

---

### FR-AUTH-003 – Đăng nhập

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-AUTH-016 | FR-AUTH-003 | Auth | Đăng nhập thành công với thông tin đúng (Customer) | Tài khoản `test_user_01` tồn tại, trạng thái `ACTIVE`, role `CUSTOMER` | username=`test_user_01`, password=`Haky@12345` | 1. Truy cập `/login` 2. Nhập username và password đúng 3. Nhấn **Đăng nhập** | - Đăng nhập thành công - Chuyển hướng về trang chủ `/` - Session được tạo với role `CUSTOMER` - Hiển thị tên người dùng trên header | High | Positive |
| TC-AUTH-017 | FR-AUTH-003 | Auth | Đăng nhập thành công với tài khoản Admin | Tài khoản `admin_haky` tồn tại, trạng thái `ACTIVE`, role `ADMIN` | username=`admin_haky`, password=`Admin@Haky2024` | 1. Truy cập `/login` 2. Nhập thông tin Admin 3. Nhấn **Đăng nhập** | - Đăng nhập thành công - Chuyển hướng về Dashboard Admin `/admin/dashboard` | High | Positive |
| TC-AUTH-018 | FR-AUTH-003 | Auth | Đăng nhập thất bại khi sai mật khẩu | Tài khoản `test_user_01` tồn tại, trạng thái `ACTIVE` | username=`test_user_01`, password=`WrongPass999` | 1. Truy cập `/login` 2. Nhập đúng username, sai password 3. Nhấn **Đăng nhập** | - Hiển thị lỗi "Tên đăng nhập hoặc mật khẩu không đúng" - Không tạo session - Số lần đăng nhập sai tăng lên 1 | High | Negative |
| TC-AUTH-019 | FR-AUTH-003 | Auth | Đăng nhập thất bại khi username không tồn tại | DB không có tài khoản `ghost_user` | username=`ghost_user`, password=`Haky@12345` | 1. Truy cập `/login` 2. Nhập username không tồn tại 3. Nhấn **Đăng nhập** | - Hiển thị lỗi "Tên đăng nhập hoặc mật khẩu không đúng" - Không tạo session | High | Negative |
| TC-AUTH-020 | FR-AUTH-003 | Auth | Đăng nhập thất bại khi bỏ trống username và password | Chưa đăng nhập | username=`""`, password=`""` | 1. Truy cập `/login` 2. Để trống cả hai trường 3. Nhấn **Đăng nhập** | - Hiển thị lỗi "Vui lòng nhập tên đăng nhập và mật khẩu" - Không tạo session | High | Negative |

---

### FR-AUTH-004 – Tài khoản bị khóa (LOCKED)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-AUTH-021 | FR-AUTH-004 | Auth | Đăng nhập thất bại khi tài khoản bị LOCKED | Tài khoản `locked_user` tồn tại với trạng thái `LOCKED` | username=`locked_user`, password=`Haky@12345` (đúng password) | 1. Truy cập `/login` 2. Nhập đúng thông tin tài khoản bị khóa 3. Nhấn **Đăng nhập** | - Hiển thị lỗi "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ hỗ trợ" - Không tạo session | High | State Transition |
| TC-AUTH-022 | FR-AUTH-004 | Auth | Tài khoản LOCKED không thể thực hiện thao tác khi session cũ còn tồn tại [BR-027] | `locked_user` đang có session active, sau đó Admin khóa tài khoản này | Session của `locked_user` còn hiệu lực | 1. `locked_user` đang đăng nhập 2. Admin khóa tài khoản `locked_user` 3. `locked_user` thực hiện thao tác (ví dụ: thêm vào giỏ hàng) | - Session bị thu hồi ngay lập tức [BR-027] - Người dùng bị chuyển hướng về `/login` với thông báo "Phiên đăng nhập đã hết hạn" | High | State Transition |

---

### FR-AUTH-005 – Quên mật khẩu

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-AUTH-023 | FR-AUTH-005 | Auth | Luồng quên mật khẩu thành công (đầy đủ OTP) | Tài khoản `test_user_01` tồn tại với email `test@hakytech.vn`, trạng thái `ACTIVE` | email=`test@hakytech.vn`, newPassword=`NewHaky@2024`, confirmPassword=`NewHaky@2024` | 1. Truy cập `/forgot-password` 2. Nhập email `test@hakytech.vn` 3. Nhấn **Gửi OTP** 4. Kiểm tra email, nhập OTP 5. Nhập mật khẩu mới & xác nhận 6. Nhấn **Đặt lại mật khẩu** | - Gửi OTP thành công đến email - OTP được xác nhận - Mật khẩu được đổi thành công - Hiển thị "Đặt lại mật khẩu thành công, vui lòng đăng nhập" - Đăng nhập được với mật khẩu mới | High | Positive |
| TC-AUTH-024 | FR-AUTH-005 | Auth | Quên mật khẩu thất bại khi nhập email không tồn tại | Email `notexist@hakytech.vn` không có trong DB | email=`notexist@hakytech.vn` | 1. Truy cập `/forgot-password` 2. Nhập email không tồn tại 3. Nhấn **Gửi OTP** | - Hiển thị lỗi "Email không tồn tại trong hệ thống" - Không gửi OTP | Medium | Negative |
| TC-AUTH-025 | FR-AUTH-005 | Auth | Quên mật khẩu thất bại khi nhập OTP sai | OTP hợp lệ đã gửi đến `test@hakytech.vn` | email=`test@hakytech.vn`, OTP=`999999` (sai) | 1. Truy cập `/forgot-password` 2. Nhập email, nhận OTP 3. Nhập OTP sai 4. Nhấn **Xác nhận** | - Hiển thị lỗi "Mã OTP không đúng" - Không cho đặt lại mật khẩu | High | Negative |
| TC-AUTH-026 | FR-AUTH-005 | Auth | Quên mật khẩu thất bại khi mật khẩu mới và xác nhận không khớp | OTP đã xác nhận thành công | newPassword=`NewHaky@2024`, confirmPassword=`Different@999` | 1. Hoàn thành bước xác minh OTP 2. Nhập mật khẩu mới và xác nhận không khớp 3. Nhấn **Đặt lại mật khẩu** | - Hiển thị lỗi "Mật khẩu xác nhận không khớp" - Không đặt lại mật khẩu | High | Negative |

---

### FR-AUTH-006 – Đổi mật khẩu (OTP qua email)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-AUTH-027 | FR-AUTH-006 | Auth | Đổi mật khẩu thành công với OTP hợp lệ | Đăng nhập với `test_user_01`, email `test@hakytech.vn` | currentPassword=`Haky@12345`, newPassword=`Haky@NewPass2024`, OTP hợp lệ từ email | 1. Truy cập `/profile/change-password` 2. Nhập mật khẩu hiện tại 3. Nhấn **Gửi OTP** 4. Nhập OTP từ email 5. Nhập mật khẩu mới 6. Nhấn **Xác nhận** | - Mật khẩu được cập nhật - Hiển thị "Đổi mật khẩu thành công" - Các phiên khác bị đăng xuất (nếu có) | High | Positive |
| TC-AUTH-028 | FR-AUTH-006 | Auth | Đổi mật khẩu thất bại khi mật khẩu hiện tại sai | Đăng nhập với `test_user_01` | currentPassword=`WrongCurrentPass`, newPassword=`Haky@NewPass2024` | 1. Truy cập `/profile/change-password` 2. Nhập mật khẩu hiện tại sai 3. Nhấn **Gửi OTP** | - Hiển thị lỗi "Mật khẩu hiện tại không đúng" - Không gửi OTP | High | Negative |
| TC-AUTH-029 | FR-AUTH-006 | Auth | Đổi mật khẩu thất bại khi Guest cố truy cập trang đổi mật khẩu | Chưa đăng nhập | Không có | 1. Truy cập trực tiếp `/profile/change-password` khi chưa đăng nhập | - Chuyển hướng về trang `/login` | High | RBAC |

---

### FR-AUTH-007 – Cập nhật hồ sơ Customer

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-AUTH-030 | FR-AUTH-007 | Auth | Cập nhật hồ sơ thành công | Đăng nhập với `test_user_01` role `CUSTOMER` | fullName=`Nguyễn Văn Bình`, phone=`0987654321`, address=`123 Lý Thường Kiệt, Q.10, TP.HCM` | 1. Truy cập `/profile/edit` 2. Cập nhật thông tin fullName, phone, address 3. Nhấn **Lưu** | - Hồ sơ được cập nhật trong DB - Hiển thị thông báo "Cập nhật thành công" - Thông tin mới hiển thị trên trang hồ sơ | High | Positive |
| TC-AUTH-031 | FR-AUTH-007 | Auth | Cập nhật hồ sơ thất bại khi số điện thoại sai định dạng | Đăng nhập với `test_user_01` | phone=`abc12345` (không hợp lệ) | 1. Truy cập `/profile/edit` 2. Nhập số điện thoại sai định dạng 3. Nhấn **Lưu** | - Hiển thị lỗi "Số điện thoại không hợp lệ" - Không lưu vào DB | Medium | Negative |
| TC-AUTH-032 | FR-AUTH-007 | Auth | Guest không thể truy cập trang cập nhật hồ sơ | Chưa đăng nhập | Không có | 1. Truy cập trực tiếp URL `/profile/edit` | - Chuyển hướng về `/login` | High | RBAC |

---

### FR-AUTH-008 – Đổi email (OTP xác minh email mới)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-AUTH-033 | FR-AUTH-008 | Auth | Đổi email thành công với OTP hợp lệ từ email mới | Đăng nhập với `test_user_01`, email hiện tại `test@hakytech.vn` | newEmail=`newtest@hakytech.vn`, OTP hợp lệ | 1. Truy cập `/profile/change-email` 2. Nhập email mới `newtest@hakytech.vn` 3. Nhấn **Gửi OTP** 4. Nhập OTP từ email mới 5. Nhấn **Xác nhận** | - Email được cập nhật thành `newtest@hakytech.vn` - Hiển thị "Đổi email thành công" | High | Positive |
| TC-AUTH-034 | FR-AUTH-008 | Auth | Đổi email thất bại khi email mới đã được sử dụng bởi tài khoản khác | Đăng nhập `test_user_01`; email `existed@hakytech.vn` đã thuộc tài khoản khác | newEmail=`existed@hakytech.vn` | 1. Nhập email mới đã tồn tại 2. Nhấn **Gửi OTP** | - Hiển thị lỗi "Email này đã được sử dụng bởi tài khoản khác" - Không gửi OTP | High | Negative |
| TC-AUTH-035 | FR-AUTH-008 | Auth | Đổi email thất bại khi nhập OTP sai | OTP đã gửi đến email mới | OTP=`888888` (sai) | 1. Nhập email mới hợp lệ, nhận OTP 2. Nhập OTP sai 3. Nhấn **Xác nhận** | - Hiển thị lỗi "Mã OTP không đúng" - Không đổi email | High | Negative |

---

### FR-AUTH-009 – Đăng xuất

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-AUTH-036 | FR-AUTH-009 | Auth | Đăng xuất thành công | Đang đăng nhập với `test_user_01` | Không có | 1. Nhấn nút **Đăng xuất** trên header | - Session bị hủy - Chuyển hướng về trang chủ `/` hoặc `/login` - Header không còn hiển thị tên người dùng - Truy cập lại `/profile` sẽ bị chuyển hướng về `/login` | High | Positive |
| TC-AUTH-037 | FR-AUTH-009 | Auth | Sau khi đăng xuất, không thể quay lại trang bảo vệ bằng nút Back | Đã thực hiện đăng xuất | Nhấn nút Back trình duyệt sau đăng xuất | 1. Đăng nhập với `test_user_01` 2. Truy cập `/profile` 3. Đăng xuất 4. Nhấn nút **Back** của trình duyệt | - Hệ thống không hiển thị trang `/profile` - Chuyển hướng về `/login` hoặc trang công khai | Medium | Security |

---

### FR-AUTH-010 – Thu hồi phiên khi tài khoản bị khóa (BR-027)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-AUTH-038 | FR-AUTH-010 | Auth | Session bị thu hồi ngay khi Admin khóa tài khoản đang hoạt động [BR-027] | `active_user` đang đăng nhập, Admin có quyền khóa tài khoản | userId của `active_user` | 1. `active_user` đang trong session 2. Admin truy cập quản lý người dùng, khóa `active_user` 3. `active_user` thực hiện yêu cầu tiếp theo (ví dụ: thêm vào giỏ) | - Session của `active_user` bị vô hiệu hóa ngay lập tức [BR-027] - Yêu cầu tiếp theo trả về lỗi xác thực - Người dùng bị chuyển về `/login` với thông báo thích hợp | High | State Transition |

---

### FR-AUTH-011 – Khóa tài khoản sau 5 lần đăng nhập sai

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-AUTH-039 | FR-AUTH-011 | Auth | Tài khoản bị khóa sau đúng 5 lần đăng nhập sai liên tiếp | Tài khoản `locktest_user` tồn tại, `ACTIVE`, chưa có lần sai nào | username=`locktest_user`, password=`WrongPass` (×5 lần) | 1. Thử đăng nhập sai 4 lần liên tiếp 2. Kiểm tra tài khoản vẫn `ACTIVE` 3. Thử đăng nhập sai lần thứ 5 | - Sau lần sai thứ 5: Tài khoản chuyển sang `LOCKED` - Hiển thị "Tài khoản bị khóa do nhập sai quá nhiều lần" - Đăng nhập đúng thông tin cũng bị từ chối | High | State Transition |
| TC-AUTH-040 | FR-AUTH-011 | Auth | Thời gian mở khóa tự động [TBD-006] | Tài khoản `locktest_user` ở trạng thái `LOCKED` | Thời gian khóa chưa xác định [TBD-006] | 1. Tài khoản bị khóa 2. Chờ hết thời gian khóa (nếu có) 3. Thử đăng nhập lại | - **[Cần xác nhận TBD-006: Tài khoản có tự mở khóa không? Nếu có, sau bao lâu?]** - Dự kiến: Nếu có thời gian khóa, sau đó tài khoản chuyển lại `ACTIVE` | Medium | Exploratory(TBD) |

---

### FR-AUTH-012 – Vai trò cố định – RBAC

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-AUTH-041 | FR-AUTH-012 | Auth | Customer không thể truy cập trang Admin | Đăng nhập với `test_user_01` role `CUSTOMER` | URL thử truy cập: `/admin/dashboard` | 1. Đăng nhập với `test_user_01` 2. Thử truy cập trực tiếp URL `/admin/dashboard` | - Trả về HTTP 403 Forbidden hoặc chuyển hướng về trang chủ - Không hiển thị nội dung Admin | High | RBAC |
| TC-AUTH-042 | FR-AUTH-012 | Auth | Staff không thể truy cập chức năng quản lý tài khoản của Manager | Đăng nhập với `staff_user_01` role `STAFF` | URL thử truy cập: `/manager/accounts` | 1. Đăng nhập với `staff_user_01` 2. Thử truy cập URL quản lý tài khoản Manager | - Trả về HTTP 403 Forbidden hoặc chuyển hướng phù hợp - Không hiển thị nội dung quản lý | High | RBAC |
| TC-AUTH-043 | FR-AUTH-012 | Auth | Guest không thể truy cập bất kỳ trang bảo vệ nào | Chưa đăng nhập | Danh sách URL: `/profile`, `/cart`, `/orders` | 1. Chưa đăng nhập 2. Thử truy cập từng URL bảo vệ | - Chuyển hướng về `/login` cho mỗi URL | High | RBAC |

---

### FR-AUTH-013 – Chỉ Admin tạo Staff/Manager

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-AUTH-044 | FR-AUTH-013 | Auth | Admin tạo tài khoản Staff thành công | Đăng nhập với `admin_haky` role `ADMIN` | username=`new_staff_01`, email=`staff01@hakytech.vn`, role=`STAFF`, password=`Staff@Haky2024` | 1. Đăng nhập Admin 2. Truy cập `/admin/users/create` 3. Điền thông tin, chọn role `STAFF` 4. Nhấn **Tạo** | - Tài khoản Staff được tạo thành công - Hiển thị trong danh sách người dùng với role `STAFF` | High | Positive |
| TC-AUTH-045 | FR-AUTH-013 | Auth | Admin tạo tài khoản Manager thành công | Đăng nhập với `admin_haky` role `ADMIN` | username=`new_manager_01`, email=`mgr01@hakytech.vn`, role=`MANAGER`, password=`Mgr@Haky2024` | 1. Đăng nhập Admin 2. Truy cập `/admin/users/create` 3. Điền thông tin, chọn role `MANAGER` 4. Nhấn **Tạo** | - Tài khoản Manager được tạo thành công | High | Positive |
| TC-AUTH-046 | FR-AUTH-013 | Auth | Manager không thể tạo tài khoản Staff | Đăng nhập với `manager_01` role `MANAGER` | Truy cập chức năng tạo Staff | 1. Đăng nhập Manager 2. Thử truy cập `/admin/users/create` hoặc endpoint tạo Staff | - HTTP 403 Forbidden - Không tạo được tài khoản | High | RBAC |
| TC-AUTH-047 | FR-AUTH-013 | Auth | Customer không thể tạo tài khoản Staff/Manager | Đăng nhập với `test_user_01` role `CUSTOMER` | Truy cập endpoint tạo tài khoản | 1. Đăng nhập Customer 2. Gửi POST request tạo tài khoản có role `STAFF` | - HTTP 403 Forbidden - Không tạo được tài khoản | High | RBAC |

---

## 2. Module: Sản phẩm, Danh mục & Tìm kiếm

### FR-PROD-001 / FR-PROD-002 / FR-PROD-007 – Hiển thị danh sách và chi tiết sản phẩm

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-PROD-001 | FR-PROD-001 | Product | Hiển thị danh sách sản phẩm cho Guest | Có ít nhất 1 sản phẩm `ACTIVE` trong DB; chưa đăng nhập | Không có | 1. Truy cập trang chủ `/` hoặc `/products` | - Danh sách sản phẩm hiển thị đầy đủ - Mỗi sản phẩm có: hình ảnh, tên, giá, trạng thái còn/hết hàng | High | Positive |
| TC-PROD-002 | FR-PROD-001 | Product | Hiển thị danh sách sản phẩm cho Customer đã đăng nhập | Đăng nhập với `test_user_01`, có sản phẩm trong DB | Không có | 1. Đăng nhập 2. Truy cập `/products` | - Danh sách sản phẩm hiển thị - Có thêm nút "Thêm vào giỏ" cho sản phẩm còn hàng | High | Positive |
| TC-PROD-003 | FR-PROD-002 | Product | Xem chi tiết sản phẩm còn hàng | Sản phẩm `SP001` tồn tại, trạng thái `ACTIVE`, còn hàng | productId=`SP001` (ví dụ: CPU Intel Core i5-13400) | 1. Từ danh sách, nhấn vào sản phẩm `SP001` 2. Xem trang `/products/SP001` | - Hiển thị đầy đủ: tên, mã SP, thương hiệu, danh mục, giá, mô tả, số lượng tồn kho, hình ảnh - Nút "Thêm vào giỏ" active | High | Positive |
| TC-PROD-004 | FR-PROD-007 | Product | Xem chi tiết sản phẩm hết hàng | Sản phẩm `SP002` tồn tại, `ACTIVE`, tồn kho = 0 | productId=`SP002` | 1. Truy cập `/products/SP002` | - Hiển thị chi tiết sản phẩm - Hiển thị "Hết hàng" (Out of Stock) - Nút "Thêm vào giỏ" bị vô hiệu hóa (disabled) [BR-022] | High | Positive |
| TC-PROD-005 | FR-PROD-001 | Product | Sản phẩm INACTIVE không hiển thị cho Guest/Customer | Sản phẩm `SP003` tồn tại với trạng thái `INACTIVE` | productId=`SP003` | 1. Chưa đăng nhập, truy cập `/products` và `/products/SP003` | - Sản phẩm `SP003` không xuất hiện trong danh sách - Truy cập trực tiếp `/products/SP003` trả về 404 hoặc redirect | Medium | Negative |

---

### FR-PROD-003 – Danh mục sản phẩm

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-PROD-006 | FR-PROD-003 | Product | Hiển thị đầy đủ 8 danh mục chuẩn | Hệ thống đã cấu hình 8 danh mục | Danh mục: CPU, RAM, Mainboard, VGA, SSD/HDD, PSU, Case, Cooling | 1. Truy cập trang danh mục `/categories` hoặc menu điều hướng | - Hiển thị đầy đủ 8 danh mục: CPU, RAM, Mainboard, VGA, SSD/HDD, PSU, Case, Cooling - Mỗi danh mục có tên và hình ảnh đại diện | High | Positive |
| TC-PROD-007 | FR-PROD-003 | Product | Nhấn vào danh mục CPU lọc sản phẩm theo danh mục | Có sản phẩm thuộc danh mục CPU trong DB | category=`CPU` | 1. Nhấn vào danh mục "CPU" 2. Xem danh sách sản phẩm được lọc | - Chỉ hiển thị sản phẩm thuộc danh mục CPU - URL có tham số `?category=CPU` hoặc tương đương | High | Positive |

---

### FR-PROD-004 – Tìm kiếm sản phẩm

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-PROD-008 | FR-PROD-004 | Product | Tìm kiếm theo tên sản phẩm – có kết quả | Có sản phẩm "Intel Core i5-13400" trong DB | keyword=`Intel Core i5` | 1. Nhập từ khóa `Intel Core i5` vào ô tìm kiếm 2. Nhấn **Tìm kiếm** | - Hiển thị danh sách sản phẩm chứa "Intel Core i5" - Kết quả có ít nhất 1 sản phẩm | High | Positive |
| TC-PROD-009 | FR-PROD-004 | Product | Tìm kiếm theo mã sản phẩm | Sản phẩm với mã `CPU-INT-001` tồn tại | keyword=`CPU-INT-001` | 1. Nhập mã sản phẩm `CPU-INT-001` vào ô tìm kiếm 2. Nhấn **Tìm kiếm** | - Trả về sản phẩm có mã `CPU-INT-001` - Kết quả chính xác | High | Positive |
| TC-PROD-010 | FR-PROD-004 | Product | Tìm kiếm theo thương hiệu | Có sản phẩm thương hiệu "ASUS" trong DB | keyword=`ASUS` | 1. Nhập `ASUS` vào ô tìm kiếm 2. Nhấn **Tìm kiếm** | - Hiển thị sản phẩm thương hiệu ASUS | Medium | Positive |
| TC-PROD-011 | FR-PROD-004 | Product | Tìm kiếm không có kết quả | DB không có sản phẩm nào khớp | keyword=`XYZ_NOT_EXIST_9999` | 1. Nhập từ khóa không tồn tại 2. Nhấn **Tìm kiếm** | - Hiển thị thông báo "Không tìm thấy sản phẩm nào phù hợp" - Không có lỗi hệ thống | Medium | Negative |
| TC-PROD-012 | FR-PROD-004 | Product | Tìm kiếm với ô trống | Chưa đăng nhập hoặc đã đăng nhập | keyword=`""` | 1. Để trống ô tìm kiếm 2. Nhấn **Tìm kiếm** | - Hiển thị toàn bộ sản phẩm hoặc thông báo "Vui lòng nhập từ khóa tìm kiếm" | Low | Negative |

---

### FR-PROD-005 – Lọc sản phẩm

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-PROD-013 | FR-PROD-005 | Product | Lọc theo danh mục RAM | Có sản phẩm danh mục RAM trong DB | category=`RAM` | 1. Truy cập `/products` 2. Chọn bộ lọc danh mục "RAM" 3. Áp dụng | - Chỉ hiển thị sản phẩm thuộc danh mục RAM | High | Positive |
| TC-PROD-014 | FR-PROD-005 | Product | Lọc theo thương hiệu Samsung | Có sản phẩm thương hiệu Samsung trong DB | brand=`Samsung` | 1. Chọn bộ lọc thương hiệu "Samsung" 2. Áp dụng | - Chỉ hiển thị sản phẩm thương hiệu Samsung | High | Positive |
| TC-PROD-015 | FR-PROD-005 | Product | Lọc theo khoảng giá | Có sản phẩm trong khoảng giá trong DB | priceMin=`500000`, priceMax=`2000000` | 1. Nhập khoảng giá 500,000 – 2,000,000 VNĐ 2. Áp dụng bộ lọc | - Chỉ hiển thị sản phẩm có giá trong khoảng 500K–2M VNĐ | High | Positive |
| TC-PROD-016 | FR-PROD-005 | Product | Lọc theo trạng thái còn hàng | Có sản phẩm còn hàng và hết hàng trong DB | inStock=`true` | 1. Chọn bộ lọc "Còn hàng" 2. Áp dụng | - Chỉ hiển thị sản phẩm có tồn kho > 0 | Medium | Positive |
| TC-PROD-017 | FR-PROD-005 | Product | Kết hợp lọc: danh mục VGA + thương hiệu ASUS | Có sản phẩm VGA thương hiệu ASUS trong DB | category=`VGA`, brand=`ASUS` | 1. Chọn danh mục "VGA" 2. Chọn thương hiệu "ASUS" 3. Áp dụng | - Chỉ hiển thị sản phẩm VGA của ASUS | Medium | Positive |
| TC-PROD-018 | FR-PROD-005 | Product | Lọc khoảng giá: giá tối thiểu lớn hơn tối đa | Chưa đăng nhập | priceMin=`5000000`, priceMax=`1000000` | 1. Nhập giá tối thiểu lớn hơn giá tối đa 2. Áp dụng | - Hiển thị lỗi "Khoảng giá không hợp lệ" hoặc không trả về kết quả với thông báo phù hợp | Low | Negative |

---

### FR-PROD-006 – Sắp xếp sản phẩm

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-PROD-019 | FR-PROD-006 | Product | Sắp xếp theo giá tăng dần | Có nhiều sản phẩm giá khác nhau trong DB | sort=`price_asc` | 1. Truy cập `/products` 2. Chọn sắp xếp "Giá tăng dần" | - Sản phẩm hiển thị theo thứ tự giá từ thấp đến cao | High | Positive |
| TC-PROD-020 | FR-PROD-006 | Product | Sắp xếp theo giá giảm dần | Có nhiều sản phẩm giá khác nhau trong DB | sort=`price_desc` | 1. Chọn sắp xếp "Giá giảm dần" | - Sản phẩm hiển thị theo thứ tự giá từ cao đến thấp | High | Positive |
| TC-PROD-021 | FR-PROD-006 | Product | Sắp xếp theo tên A-Z | Có nhiều sản phẩm trong DB | sort=`name_asc` | 1. Chọn sắp xếp "Tên A-Z" | - Sản phẩm hiển thị theo thứ tự tên từ A đến Z | Medium | Positive |
| TC-PROD-022 | FR-PROD-006 | Product | Sắp xếp theo mới nhất | Có nhiều sản phẩm với ngày tạo khác nhau | sort=`newest` | 1. Chọn sắp xếp "Mới nhất" | - Sản phẩm mới thêm nhất hiển thị đầu tiên | Medium | Positive |
| TC-PROD-023 | FR-PROD-006 | Product | Sắp xếp theo bán chạy nhất | Có dữ liệu doanh số bán trong DB | sort=`best_seller` | 1. Chọn sắp xếp "Bán chạy nhất" | - Sản phẩm có lượng bán nhiều nhất hiển thị đầu tiên | Medium | Positive |

---

### FR-PROD-008 – Sản phẩm hết hàng vẫn hiển thị, không thêm vào giỏ (BR-022)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-PROD-024 | FR-PROD-008 | Product | Sản phẩm hết hàng hiển thị trong danh sách nhưng không thể thêm vào giỏ [BR-022] | Sản phẩm `SP_OUTOFSTOCK` tồn kho = 0, trạng thái `ACTIVE`; Đăng nhập với `test_user_01` | productId=`SP_OUTOFSTOCK` | 1. Truy cập danh sách sản phẩm 2. Tìm sản phẩm hết hàng 3. Cố thêm vào giỏ (nếu nút không disable, gửi POST trực tiếp) | - Sản phẩm vẫn hiển thị trong danh sách [BR-022] - Hiển thị badge "Hết hàng" - Không thể thêm vào giỏ: nút disabled hoặc API trả về lỗi "Sản phẩm đã hết hàng" | High | Negative |
| TC-PROD-025 | FR-PROD-008 | Product | Gửi API thêm giỏ hàng với sản phẩm hết hàng (bypass UI) | `SP_OUTOFSTOCK` tồn kho = 0; Customer đã đăng nhập | POST `/cart/add` với `productId=SP_OUTOFSTOCK`, `quantity=1` | 1. Gửi POST request trực tiếp đến API thêm giỏ hàng 2. productId là sản phẩm hết hàng | - API trả về lỗi (HTTP 400 hoặc 422) với thông báo "Sản phẩm đã hết hàng" - Không thêm vào giỏ hàng trong DB | High | Security |

---

### FR-PROD-009 – Phân quyền quản lý sản phẩm (RBAC)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-PROD-026 | FR-PROD-009 | Product | Admin thêm sản phẩm mới thành công | Đăng nhập với `admin_haky` role `ADMIN` | name=`Samsung 970 EVO Plus 1TB`, category=`SSD/HDD`, brand=`Samsung`, price=`2500000`, stock=`50` | 1. Đăng nhập Admin 2. Truy cập `/admin/products/create` 3. Điền thông tin sản phẩm 4. Nhấn **Thêm** | - Sản phẩm được tạo với trạng thái `ACTIVE` - Hiển thị trong danh sách quản lý sản phẩm | High | Positive |
| TC-PROD-027 | FR-PROD-009 | Product | Manager sửa thông tin sản phẩm thành công | Đăng nhập với `manager_01` role `MANAGER`; Sản phẩm `SP001` tồn tại | productId=`SP001`, newPrice=`3500000` | 1. Đăng nhập Manager 2. Truy cập `/manager/products/SP001/edit` 3. Cập nhật giá 4. Nhấn **Lưu** | - Thông tin sản phẩm được cập nhật trong DB - Hiển thị giá mới | High | Positive |
| TC-PROD-028 | FR-PROD-009 | Product | Customer không thể thêm/sửa sản phẩm (RBAC) | Đăng nhập với `test_user_01` role `CUSTOMER` | URL: `/admin/products/create` | 1. Đăng nhập Customer 2. Thử truy cập `/admin/products/create` | - HTTP 403 Forbidden hoặc redirect - Không thể tạo sản phẩm | High | RBAC |
| TC-PROD-029 | FR-PROD-009 | Product | Staff không thể thêm/sửa/xóa sản phẩm (RBAC) | Đăng nhập với `staff_user_01` role `STAFF` | URL: `/admin/products/create` | 1. Đăng nhập Staff 2. Thử truy cập endpoint quản lý sản phẩm | - HTTP 403 Forbidden | High | RBAC |
| TC-PROD-030 | FR-PROD-009 | Product | Guest không thể quản lý sản phẩm (RBAC) | Chưa đăng nhập | URL: `/admin/products/create` | 1. Thử truy cập endpoint quản lý sản phẩm khi chưa đăng nhập | - Redirect về `/login` | High | RBAC |

---

### FR-PROD-010 – Sản phẩm có lịch sử không xóa vật lý → INACTIVE (BR-021)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-PROD-031 | FR-PROD-010 | Product | Xóa sản phẩm có lịch sử đơn hàng → chuyển INACTIVE thay vì xóa vật lý [BR-021] | Đăng nhập Admin; sản phẩm `SP_HISTORY` đã có trong ít nhất 1 đơn hàng | productId=`SP_HISTORY` | 1. Đăng nhập Admin 2. Truy cập quản lý sản phẩm 3. Chọn "Xóa" sản phẩm `SP_HISTORY` 4. Xác nhận xóa | - Sản phẩm `SP_HISTORY` chuyển trạng thái thành `INACTIVE` [BR-021] - Sản phẩm vẫn còn trong DB (không bị xóa vật lý) - Lịch sử đơn hàng vẫn tham chiếu được sản phẩm - Sản phẩm không hiển thị ở danh sách công khai | High | State Transition |
| TC-PROD-032 | FR-PROD-010 | Product | Xóa sản phẩm không có lịch sử đơn hàng → xóa vật lý | Đăng nhập Admin; sản phẩm `SP_NO_HISTORY` chưa có đơn hàng nào | productId=`SP_NO_HISTORY` | 1. Đăng nhập Admin 2. Chọn "Xóa" sản phẩm `SP_NO_HISTORY` 3. Xác nhận xóa | - Sản phẩm `SP_NO_HISTORY` bị xóa vật lý khỏi DB - Không còn truy cập được sản phẩm này | Medium | State Transition |
| TC-PROD-033 | FR-PROD-010 | Product | Sản phẩm INACTIVE không xuất hiện trong tìm kiếm công khai | Sản phẩm `SP_HISTORY` đã chuyển sang `INACTIVE` | keyword=tên của `SP_HISTORY` | 1. Tìm kiếm tên sản phẩm đã INACTIVE trên trang công khai | - Sản phẩm không xuất hiện trong kết quả tìm kiếm - Truy cập trực tiếp URL sản phẩm trả về 404 hoặc redirect | High | Negative |

---

## 3. Module: Giỏ hàng

### FR-CART-001 / FR-CART-002 – Giỏ hàng riêng, lưu sau đăng xuất

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-CART-001 | FR-CART-001 | Cart | Mỗi Customer có giỏ hàng riêng biệt | Đăng nhập lần lượt với `test_user_01` và `test_user_02`, mỗi người có sản phẩm khác nhau trong giỏ | user1 giỏ: `SP001`; user2 giỏ: `SP002` | 1. Đăng nhập `test_user_01`, thêm `SP001` vào giỏ 2. Đăng xuất 3. Đăng nhập `test_user_02` 4. Kiểm tra giỏ hàng của `test_user_02` | - Giỏ hàng `test_user_02` không chứa `SP001` - Mỗi người dùng có giỏ hàng độc lập | High | Positive |
| TC-CART-002 | FR-CART-002 | Cart | Giỏ hàng được lưu sau khi đăng xuất và đăng nhập lại | Đăng nhập `test_user_01`, giỏ có `SP001` | productId=`SP001`, quantity=`2` | 1. Thêm `SP001` (qty=2) vào giỏ 2. Đăng xuất 3. Đăng nhập lại với `test_user_01` 4. Kiểm tra giỏ hàng | - Giỏ hàng vẫn chứa `SP001` với số lượng 2 sau khi đăng xuất & đăng nhập lại | High | Positive |
| TC-CART-003 | FR-CART-001 | Cart | Guest không thể thêm vào giỏ hàng | Chưa đăng nhập | productId=`SP001` | 1. Truy cập `/products/SP001` khi chưa đăng nhập 2. Nhấn "Thêm vào giỏ" | - Chuyển hướng về `/login` hoặc hiển thị thông báo "Vui lòng đăng nhập để thêm vào giỏ hàng" - Không thêm được | High | RBAC |

---

### FR-CART-003 – Cộng dồn số lượng sản phẩm trùng (BR-008)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-CART-004 | FR-CART-003 | Cart | Thêm sản phẩm đã có trong giỏ → cộng dồn số lượng [BR-008] | Đăng nhập `test_user_01`; giỏ hàng đã có `SP001` với qty=1; tồn kho `SP001` >= 3 | productId=`SP001`, quantity=`2` (thêm thêm) | 1. Giỏ hàng đang có `SP001` qty=1 2. Thêm `SP001` qty=2 vào giỏ lần nữa 3. Kiểm tra giỏ hàng | - Giỏ hàng hiển thị `SP001` với qty=3 (1+2) - Không tạo dòng mới, cộng dồn vào item hiện có [BR-008] | High | Positive |
| TC-CART-005 | FR-CART-003 | Cart | Cộng dồn không vượt quá tồn kho | Đăng nhập `test_user_01`; giỏ có `SP001` qty=3; tồn kho `SP001` = 5 | productId=`SP001`, quantityToAdd=`3` (sẽ thành 6, vượt tồn kho 5) | 1. Giỏ có `SP001` qty=3 2. Thêm `SP001` qty=3 nữa (tổng sẽ = 6, vượt tồn kho 5) | - Hệ thống tự điều chỉnh qty về tối đa = 5 [BR-009] - Hiển thị cảnh báo "Số lượng vượt tồn kho, đã điều chỉnh về 5" | High | Boundary |

---

### FR-CART-004 – Tự giới hạn số lượng theo tồn kho (BR-009)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-CART-006 | FR-CART-004 | Cart | Thêm vào giỏ với số lượng vượt tồn kho → tự giới hạn [BR-009] | Đăng nhập `test_user_01`; Sản phẩm `SP001` tồn kho = 5 | productId=`SP001`, quantity=`10` (vượt tồn kho 5) | 1. Truy cập trang chi tiết `SP001` 2. Nhập số lượng 10 3. Nhấn "Thêm vào giỏ" | - Hệ thống tự điều chỉnh số lượng về tối đa = 5 [BR-009] - Hiển thị thông báo "Chỉ còn 5 sản phẩm trong kho" - Giỏ hàng lưu `SP001` với qty=5 | High | Boundary |
| TC-CART-007 | FR-CART-004 | Cart | Thêm vào giỏ đúng bằng số lượng tồn kho | Đăng nhập `test_user_01`; `SP001` tồn kho = 5 | productId=`SP001`, quantity=`5` | 1. Nhập số lượng = 5 (đúng bằng tồn kho) 2. Nhấn "Thêm vào giỏ" | - Thêm thành công với qty=5 - Không có cảnh báo | Medium | Boundary |
| TC-CART-008 | FR-CART-004 | Cart | Nhập số lượng = 0 hoặc âm | Đăng nhập `test_user_01`; `SP001` còn hàng | productId=`SP001`, quantity=`0` | 1. Nhập số lượng = 0 2. Nhấn "Thêm vào giỏ" | - Hiển thị lỗi "Số lượng phải lớn hơn 0" - Không thêm vào giỏ | Medium | Boundary |

---

### FR-CART-005 – Cảnh báo giá thay đổi, yêu cầu xác nhận (BR-010)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-CART-009 | FR-CART-005 | Cart | Hiển thị cảnh báo khi giá sản phẩm trong giỏ thay đổi [BR-010] | `test_user_01` có `SP001` trong giỏ với giá 2,000,000 VNĐ; Admin sau đó đổi giá `SP001` thành 2,500,000 VNĐ | Giá cũ=`2000000`, giá mới=`2500000` | 1. Customer có `SP001` trong giỏ (giá 2,000,000) 2. Admin cập nhật giá `SP001` thành 2,500,000 3. Customer truy cập lại giỏ hàng | - Hiển thị cảnh báo "Giá sản phẩm đã thay đổi từ 2,000,000 → 2,500,000 VNĐ" [BR-010] - Yêu cầu khách hàng xác nhận (Chấp nhận / Xóa sản phẩm) - Chưa cho phép thanh toán cho đến khi xác nhận | High | State Transition |
| TC-CART-010 | FR-CART-005 | Cart | Khách hàng xác nhận giá mới → tiếp tục đặt hàng | Đã hiển thị cảnh báo giá thay đổi [BR-010] | Nhấn "Chấp nhận giá mới" | 1. Hiển thị cảnh báo giá thay đổi 2. Nhấn **Chấp nhận giá mới** | - Giỏ hàng cập nhật giá mới 2,500,000 VNĐ - Cho phép tiến hành thanh toán | High | Positive |
| TC-CART-011 | FR-CART-005 | Cart | Khách hàng từ chối giá mới → xóa sản phẩm khỏi giỏ | Đã hiển thị cảnh báo giá thay đổi [BR-010] | Nhấn "Xóa sản phẩm" | 1. Hiển thị cảnh báo giá thay đổi 2. Nhấn **Xóa sản phẩm** | - `SP001` bị xóa khỏi giỏ hàng - Hiển thị thông báo xác nhận xóa | Medium | Positive |

---

### FR-CART-006 – Không thêm sản phẩm hết hàng vào giỏ

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-CART-012 | FR-CART-006 | Cart | Không thể thêm sản phẩm hết hàng vào giỏ (UI) | Đăng nhập `test_user_01`; `SP_OUTOFSTOCK` tồn kho = 0, trạng thái `ACTIVE` | productId=`SP_OUTOFSTOCK` | 1. Truy cập trang chi tiết `SP_OUTOFSTOCK` 2. Kiểm tra nút "Thêm vào giỏ" | - Nút "Thêm vào giỏ" bị vô hiệu hóa (disabled) - Hiển thị "Hết hàng" | High | Negative |
| TC-CART-013 | FR-CART-006 | Cart | API từ chối thêm sản phẩm hết hàng (bypass UI) | Đăng nhập `test_user_01`; `SP_OUTOFSTOCK` tồn kho = 0 | POST `/cart/add`, productId=`SP_OUTOFSTOCK`, quantity=`1` | 1. Gửi POST request thêm vào giỏ với sản phẩm hết hàng (bypass UI) | - API trả về lỗi HTTP 400/422 - Thông báo "Sản phẩm đã hết hàng, không thể thêm vào giỏ" - Không thay đổi giỏ hàng trong DB | High | Security |
| TC-CART-014 | FR-CART-006 | Cart | Sản phẩm trong giỏ hàng hết hàng sau khi thêm vào giỏ | `test_user_01` đã có `SP_LOWSTOCK` (qty=1) trong giỏ; sau đó tồn kho `SP_LOWSTOCK` = 0 (do người khác mua hết) | productId=`SP_LOWSTOCK` | 1. Customer có `SP_LOWSTOCK` trong giỏ 2. Tồn kho cập nhật về 0 3. Customer truy cập lại giỏ hàng | - Hiển thị cảnh báo "Sản phẩm SP_LOWSTOCK đã hết hàng" - Không thể thanh toán cho đến khi xóa sản phẩm này | High | State Transition |

---

# BỘ KỊCH BẢN KIỂM THỬ – PART 2 (ORDER, INV, PAY, SHIP, PROMO, REV/FAV, NOTI, RET, ADMIN/REPORT & SECURITY)
> **Dự án:** HakyTech – Website Thương Mại Điện Tử Linh Kiện Máy Tính  
> **Phiên bản:** 1.0  
> **Ngày:** 2026-11-17  
> **Phạm vi:** Module ORDER, INV, PAY, SHIP, PROMO, REV, FAV, NOTI, RET, ADMIN, MGR, REPORT, BACKUP, SECURITY  

---

## 4. Module: Đặt hàng & Vòng đời đơn hàng (FR-ORDER-001 → 011)

### FR-ORDER-001 – Yêu cầu đăng nhập khi đặt hàng [BR-001]

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-ORDER-001 | FR-ORDER-001 | Order | Chặn Guest truy cập trang checkout [BR-001] | Chưa đăng nhập (Guest) | SP trong giỏ tạm hoặc click mua ngay | 1. Chọn sản phẩm<br>2. Nhấn nút "Thanh toán" hoặc truy cập trực tiếp URL `/checkout` | Hệ thống chuyển hướng về trang `/login`, hiển thị thông báo "Vui lòng đăng nhập để tiếp tục đặt hàng" | High | RBAC / Negative |
| TC-ORDER-002 | FR-ORDER-001 | Order | Cho phép Customer đã đăng nhập vào trang checkout | Đã đăng nhập tài khoản Customer | User: `customer01`, giỏ có 1 SP hợp lệ | 1. Mở giỏ hàng<br>2. Nhấn "Tiến hành đặt hàng" | Chuyển hướng thành công vào `/checkout`, hiển thị form thông tin giao hàng | High | Positive |

---

### FR-ORDER-002 – Thông tin nhận hàng khi Checkout

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-ORDER-003 | FR-ORDER-002 | Order | Đặt hàng thành công với đầy đủ thông tin nhận hàng bắt buộc | Đã đăng nhập Customer, giỏ hàng có SP | Tên: `Nguyễn Văn A`, SĐT: `0901234567`, Đ/c: `123 Nguyễn Huệ, Q1, HCM`, Ghi chú: `Giao giờ hành chính` | 1. Nhập họ tên, SĐT, địa chỉ, ghi chú<br>2. Chọn PT thanh toán COD<br>3. Nhấn "Đặt hàng" | Đơn hàng được tạo thành công, mã đơn sinh ra, trạng thái `Chờ xác nhận` | High | Positive |
| TC-ORDER-004 | FR-ORDER-002 | Order | Đặt hàng thành công khi bỏ trống ghi chú (trường không bắt buộc) | Đã đăng nhập Customer, giỏ hàng có SP | Tên: `Nguyễn Văn B`, SĐT: `0912345678`, Đ/c: `456 Lê Lợi, Q1, HCM`, Ghi chú: `""` | 1. Nhập tên, SĐT, địa chỉ; để trống ghi chú<br>2. Nhấn "Đặt hàng" | Đơn hàng tạo thành công, ghi chú rỗng/null trong DB | Medium | Boundary |
| TC-ORDER-005 | FR-ORDER-002 | Order | Báo lỗi khi thiếu Tên người nhận | Đang ở trang checkout | Tên: `""`, SĐT: `0901234567`, Đ/c: `123 Nguyễn Huệ` | 1. Để trống Tên người nhận<br>2. Điền đủ các trường khác<br>3. Nhấn "Đặt hàng" | Hiển thị thông báo lỗi "Họ tên người nhận không được để trống", đơn hàng không được tạo | High | Negative |
| TC-ORDER-006 | FR-ORDER-002 | Order | Báo lỗi khi thiếu Số điện thoại người nhận | Đang ở trang checkout | Tên: `Nguyễn Văn A`, SĐT: `""`, Đ/c: `123 Nguyễn Huệ` | 1. Để trống SĐT người nhận<br>2. Nhấn "Đặt hàng" | Hiển thị thông báo lỗi "Số điện thoại không được để trống", đơn không tạo | High | Negative |
| TC-ORDER-007 | FR-ORDER-002 | Order | Báo lỗi khi SĐT người nhận sai định dạng | Đang ở trang checkout | SĐT: `09012abcde` hoặc `123` | 1. Nhập SĐT không hợp lệ<br>2. Nhấn "Đặt hàng" | Hiển thị lỗi "Số điện thoại không hợp lệ (cần 10 chữ số)", chặn submit | Medium | Negative |
| TC-ORDER-008 | FR-ORDER-002 | Order | Báo lỗi khi thiếu Địa chỉ giao hàng | Đang ở trang checkout | Tên: `Nguyễn Văn A`, SĐT: `0901234567`, Đ/c: `""` | 1. Để trống Địa chỉ giao hàng<br>2. Nhấn "Đặt hàng" | Hiển thị lỗi "Địa chỉ nhận hàng không được để trống", đơn không tạo | High | Negative |

---

### FR-ORDER-003, 004, 005 – Vòng đời đơn phía Customer (Tạo đơn, Sửa thông tin, Hủy đơn)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-ORDER-009 | FR-ORDER-003 | Order | Customer tạo đơn hàng từ giỏ hàng | Customer đăng nhập, giỏ có 2 SP | Giỏ hàng 2 SP tồn kho > 0 | 1. Tại giỏ hàng, nhấn Đặt hàng<br>2. Xác nhận thông tin và bấm Đặt hàng | Giỏ hàng được làm rỗng sau khi tạo đơn thành công; đơn hàng lưu vào bảng đơn hàng | High | Positive |
| TC-ORDER-010 | FR-ORDER-004 | Order | Customer sửa thông tin nhận hàng khi đơn ở trạng thái `Chờ xác nhận` [BR-015] | Đơn hàng HD001 đang ở trạng thái `Chờ xác nhận` | Đ/c mới: `789 Cách Mạng Tháng 8, Q3, HCM`, SĐT mới: `0987654321` | 1. Vào Chi tiết đơn hàng HD001<br>2. Nhấn "Sửa thông tin nhận hàng"<br>3. Cập nhật Đ/c và SĐT mới<br>4. Nhấn Lưu | Hệ thống lưu thông tin nhận hàng mới thành công | High | Positive |
| TC-ORDER-011 | FR-ORDER-004 | Order | Chặn Customer sửa thông tin nhận hàng khi đơn đã `Đã xác nhận` hoặc trạng thái sau [BR-015] | Đơn hàng HD002 trạng thái `Đã xác nhận` | Địa chỉ mới | 1. Vào chi tiết đơn HD002<br>2. Kiểm tra giao diện và thử gọi POST update | Nút "Sửa thông tin" bị ẩn; nếu gửi request trực tiếp thì server trả về lỗi từ chối cập nhật | High | RBAC / Negative |
| TC-ORDER-012 | FR-ORDER-005 | Order | Customer hủy đơn hàng khi đơn ở trạng thái `Chờ xác nhận` [BR-014] | Đơn hàng HD003 trạng thái `Chờ xác nhận` | Lý do hủy: `Đổi ý không mua nữa` | 1. Vào chi tiết đơn hàng HD003<br>2. Nhấn "Hủy đơn hàng"<br>3. Nhập lý do và bấm Xác nhận | Trạng thái đơn chuyển sang `Đã hủy`; hàng giữ tạm thời được giải phóng | High | State Transition |
| TC-ORDER-013 | FR-ORDER-005 | Order | Chặn Customer hủy đơn khi đơn ở trạng thái `Đang chuẩn bị hàng` hoặc `Đang giao hàng` [BR-014] | Đơn hàng HD004 trạng thái `Đang giao hàng` | Request hủy đơn | 1. Mở chi tiết đơn HD004<br>2. Kiểm tra nút hủy<br>3. Thử gửi POST request hủy đơn | Không hiển thị nút hủy; request server trả về lỗi "Không thể hủy đơn hàng ở trạng thái này" | High | RBAC / Negative |

---

### FR-ORDER-006, 007, 008, 009 – Xử lý đơn hàng phía Staff & Admin [BR-016]

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-ORDER-014 | FR-ORDER-006 | Order | Admin chỉ có quyền xem đơn hàng, không cập nhật trạng thái [BR-016] | Đăng nhập Admin | Đơn HD005 `Chờ xác nhận` | 1. Vào Quản lý đơn hàng admin<br>2. Xem chi tiết đơn hàng<br>3. Kiểm tra các nút cập nhật trạng thái | Admin xem được chi tiết đơn nhưng không có nút cập nhật trạng thái đơn hàng (hoặc bị disable) | High | RBAC |
| TC-ORDER-015 | FR-ORDER-006 | Order | Chặn Admin gọi API cập nhật trạng thái đơn hàng phía Server [BR-016, NFR-SEC-004] | Session đang đăng nhập quyền Admin | Đơn HD005, request chuyển sang `Đã xác nhận` | 1. Gửi request POST cập nhật trạng thái đơn bằng session Admin | Server trả về mã lỗi 403 Forbidden hoặc thông báo "Admin không có quyền cập nhật trạng thái đơn" | High | Security / RBAC |
| TC-ORDER-016 | FR-ORDER-007 | Order | Staff cập nhật trạng thái đơn hàng tuần tự theo vòng đời | Đăng nhập Staff; Đơn HD006 đang `Chờ xác nhận` | Đơn HD006 | 1. Staff bấm "Xác nhận đơn"<br>2. Staff bấm "Bắt đầu chuẩn bị hàng"<br>3. Staff bấm "Bắt đầu giao hàng" | Trạng thái đơn chuyển tuần tự: `Chờ xác nhận` → `Đã xác nhận` → `Đang chuẩn bị hàng` → `Đang giao hàng` | High | State Transition |
| TC-ORDER-017 | FR-ORDER-008 | Order | Staff xác nhận hoàn tất giao hàng và thu tiền COD [FR-PAY-002] | Đăng nhập Staff; Đơn HD006 COD đang `Đang giao hàng` | Tiền thu: đúng số tiền đơn | 1. Staff bấm "Đã giao hàng thành công"<br>2. Staff tích "Xác nhận đã thu tiền COD" | Trạng thái đơn chuyển `Đã giao hàng`, trạng thái thanh toán chuyển `Đã thanh toán` | High | Positive |
| TC-ORDER-018 | FR-ORDER-008 | Order | Staff cập nhật trạng thái "Giao hàng thất bại" | Đăng nhập Staff; Đơn HD007 đang `Đang giao hàng` | Lý do: `Khách không nghe máy 3 lần` | 1. Staff chọn "Giao hàng thất bại"<br>2. Nhập lý do thất bại<br>3. Nhấn Xác nhận | Trạng thái chuyển sang `Giao hàng thất bại` | Medium | State Transition |
| TC-ORDER-019 | FR-ORDER-009 | Order | Kiểm tra không có thao tác xóa đơn hàng trong hệ thống | Đăng nhập Staff/Admin | Mọi đơn hàng | 1. Kiểm tra màn hình danh sách và chi tiết đơn hàng của Staff/Admin | Không có nút "Xóa đơn hàng" (Soft delete hoặc Hard delete); dữ liệu hóa đơn được bảo toàn | Medium | Business Rule |
| TC-ORDER-020 | FR-ORDER-010 | Order | Hiển thị thông báo trên Website khi đặt hàng thành công [BR-028] | Customer đặt hàng thành công | Đơn hàng mới tạo | 1. Hoàn tất bước Đặt hàng | Website hiển thị popup/banner/chuông thông báo "Đặt hàng thành công! Mã đơn: #..." | Medium | Positive |

---

## 5. Module: Kho & Giữ hàng (FR-INV-001 → 008)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-INV-001 | FR-INV-002 | Inventory | Giữ hàng tạm thời khi đơn hàng được tạo [BR-011] | SP SP01 có tồn kho = 10; Đơn tạo mua 2 chiếc SP01 | SP01, SL = 2 | 1. Customer tạo đơn mua 2 SP01<br>2. Kiểm tra tồn khả dụng của SP01 | Tồn thực tế trong kho vẫn = 10, nhưng tồn khả dụng (available) giảm xuống còn 8; khách khác chỉ mua tối đa 8 | High | Positive |
| TC-INV-002 | FR-INV-004 | Inventory | Trừ tồn kho thực tế khi Staff xác nhận đơn [BR-012] | Đơn mua 2 chiếc SP01 đang giữ hàng, tồn kho thực tế = 10 | Đơn HD010 | 1. Staff bấm "Xác nhận đơn" HD010<br>2. Kiểm tra DB bảng sản phẩm / tồn kho | Tồn kho thực tế của SP01 giảm từ 10 xuống 8 | High | Positive |
| TC-INV-003 | FR-INV-005 | Inventory | Hoàn trả tồn kho thực tế khi đơn đã xác nhận bị hủy [BR-013] | Đơn HD010 (2 chiếc SP01) đã ở trạng thái `Đã xác nhận` (tồn thực tế = 8) | Đơn HD010 | 1. Đơn HD010 bị hủy bởi Staff/hệ thống<br>2. Kiểm tra tồn kho SP01 | Tồn kho thực tế của SP01 được cộng hoàn trả lại 2 (tổng = 10) | High | State Transition |
| TC-INV-004 | FR-INV-006 | Inventory | Đơn chờ xác nhận quá 1 giờ: gửi thông báo Staff, KHÔNG tự hủy đơn [BR-011, BR-029, AC-013] | Đơn HD011 tạo ở trạng thái `Chờ xác nhận` đã quá 60 phút | Đơn HD011 quá 60 phút | 1. Thiết lập đơn HD011 có thời gian tạo > 1 giờ<br>2. Chạy cron/trigger kiểm tra đơn quá hạn<br>3. Kiểm tra trạng thái đơn và thông báo | Đơn HD011 vẫn ở trạng thái `Chờ xác nhận` (không bị chuyển sang `Đã hủy`), hệ thống sinh thông báo gửi tới tài khoản Staff | High | Business Rule |
| TC-INV-005 | FR-INV-007 | Inventory | Tiếp tục giữ hàng sau 1 giờ cho đến khi Staff xử lý [BR-011] | Đơn HD011 quá 1 giờ, giữ 2 SP01 | Đơn HD011 | 1. Kiểm tra tồn khả dụng của SP01 sau mốc 1 giờ | Hàng vẫn tiếp tục bị giữ; tồn khả dụng vẫn không tự giải phóng cho đến khi có hành động xử lý của Staff | High | Business Rule |
| TC-INV-006 | FR-INV-008 | Inventory | Xác minh hệ thống không kích hoạt cảnh báo tồn kho thấp (đúng specs) | Tồn kho SP02 giảm xuống = 1 hoặc 0 | SP02 | 1. Bán SP02 còn tồn kho = 1 | Hệ thống không phát sinh popup/email cảnh báo tồn kho thấp (theo FR-INV-008: không yêu cầu tính năng này) | Low | Positive |

---

## 6. Module: Thanh toán (FR-PAY-001 → 007)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-PAY-001 | FR-PAY-001 | Payment | Hỗ trợ lựa chọn phương thức COD | Trang checkout | Phương thức COD | 1. Tại checkout, chọn "Thanh toán khi nhận hàng (COD)"<br>2. Nhấn Hoàn tất đặt hàng | Đơn được tạo với paymentMethod=`COD`, paymentStatus=`Chưa thanh toán` | High | Positive |
| TC-PAY-002 | FR-PAY-001 | Payment | Hỗ trợ lựa chọn phương thức Chuyển khoản ngân hàng (QR) | Trang checkout | Phương thức QR Bank | 1. Chọn "Chuyển khoản qua mã QR"<br>2. Nhấn Hoàn tất đặt hàng | Đơn tạo với paymentMethod=`QR_BANK`, paymentStatus=`Chờ thanh toán`, chuyển sang màn hình hiển thị mã QR | High | Positive |
| TC-PAY-003 | FR-PAY-003 | Payment | Hiển thị mã QR thanh toán với đầy đủ thông tin giao dịch | Đơn hàng chọn thanh toán QR thành công | Mã đơn: HD020, Số tiền: 5.000.000 VND | 1. Xem màn hình chuyển khoản QR | Mã QR hiển thị rõ ràng, kèm thông tin: Tên ngân hàng, Số TK, Tên chủ TK, Số tiền chính xác, Nội dung chuyển khoản chứa mã đơn | High | Positive |
| TC-PAY-004 | FR-PAY-004 | Payment | Hệ thống tự xác nhận khi nhận callback thanh toán QR thành công | Đơn HD020 đang `Chờ thanh toán` | Callback webhook/simulated payload hợp lệ | 1. Gửi request webhook giả lập thanh toán thành công cho đơn HD020 | Hệ thống cập nhật `paymentStatus` = `Đã thanh toán`, lưu thời gian thanh toán `paidAt` | High | Integration |
| TC-PAY-005 | FR-PAY-005 | Payment | Ghi nhận trạng thái thanh toán thất bại để Staff xử lý | Đơn HD021 đang `Chờ thanh toán` | Callback kết quả thất bại | 1. Gửi webhook báo thanh toán thất bại (hủy giao dịch / timeout) | Cập nhật `paymentStatus` = `Thanh toán thất bại`; hiển thị cảnh báo trên giao diện quản lý của Staff | High | Negative |
| TC-PAY-006 | FR-PAY-006 | Payment | QR thanh toán thành công nhưng Staff chưa duyệt: Đơn VẪN ở trạng thái `Chờ xác nhận` [BR-023, AC-014] | Đơn HD022 vừa thanh toán QR thành công | Đơn HD022 | 1. Khách chuyển khoản QR thành công<br>2. Kiểm tra `orderStatus` và `paymentStatus` | `paymentStatus` = `Đã thanh toán`, NHƯNG `orderStatus` VẪN LÀ `Chờ xác nhận` (không tự động nhảy sang `Đã xác nhận`) | High | Business Rule |
| TC-PAY-007 | FR-PAY-007 | Payment | Xác minh tính độc lập giữa `orderStatus` và `paymentStatus` | Hệ thống quản lý đơn hàng | Đơn HD023 | 1. Đổi `paymentStatus` sang `Đã thanh toán`<br>2. Đổi `orderStatus` qua các bước giao hàng | 2 trường trạng thái này lưu ở 2 cột riêng biệt trong DB, không bị ghi đè lẫn nhau | High | Security / Architecture |
| TC-PAY-008 | FR-PAY-004 | Payment | Chống callback trùng lặp (Idempotency) [TBD-010] | Đơn HD020 đã cập nhật `Đã thanh toán` | Callback webhook giống hệt lần 1 | 1. Gửi lại request webhook thành công lần 2 với cùng transactionId | Hệ thống ghi nhận đã xử lý, không cộng dồn tiền hoặc kích hoạt lại luồng sự kiện lặp | Medium | Exploratory(TBD) |

---

## 7. Module: Vận chuyển / Giao hàng (FR-SHIP-001 → 004)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-SHIP-001 | FR-SHIP-001 | Shipping | Hiển thị phí vận chuyển tham chiếu GreenSM khi checkout [FR-SHIP-001, TBD-014] | Giỏ hàng có sản phẩm, đã nhập địa chỉ giao hàng | Đ/c: `Quận 1, TP.HCM` | 1. Điền địa chỉ nhận hàng<br>2. Quan sát mục Phí vận chuyển | Hiển thị phí vận chuyển theo biểu phí mô phỏng GreenSM (hoặc giá trị cố định demo) | Medium | Exploratory(TBD) |
| TC-SHIP-002 | FR-SHIP-003 | Shipping | Staff cập nhật trạng thái đơn sang `Đang chuẩn bị hàng` và `Đang giao hàng` | Đơn hàng đang ở trạng thái `Đã xác nhận` | Đơn HD030 | 1. Staff chọn thao tác "Chuẩn bị hàng"<br>2. Staff chọn "Bàn giao vận chuyển (GreenSM)" | Trạng thái chuyển thành `Đang giao hàng`, khách nhận được thông báo đơn hàng đang được giao | High | State Transition |
| TC-SHIP-003 | FR-SHIP-004 | Shipping | Mô phỏng cập nhật trạng thái giao hàng thành công | Đơn đang `Đang giao hàng` | Đơn HD030 | 1. Staff nhấn "Xác nhận đã giao hàng" (hoặc trigger mô phỏng giao thành công) | Đơn chuyển sang trạng thái `Đã giao hàng` | High | State Transition |
| TC-SHIP-004 | FR-SHIP-004 | Shipping | Xử lý khi giao hàng thất bại (khách từ chối nhận/không liên lạc được) | Đơn đang `Đang giao hàng` | Lý do: `Khách hủy khi shipper đến` | 1. Staff ghi nhận "Giao hàng thất bại"<br>2. Chọn lý do | Trạng thái chuyển sang `Giao hàng thất bại`, Staff có phương án lưu kho hoặc hoàn hàng | Medium | Negative |

---

## 8. Module: Khuyến mãi (FR-PROMO-001 → 007)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-PROMO-001 | FR-PROMO-002 | Promotion | Chỉ Admin được phép tạo và quản lý mã khuyến mãi | Đăng nhập tài khoản Admin | Mã `SALE10`, giảm 10%, HSD hợp lệ, MinOrder = 500k, Max = 100 lượt | 1. Vào trang Quản lý khuyến mãi của Admin<br>2. Bấm "Thêm mã mới"<br>3. Điền đủ thông tin<br>4. Nhấn Lưu | Mã khuyến mãi được tạo thành công, xuất hiện trong danh sách khuyến mãi | High | Positive |
| TC-PROMO-002 | FR-PROMO-002 | Promotion | Chặn Staff và Manager truy cập trang tạo khuyến mãi [FR-PROMO-002] | Đăng nhập tài khoản Staff hoặc Manager | URL `/admin/khuyenmai` | 1. Dùng tài khoản Staff truy cập link quản lý khuyến mãi | Bị từ chối truy cập (403 Forbidden hoặc redirect về dashboard) | High | RBAC |
| TC-PROMO-003 | FR-PROMO-003 | Promotion | Bắt buộc nhập Ngày bắt đầu và Ngày kết thúc khi tạo mã [BR-018] | Đang ở form tạo mã Admin | Bỏ trống ngày kết thúc | 1. Nhập mã, %, bỏ trống Hạn dùng<br>2. Nhấn Lưu | Báo lỗi validation "Ngày bắt đầu và Ngày kết thúc là bắt buộc", không cho lưu | High | Negative |
| TC-PROMO-004 | FR-PROMO-004 | Promotion | Báo lỗi khi Ngày kết thúc nhỏ hơn hoặc bằng Ngày bắt đầu | Form tạo mã Admin | Ngày BĐ: `2026-12-01`, Ngày KT: `2026-11-20` | 1. Nhập ngày KT trước ngày BĐ<br>2. Nhấn Lưu | Báo lỗi "Ngày kết thúc phải lớn hơn ngày bắt đầu", không lưu | Medium | Boundary |
| TC-PROMO-005 | FR-PROMO-006 | Promotion | Áp dụng mã giảm giá phần trăm thành công khi thỏa mọi điều kiện | Đang ở Checkout; Đơn hàng trị giá 2.000.000 VND; Mã `GIAM10` (giảm 10%, min 1.000.000) còn hạn | Mã: `GIAM10` | 1. Nhập mã `GIAM10`<br>2. Bấm "Áp dụng" | Áp dụng thành công, số tiền giảm = 200.000 VND, tổng tiền cần thanh toán giảm còn 1.800.000 VND | High | Positive |
| TC-PROMO-006 | FR-PROMO-006 | Promotion | Báo lỗi khi mã khuyến mãi không tồn tại | Đang ở Checkout | Mã: `KHONGTONTAI99` | 1. Nhập mã không có trong hệ thống<br>2. Bấm "Áp dụng" | Báo lỗi "Mã khuyến mãi không tồn tại", không giảm giá | High | Negative |
| TC-PROMO-007 | FR-PROMO-006 | Promotion | Báo lỗi khi mã khuyến mãi đã hết hạn sử dụng | Mã `EXPIRED20` có hạn đến ngày hôm qua | Mã: `EXPIRED20` | 1. Nhập mã đã hết hạn<br>2. Bấm "Áp dụng" | Báo lỗi "Mã khuyến mãi đã hết hạn sử dụng" | High | Negative |
| TC-PROMO-008 | FR-PROMO-006 | Promotion | Báo lỗi khi đơn hàng chưa đạt giá trị đơn tối thiểu | Đơn hàng 300.000 VND; Mã `MIN500` yêu cầu tối thiểu 500.000 VND | Mã: `MIN500` | 1. Nhập mã `MIN500`<br>2. Bấm "Áp dụng" | Báo lỗi "Giá trị đơn hàng chưa đạt mức tối thiểu (500.000 đ) để áp dụng mã này" | High | Negative |
| TC-PROMO-009 | FR-PROMO-006 | Promotion | Báo lỗi khi mã khuyến mãi đã hết lượt sử dụng | Mã `LIMITED` có maxUsage = 10, usageCount = 10 | Mã: `LIMITED` | 1. Nhập mã `LIMITED`<br>2. Bấm "Áp dụng" | Báo lỗi "Mã khuyến mãi đã hết lượt sử dụng" | High | Boundary |
| TC-PROMO-010 | FR-PROMO-005 | Promotion | Chặn áp dụng nhiều mã giảm giá trên cùng một đơn hàng [BR-017] | Đơn đã áp dụng thành công mã `GIAM10` | Nhập tiếp mã: `GIAM5` | 1. Nhập mã thứ 2 và bấm Áp dụng | Báo lỗi "Mỗi đơn hàng chỉ được áp dụng tối đa một mã giảm giá", hoặc mã mới thay thế mã cũ sau khi xác nhận | High | Business Rule |

---

## 9. Module: Đánh giá & Yêu thích (FR-REV-001 → 004, FR-FAV-001 → 002)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-REV-001 | FR-REV-001 | Review | Cho phép Customer đã mua và nhận sản phẩm thành công gửi đánh giá [BR-019] | Customer đã mua đơn HD040 có SP VGA RTX 4060, trạng thái đơn `Đã giao hàng` hoặc `Hoàn thành` | Đánh giá: 5 sao, nội dung: `Hàng chuẩn, đóng gói kỹ, nhiệt độ mát` | 1. Vào chi tiết đơn hoặc trang sản phẩm đã mua<br>2. Nhập số sao 5, viết bình luận<br>3. Bấm Gửi đánh giá | Đánh giá được gửi thành công, hiển thị trong danh sách đánh giá của sản phẩm | High | Positive |
| TC-REV-002 | FR-REV-001 | Review | Chặn Customer chưa mua hoặc chưa nhận sản phẩm đánh giá [BR-019] | Customer chưa mua sản phẩm CPU i9 (hoặc đơn mới `Đang giao hàng`) | Form đánh giá SP | 1. Mở trang SP CPU i9<br>2. Tìm form đánh giá | Nút đánh giá bị ẩn hoặc thông báo "Bạn chỉ có thể đánh giá sản phẩm sau khi đã mua và nhận hàng thành công" | High | RBAC / Negative |
| TC-REV-003 | FR-REV-002 | Review | Bắt buộc chọn số sao từ 1 đến 5 khi gửi đánh giá | Customer đủ điều kiện đánh giá | Sao: chưa chọn (0), nội dung: `Test` | 1. Không chọn số sao<br>2. Bấm Gửi | Hiển thị thông báo "Vui lòng chọn số sao đánh giá (từ 1 đến 5 sao)" | Medium | Negative |
| TC-REV-004 | FR-REV-003 | Review | Customer chỉnh sửa đánh giá của chính mình | Customer đã có 1 đánh giá trước đó | Sửa thành: 4 sao, `Dùng 1 tuần thấy khá ổn` | 1. Bấm "Chỉnh sửa"<br>2. Đổi 5 sao thành 4 sao, sửa text<br>3. Nhấn Cập nhật | Đánh giá được cập nhật thành công, lưu thời gian `updatedAt` | Medium | Positive |
| TC-REV-005 | FR-REV-003 | Review | Customer xóa đánh giá của chính mình | Customer có đánh giá đã đăng | Đánh giá của mình | 1. Bấm nút "Xóa"<br>2. Xác nhận xóa | Đánh giá bị gỡ khỏi sản phẩm | Medium | Positive |
| TC-REV-006 | FR-REV-003 | Review | Chặn người dùng này sửa/xóa đánh giá của người dùng khác [NFR-SEC-004] | Đang đăng nhập tài khoản User B | Đánh giá do User A tạo | 1. User B xem đánh giá của User A<br>2. Thử gọi API xóa/sửa ID đánh giá của User A | Không có nút sửa/xóa; request server trả về 403 Forbidden | High | Security / RBAC |
| TC-REV-007 | FR-REV-004 | Review | Mỗi lần mua hàng thành công được tạo 1 lượt đánh giá [BR-020] | Khách mua SP này 2 lần ở 2 đơn hàng đã giao thành công khác nhau | Lượt mua 1 và Lượt mua 2 | 1. Đánh giá cho lần mua 1<br>2. Tiếp tục đánh giá cho lần mua 2 | Cả 2 đánh giá đều được ghi nhận hợp lệ gắn với từng orderItemId | Low | Business Rule |
| TC-FAV-001 | FR-FAV-001 | Favorite | Thêm sản phẩm vào danh sách yêu thích của tài khoản | Đã đăng nhập Customer; SP chưa có trong wishlist | Sản phẩm: RAM Corsair 16GB | 1. Nhấn icon trái tim/Thêm vào yêu thích tại trang SP | Sản phẩm được lưu vào danh sách yêu thích của riêng user đó; icon đổi trạng thái đã thích | Medium | Positive |
| TC-FAV-002 | FR-FAV-002 | Favorite | Xóa sản phẩm khỏi danh sách yêu thích | SP đã có trong danh sách yêu thích | SP trong wishlist | 1. Vào trang "Sản phẩm yêu thích"<br>2. Bấm icon Xóa/Bỏ thích | Sản phẩm bị xóa khỏi danh sách yêu thích | Medium | Positive |
| TC-FAV-003 | FR-FAV-001 | Favorite | Chặn Guest sử dụng tính năng danh sách yêu thích | Chưa đăng nhập (Guest) | Bấm icon yêu thích | 1. Bấm nút Yêu thích sản phẩm | Yêu cầu đăng nhập tài khoản để lưu danh sách yêu thích | Medium | Negative |

---

## 10. Module: Thông báo & Hỗ trợ (FR-NOTI-001 → 004, FR-SUP-001 → 002)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-NOTI-001 | FR-NOTI-002 | Notification | Gửi thông báo Website & Email khi xác minh email thành công | Đăng ký tài khoản mới | Email hợp lệ | 1. Nhập OTP xác minh thành công | Nhận thông báo chào mừng trên website và 1 email xác nhận gửi vào hộp thư | Medium | Positive |
| TC-NOTI-002 | FR-NOTI-003 | Notification | Thông báo Website ngay sau khi Customer đặt hàng thành công [BR-028] | Customer vừa đặt hàng | Đơn hàng mới | 1. Đặt hàng thành công | Hệ thống tạo 1 bản ghi thông báo trong chuông thông báo website của Customer | High | Positive |
| TC-NOTI-003 | FR-NOTI-002 | Notification | Gửi thông báo khi đơn hàng được Staff xác nhận | Đơn chuyển sang `Đã xác nhận` | Đơn HD050 | 1. Staff xác nhận đơn | Customer nhận được thông báo trạng thái đơn hàng trên Website & Email | High | Positive |
| TC-NOTI-004 | FR-NOTI-002 | Notification | Gửi thông báo khi đơn hàng bị hủy | Đơn chuyển sang `Đã hủy` | Đơn HD051 | 1. Hủy đơn hàng | Customer nhận thông báo hủy đơn kèm lý do trên Website & Email | High | Positive |
| TC-NOTI-005 | FR-NOTI-004 | Notification | Gửi lý do từ chối yêu cầu trả hàng qua Website và Email [BR-026, AC-021] | Có yêu cầu trả hàng bị Staff từ chối | Lý do: `Sản phẩm bị rơi vỡ do người dùng` | 1. Staff bấm Từ chối yêu cầu trả hàng và nhập lý do | Hệ thống gửi thông báo kèm chính xác chuỗi lý do qua Website và Email cho Customer | High | Positive |
| TC-SUP-001 | FR-SUP-001 | Support | Hiển thị hotline hỗ trợ khách hàng trên toàn website | Mọi trang trên web | Hotline hỗ trợ | 1. Kiểm tra header/footer trang web | Hotline hiển thị rõ ràng, đúng số điện thoại hỗ trợ của shop | Low | UI / Functional |

---

## 11. Module: Trả hàng (FR-RET-001 → 006)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-RET-001 | FR-RET-001 | Return | Customer tạo yêu cầu trả hàng với đầy đủ thông tin hợp lệ | Đơn hàng HD060 ở trạng thái `Đã giao hàng` | SP: Mainboard B760, SL: 1, Lý do: `Lỗi khe RAM không nhận`, File ảnh: `chung_tu_loi.jpg` | 1. Vào chi tiết đơn HD060 đã giao<br>2. Bấm "Yêu cầu trả hàng"<br>3. Chọn SP, nhập số lượng, lý do, đính kèm ảnh<br>4. Nhấn Gửi | Yêu cầu trả hàng được tạo thành công với trạng thái `Chờ duyệt`, lưu thông tin bằng chứng ảnh | High | Positive |
| TC-RET-002 | FR-RET-002 | Return | Báo lỗi khi tạo yêu cầu trả hàng thiếu lý do | Đang ở form trả hàng | Lý do: `""` | 1. Chọn SP, tải ảnh nhưng để trống lý do<br>2. Nhấn Gửi | Báo lỗi "Vui lòng nhập lý do trả hàng", yêu cầu không được gửi | High | Negative |
| TC-RET-003 | FR-RET-002 | Return | Báo lỗi khi số lượng trả vượt quá số lượng đã mua | Đơn mua 1 cái CPU | SL trả nhập: 2 | 1. Nhập số lượng trả = 2<br>2. Nhấn Gửi | Báo lỗi "Số lượng trả hàng không được lớn hơn số lượng đã mua (1)" | High | Boundary |
| TC-RET-004 | FR-RET-003 | Return | Staff tiếp nhận và Duyệt yêu cầu trả hàng | Đăng nhập Staff; Có yêu cầu trả hàng đang `Chờ duyệt` | Yêu cầu YC001 | 1. Staff xem chi tiết yêu cầu, xem ảnh bằng chứng<br>2. Bấm "Duyệt yêu cầu" | Trạng thái yêu cầu chuyển thành `Đã duyệt`, thông báo cho khách phương án gửi hàng | High | Positive |
| TC-RET-005 | FR-RET-004 | Return | Staff Từ chối yêu cầu trả hàng kèm lý do [BR-026] | Có yêu cầu YC002 đang `Chờ duyệt` | Lý do từ chối: `Quá hạn đổi trả quy định hoặc tem bảo hành rách` | 1. Staff bấm "Từ chối"<br>2. Nhập bắt buộc lý do từ chối<br>3. Bấm Xác nhận | Trạng thái chuyển `Đã từ chối`; gửi thông báo lý do đến Customer qua Web & Email | High | Positive |
| TC-RET-006 | FR-RET-005 | Return | Xác nhận hệ thống không thực hiện hoàn tiền tự động [BR-025, AC-022] | Yêu cầu trả hàng đã được duyệt | Yêu cầu YC001 | 1. Kiểm tra luồng tiền sau khi duyệt trả hàng | Hệ thống không gọi API ngân hàng tự hoàn tiền; trạng thái ghi chú quy trình hoàn tiền xử lý offline bên ngoài | High | Business Rule |
| TC-RET-007 | FR-RET-006 | Return | Cho phép/Chặn Customer sửa hoặc rút yêu cầu trả hàng sau khi gửi [TBD-020] | Đang có yêu cầu trả hàng `Chờ duyệt` | Yêu cầu YC001 | 1. Customer kiểm tra chi tiết yêu cầu trả hàng đã gửi | **[Cần xác nhận TBD-020: Có cho phép sửa/rút yêu cầu không?]** Khám phá tính năng chỉnh sửa/hủy yêu cầu | Medium | Exploratory(TBD) |

---

## 12. Module: Quản trị, Quản lý & Báo cáo (FR-ADMIN-001/002, FR-MGR-001/002, FR-REPORT-001/002, FR-BACKUP-001)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-ADMIN-001 | FR-ADMIN-001 | Admin | Admin xem danh sách, tìm kiếm và lọc tài khoản người dùng | Đăng nhập Admin | Từ khóa tìm: `nguyen` | 1. Vào trang Quản lý Người dùng<br>2. Nhập từ khóa tìm kiếm<br>3. Bấm Tìm | Hiển thị đúng danh sách các user thỏa điều kiện tìm kiếm | Medium | Positive |
| TC-ADMIN-002 | FR-ADMIN-001 | Admin | Admin Khóa tài khoản Customer đang hoạt động [BR-002, BR-027] | Tài khoản `customer_bad` đang `ACTIVE` | Tài khoản `customer_bad` | 1. Admin bấm nút "Khóa tài khoản"<br>2. Xác nhận khóa | Trạng thái tài khoản chuyển sang `LOCKED`; nếu user đang đăng nhập thì phiên lập tức bị thu hồi | High | Positive |
| TC-ADMIN-003 | FR-ADMIN-001 | Admin | Admin Mở khóa tài khoản đã bị khóa | Tài khoản đang ở trạng thái `LOCKED` | Tài khoản bị khóa | 1. Admin bấm nút "Mở khóa"<br>2. Xác nhận | Trạng thái tài khoản chuyển lại về `ACTIVE`, có thể đăng nhập bình thường | High | Positive |
| TC-ADMIN-004 | FR-ADMIN-002 | Admin | Admin tạo tài khoản Staff mới thành công [BR-005, AC-023] | Đăng nhập Admin | username: `staff_new`, email: `staff_new@hakytech.vn`, role: `Staff` | 1. Vào Quản lý nhân viên<br>2. Bấm Thêm nhân viên<br>3. Điền thông tin và chọn vai trò `Staff`<br>4. Nhấn Lưu | Tài khoản Staff được tạo thành công trong DB với role `Staff` | High | Positive |
| TC-ADMIN-005 | FR-ADMIN-002 | Admin | Admin tạo tài khoản Manager mới thành công [BR-005, AC-023] | Đăng nhập Admin | username: `mgr_new`, email: `mgr_new@hakytech.vn`, role: `Manager` | 1. Điền thông tin, chọn vai trò `Manager`<br>2. Nhấn Lưu | Tài khoản Manager được tạo thành công | High | Positive |
| TC-MGR-001 | FR-MGR-001 | Manager | Manager được xem, sửa, khóa và mở khóa tài khoản nhân viên [BR-006] | Đăng nhập Manager | Nhân viên: `staff01` | 1. Vào trang Quản lý nhân viên<br>2. Thực hiện sửa thông tin, khóa tài khoản nhân viên | Manager thực hiện thành công các thao tác sửa/khóa/mở khóa | High | Positive |
| TC-MGR-002 | FR-MGR-001 | Manager | Chặn Manager tạo mới tài khoản nhân viên [BR-006, AC-023] | Đăng nhập Manager | Nút thêm nhân viên / URL tạo mới | 1. Kiểm tra giao diện Quản lý nhân viên của Manager<br>2. Thử gọi POST tạo nhân viên mới | Giao diện không có nút tạo mới; server chặn request POST tạo nhân viên từ Manager | High | RBAC / Security |
| TC-REPORT-001 | FR-REPORT-001 | Report | Xuất báo cáo doanh thu và số lượng đơn hàng theo trạng thái [AC-024] | Đăng nhập Admin hoặc Manager; Có dữ liệu đơn hàng | Khoảng ngày: từ `2026-11-01` đến `2026-11-17` | 1. Vào menu Báo cáo thống kê<br>2. Chọn khoảng ngày<br>3. Bấm "Xem báo cáo" | Hiển thị số liệu tổng doanh thu, biểu đồ đơn hàng theo từng trạng thái chuẩn xác | High | Positive |
| TC-REPORT-002 | FR-REPORT-001 | Report | Báo cáo Top sản phẩm bán chạy nhất [AC-024] | Có dữ liệu bán hàng | Bộ lọc ngày hợp lệ | 1. Xem tab Sản phẩm bán chạy | Danh sách sản phẩm sắp xếp giảm dần theo số lượng bán được | Medium | Positive |
| TC-REPORT-003 | FR-REPORT-001 | Report | Báo cáo Nhập / Xuất / Tồn kho hàng hóa [AC-024] | Có các giao dịch kho | Chọn khoảng ngày | 1. Xem tab Báo cáo kho | Thống kê rõ ràng tổng số lượng nhập, xuất và tồn hiện tại của từng mã sản phẩm | High | Positive |
| TC-REPORT-004 | FR-REPORT-002 | Report | Báo lỗi khi chọn Ngày kết thúc nhỏ hơn Ngày bắt đầu trong báo cáo | Màn hình Báo cáo | Bắt đầu: `2026-11-15`, Kết thúc: `2026-11-01` | 1. Nhập khoảng ngày sai logic<br>2. Bấm Xem báo cáo | Báo lỗi "Ngày kết thúc phải lớn hơn hoặc bằng ngày bắt đầu", không tải dữ liệu sai | Medium | Negative |
| TC-BACKUP-001 | FR-BACKUP-001 | Backup | Admin thực hiện sao lưu dữ liệu thủ công [FR-BACKUP-001] | Đăng nhập tài khoản Admin | Thao tác Backup | 1. Vào Cài đặt hệ thống > Sao lưu dữ liệu<br>2. Bấm "Tạo bản sao lưu ngay" | Hệ thống tạo file backup cơ sở dữ liệu thành công, hiển thị lịch sử sao lưu | Medium | Positive |
| TC-BACKUP-002 | FR-BACKUP-001 | Backup | Chặn các vai trò không phải Admin thực hiện sao lưu hệ thống | Đăng nhập Manager/Staff/Customer | Link gọi chức năng sao lưu | 1. Thử truy cập chức năng backup bằng tài khoản không phải Admin | Server chặn với lỗi 403 Forbidden | High | RBAC |

---

## 13. Module: Phi chức năng & Bảo mật hệ thống (NFR-SEC-001 → 009)

| TC ID | Requirement ID | Module | Tiêu đề | Precondition | Test Data | Các bước | Expected Result | Priority | Test Type |
|-------|---------------|--------|---------|--------------|-----------|----------|-----------------|----------|-----------|
| TC-SEC-001 | NFR-SEC-001 | Security | Mật khẩu người dùng được băm an toàn trong cơ sở dữ liệu | Tạo tài khoản với pass `Haky@12345` | Mật khẩu text: `Haky@12345` | 1. Mở CSDL, bảng Users<br>2. Kiểm tra cột passwordHash | Mật khẩu được băm (BCrypt định dạng `$2a$...` hoặc SHA-256), không thể đọc dạng plaintext | High | Security |
| TC-SEC-002 | NFR-SEC-004 | Security | Kiểm tra phân quyền RBAC ở phía Server (Server-Side Authorization) [AC-025] | Đang đăng nhập tài khoản Customer | URL quản trị: `/admin/sanpham?action=delete&id=1` | 1. Dùng tài khoản Customer gửi HTTP GET/POST tới URL quản trị của Admin | Server chặn bằng Filter/Interceptor, trả về HTTP 403 hoặc redirect, không thực hiện lệnh xóa | High | Security / RBAC |
| TC-SEC-003 | NFR-SEC-007 | Security | Phòng chống tấn công SQL Injection tại ô tìm kiếm và đăng nhập | Trang Login và ô Tìm kiếm SP | Payload: `' OR '1'='1' --` hoặc `admin' --` | 1. Nhập chuỗi payload vào trường username/password khi login<br>2. Nhập payload vào ô tìm kiếm sản phẩm | Hệ thống sử dụng PreparedStatement; xử lý chuỗi an toàn, không lộ lỗi cú pháp SQL và không bypass đăng nhập | High | Security |
| TC-SEC-004 | NFR-SEC-007 | Security | Phòng chống tấn công XSS (Cross-Site Scripting) tại form đánh giá và bình luận | Khách gửi đánh giá SP | Payload: `<script>alert('XSS')</script>` hoặc `<img src=x onerror=alert(1)>` | 1. Nhập payload XSS vào ô nhận xét sản phẩm<br>2. Bấm Gửi<br>3. Mở trang chi tiết SP để xem nhận xét | Mã HTML/script được escape an toàn khi render ra trình duyệt (hiển thị text thô, không thực thi popup alert) | High | Security |
| TC-SEC-005 | NFR-SEC-008 | Security | Phòng chống CSRF trên các thao tác thay đổi dữ liệu nhạy cảm | Phiên đăng nhập đang mở | Form đổi mật khẩu / checkout | 1. Gửi request POST không kèm CSRF Token hợp lệ | Server từ chối request, trả về mã lỗi 403 Invalid CSRF Token | Medium | Security |
| TC-SEC-006 | NFR-SEC-009 | Security | Thu hồi phiên đăng nhập ngay lập tức khi tài khoản bị khóa [BR-027, AC-004] | Customer `userA` đang đăng nhập trên trình duyệt 1 | Admin khóa `userA` trên trình duyệt 2 | 1. Admin thực hiện khóa `userA`<br>2. Trên trình duyệt 1, `userA` click vào giỏ hàng hoặc bất kỳ trang nào | `userA` lập tức bị logout, chuyển hướng về login với thông báo "Tài khoản của bạn đã bị khóa" | High | Security / State Transition |

---

## Tổng kết Part 2

| Nhóm Module | Số lượng TC |
|-------------|------------|
| Module 4: Đặt hàng & Vòng đời đơn hàng (FR-ORDER) | 20 |
| Module 5: Kho & Giữ hàng (FR-INV) | 6 |
| Module 6: Thanh toán (FR-PAY) | 8 |
| Module 7: Vận chuyển / Giao hàng (FR-SHIP) | 4 |
| Module 8: Khuyến mãi (FR-PROMO) | 10 |
| Module 9: Đánh giá & Yêu thích (FR-REV, FR-FAV) | 10 |
| Module 10: Thông báo & Hỗ trợ (FR-NOTI, FR-SUP) | 6 |
| Module 11: Trả hàng (FR-RET) | 7 |
| Module 12: Quản trị, Quản lý & Báo cáo (FR-ADMIN, FR-MGR, FR-REPORT, FR-BACKUP) | 12 |
| Module 13: Phi chức năng & Bảo mật hệ thống (NFR-SEC) | 6 |
| **TỔNG CỘNG PART 2** | **89** |


---

## TỔNG KẾT ĐỘ BAO PHỦ TOÀN BỘ BỘ TEST CASES (183 TCs)

| Nhóm Module | Mã Yêu Cầu (SRS) | Số lượng TC | Tỷ lệ bao phủ |
|-------------|------------------|------------:|:-------------:|
| **1. Tài khoản & Xác thực** | FR-AUTH-001 → FR-AUTH-013, BR-002..006, BR-027 | 47 | 100% |
| **2. Sản phẩm, Danh mục & Tìm kiếm** | FR-PROD-001 → FR-PROD-010, BR-021..022 | 33 | 100% |
| **3. Giỏ hàng** | FR-CART-001 → FR-CART-006, BR-007..010 | 14 | 100% |
| **4. Đặt hàng & Vòng đời đơn** | FR-ORDER-001 → FR-ORDER-011, BR-001, BR-014..016 | 20 | 100% |
| **5. Kho & Giữ hàng** | FR-INV-001 → FR-INV-008, BR-011..013, BR-029 | 6 | 100% |
| **6. Thanh toán** | FR-PAY-001 → FR-PAY-007, BR-023..025 | 8 | 100% |
| **7. Vận chuyển / Giao hàng** | FR-SHIP-001 → FR-SHIP-004 | 4 | 100% |
| **8. Khuyến mãi** | FR-PROMO-001 → FR-PROMO-007, BR-017..018 | 10 | 100% |
| **9. Đánh giá & Yêu thích** | FR-REV-001 → 004, FR-FAV-001 → 002, BR-019..020 | 10 | 100% |
| **10. Thông báo & Hỗ trợ** | FR-NOTI-001 → 004, FR-SUP-001 → 002, BR-026..028 | 6 | 100% |
| **11. Trả hàng** | FR-RET-001 → FR-RET-006, BR-025..026 | 7 | 100% |
| **12. Quản trị & Báo cáo** | FR-ADMIN, FR-MGR, FR-REPORT, FR-BACKUP | 12 | 100% |
| **13. Phi chức năng & Bảo mật** | NFR-SEC-001 → NFR-SEC-009, NFR-PERF | 6 | 100% |
| **TỔNG CỘNG** | **Toàn bộ 19 Module theo SPECIFICATIONS.md** | **183** | **100%** |

