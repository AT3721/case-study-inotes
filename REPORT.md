# 📊 BÁO CÁO TỔNG THỂ — DỰ ÁN i-NOTES

> **Ngày lập:** 13/08/2026
> **Phạm vi:** Review toàn bộ code + kiến trúc + các giai đoạn cải tiến đã triển khai

---

## 1. TỔNG QUAN DỰ ÁN

| Thông tin | Mô tả |
|-----------|-------|
| **Tên** | i-Notes — Web quản lý ghi chú cá nhân |
| **Ngôn ngữ** | Java 17 |
| **Nền tảng web** | Jakarta Servlet 6.0 + JSP/JSTL |
| **Cơ sở dữ liệu** | MySQL (JDBC thuần → nâng cấp HikariCP) |
| **Build tool** | Gradle 8.8 (WAR) |
| **Framework** | Không (MVC thuần tay) |

**Chức năng chính:**
- Đăng ký / Đăng nhập / Đăng xuất
- CRUD ghi chú (Note) theo người dùng
- CRUD danh mục (Category/NoteType) theo người dùng
- Tìm kiếm ghi chú theo tiêu đề + danh mục
- Phân quyền: AuthFilter bảo vệ `/admin/*`

---

## 2. TÓM TẮT CÁC GIAI ĐOẠN ĐÃ THỰC HIỆN

| Giai đoạn | Nội dung | Trạng thái |
|-----------|----------|------------|
| **1 — Bug fixes** | Sửa 404 redirect, import thừa, colspan sai | ✅ Hoàn tất |
| **2 — Bảo mật** | BCrypt hash password, chống XSS, UNIQUE constraint, schema.sql | ✅ Hoàn tất |
| **3 — Kiến trúc** | HikariCP, tách DAO, tầng Service, ServiceException, AuthUtil | ✅ Hoàn tất |
| **Views review** | Sửa lỗi hiển thị errorMsg, mất dữ liệu form, nút điều hướng sai | ✅ Hoàn tất |

---

## 3. CHI TIẾT THAY ĐỔI THEO GIAI ĐOẠN

### 3.1 Giai đoạn 1 — Sửa Bug (⚠️ Ảnh hưởng trực tiếp đến hoạt động)

| # | File | Vấn đề | Đã sửa thành |
|---|------|--------|--------------|
| 1 | `src/main/webapp/index.jsp` | Redirect `"notes"` → 404 (Servlet thật ở `/admin/notes`) | `response.sendRedirect(request.getContextPath() + "/admin/notes")` |
| 2 | `src/main/webapp/login.jsp` | Nút "Back" trỏ `/notes` → 404 | Dùng `${pageContext.request.contextPath}/admin/notes` |
| 3 | `NoteServlet.java` (case view) | Absolute path `/admin/notes` thiếu contextPath, không nhất quán | Thống nhất `sendRedirect("notes")` relative |
| 4 | `CategoryServlet.java` | Import thừa `jakarta.servlet.annotation.WebFilter` | Xóa bỏ |
| 5 | `note-list.jsp` | `colspan="4"` nhưng bảng 5 cột | Sửa `colspan="5"` |

### 3.2 Giai đoạn 2 — Bảo mật (🔒)

| # | File | Thay đổi |
|---|------|----------|
| 1 | `build.gradle` | Thêm `org.mindrot:jbcrypt:0.4` |
| 2 | `UserDAO.java` | `createUser()` hash BCrypt; `authenticate()` dùng `BCrypt.checkpw`; **auto-upgrade** password plain-text cũ khi đăng nhập |
| 3 | `login.jsp` | `${error}` → `<c:out value="${error}"/>` |
| 4 | `register.jsp` | `${error}` → `<c:out value="${error}"/>` |
| 5 | `note-list.jsp` | `${sessionScope.user.username}` → `<c:out>` |
| 6 | `category-list.jsp` | `${sessionScope.errorMsg}` → `<c:out>` |
| 7 | **`src/main/resources/schema.sql` (mới)** | Database `iNotes` utf8mb4; bảng `user` có **UNIQUE(username)**; FK `note_type.user_id` CASCADE; FK `note.type_id` SET NULL; data mẫu `admin / 123456` (BCrypt hash) |

### 3.3 Giai đoạn 3 — Kiến trúc & Chất lượng code (🏗️)

| # | File | Thay đổi |
|---|------|----------|
| 1 | `build.gradle` | Thêm `com.zaxxer:HikariCP:5.1.0` + `junit-platform-launcher` |
| 2 | `DBconnection.java` | Viết lại hoàn toàn: **HikariCP Connection Pool** (max 10, min 2, timeout 30s) — hết mở/đóng Connection mỗi request |
| 3 | **`NoteTypeDAO.java` (mới)** | Tách toàn bộ thao tác category khỏi NoteDAO (SRP) |
| 4 | `NoteDAO.java` | Chỉ còn xử lý Note; ném `ServiceException` thay `printStackTrace()` |
| 5 | `UserDAO.java` | Thống nhất `ServiceException`, try-with-resources cho ResultSet |
| 6 | **`exception/ServiceException.java` (mới)** | RuntimeException thống nhất cho dao/service |
| 7 | **`service/UserService.java` (mới)** | Auth + register (validation chuyển từ servlet vào service) |
| 8 | **`service/NoteService.java` (mới)** | CRUD Note + lấy categories |
| 9 | **`service/NoteTypeService.java` (mới)** | CRUD Category |
| 10 | **`util/AuthUtil.java` (mới)** | `getUserId(req)` — bỏ 3 dòng lặp lại trong mọi controller |
| 11 | `NoteServlet.java` | Dùng NoteService + AuthUtil + bắt ServiceException hiển thị errorMsg |
| 12 | `CategoryServlet.java` | Dùng NoteTypeService + AuthUtil |
| 13 | `LoginServlet.java` | Dùng UserService |
| 14 | `RegisterServlet.java` | Dùng UserService, bắt ServiceException |

### 3.4 Review & Sửa Views (🎨)

| # | File | Thay đổi |
|---|------|----------|
| 1 | `note-form.jsp` | **Thêm hiển thị `errorMsg`** (trước đây set attribute nhưng view không render → người dùng không thấy lỗi) |
| 2 | `NoteServlet.doPost` | Giữ lại dữ liệu nhập (title/content/dueTime) khi forward lại form lỗi — không mất nội dung đã gõ |
| 3 | `note-view.jsp` | Thay `<a class="btn-close">` (sai ngữ nghĩa) bằng nút Back cùng icon |
| 4 | `note-view.jsp` | Xóa nút Back **trùng lặp** (trước đó có 2 nút Back trên 1 trang) |

### 3.5 Phụ trợ

| # | File | Thay đổi |
|---|------|----------|
| 1 | `build.gradle` | Cấu hình `testLogging` hiển thị stdout trong test |
| 2 | **`src/test/java/org/example/dao/PasswordHashTest.java` (mới)** | Unit test đầu tiên — xác minh BCrypt hash trong schema.sql khớp `"123456"` |

### 3.6 Tách cấu trúc JSP — Fragments dùng chung (🧩)

| # | File | Thay đổi |
|---|------|----------|
| 1 | **`WEB-INF/fragments/header.jsp` (mới)** | `<head>` + Bootstrap CSS + mở `<body>` dùng chung; tiêu đề động qua `pageTitle` |
| 2 | **`WEB-INF/fragments/footer.jsp` (mới)** | Bootstrap JS + đóng `</body></html>` dùng chung |
| 3 | `login.jsp`, `register.jsp`, `note-list.jsp`, `category-list.jsp`, `note-form.jsp`, `note-view.jsp` | Bỏ HTML trùng lặp, chuyển sang `<%@ include file="fragments/header.jsp" %>` + `footer.jsp` |
| 4 | `register.jsp` | Bonus UX: giữ lại giá trị username đã nhập khi form lỗi (`${param.username}`) |
| 5 | `src/main/webapp/WEB` (xóa) | File stray sinh ra do lỗi ghi — chứa nội dung category-list cũ nằm ngoài WEB-INF (có thể truy cập trực tiếp) → đã xóa |

### 3.7 Sắp xếp JSP vào thư mục tương ứng (📁)

| # | File | Thay đổi |
|---|------|----------|
| 1 | `login.jsp`, `register.jsp` | Di chuyển → `WEB-INF/views/auth/` |
| 2 | `note-list.jsp`, `note-form.jsp`, `note-view.jsp` | Di chuyển → `WEB-INF/views/admin/notes/` |
| 3 | `category-list.jsp` | Di chuyển → `WEB-INF/views/admin/categories/` |
| 4 | `LoginServlet`, `RegisterServlet`, `NoteServlet`, `CategoryServlet` | Cập nhật đường dẫn `RequestDispatcher` theo vị trí mới (chỉ sửa path, không đổi logic) |
| 5 | `index.jsp` | Giữ nguyên ở `webapp/` root (welcome-file trong `web.xml` trỏ vào đây) |

---

## 4. KIẾN TRÚC HIỆN TẠI

```
i-notes/
├── build.gradle                     (HikariCP, jBCrypt, JUnit 5)
├── src/main/
│   ├── java/org/example/
│   │   ├── controller/              LoginServlet, RegisterServlet, LogoutServlet,
│   │   │                            NoteServlet, CategoryServlet
│   │   ├── service/                 UserService, NoteService, NoteTypeService   ← TẦNG MỚI
│   │   ├── dao/                     UserDAO, NoteDAO, NoteTypeDAO              ← TÁCH SRP
│   │   ├── model/                   User, Note, NoteType
│   │   ├── filter/                  AuthFilter (bảo vệ /admin/*)
│   │   ├── util/                    DBconnection (HikariCP), AuthUtil
│   │   ├── exception/               ServiceException                            ← MỚI
│   │   └── resources/               db.properties, schema.sql                   ← SCHEMA MỚI
│   └── webapp/
│       ├── index.jsp                                                           ← redirect /admin/notes
│       └── WEB-INF/
│           ├── fragments/           header.jsp, footer.jsp                     ← FRAGMENT DÙNG CHUNG
│           ├── views/
│           │   ├── auth/            login.jsp, register.jsp
│           │   └── admin/
│           │       ├── notes/       note-list, note-form, note-view
│           │       └── categories/  category-list
│           └── web.xml
└── src/test/java/org/example/dao/   PasswordHashTest                            ← TEST MỚI
```

**Luồng xử lý:**
```
Browser → Controller (Servlet) → Service → DAO → HikariCP → MySQL
                     ↓
                  JSP Views (WEB-INF, chỉ forward qua Servlet)
```

---

## 5. KẾT QUẢ KIỂM CHỨNG

| Lệnh | Kết quả |
|------|---------|
| `gradlew clean compileJava` | ✅ BUILD SUCCESSFUL |
| `gradlew clean build` | ✅ BUILD SUCCESSFUL (war + test) |
| `gradlew test --tests PasswordHashTest` | ✅ PASSED — hash schema.sql khớp `"123456"` |

---

## 6. THỐNG KÊ THAY ĐỔI

| Loại | Số lượng | Chi tiết |
|------|----------|----------|
| File **tạo mới** | 10 | `NoteTypeDAO`, `ServiceException`, `UserService`, `NoteService`, `NoteTypeService`, `AuthUtil`, `schema.sql`, `PasswordHashTest`, `fragments/header.jsp`, `fragments/footer.jsp` |
| File **sửa đổi** | 15 | build.gradle, DBconnection, UserDAO, NoteDAO, 4 controllers, 7 views JSP (`index`, `login`, `register`, `note-list`, `category-list`, `note-form`, `note-view`) |
| File **xóa** | 1 | `src/main/webapp/WEB` (file stray lộ thiên, là bản category-list cũ ngoài WEB-INF) |

---

## 7. CẢI THIỆN BẢO MẬT ĐÃ ĐẠT ĐƯỢC

| Tiêu chí | Trước | Sau |
|----------|-------|-----|
| Lưu mật khẩu | Plain text ⛔ | BCrypt hash ✅ |
| SQL Injection | Đã dùng PreparedStatement ✅ | Giữ nguyên ✅ |
| XSS | Một số chỗ thiếu `<c:out>` ⚠️ | Bọc đầy đủ ✅ |
| Truy cập chéo user (IDOR) | DAO filter `user_id` ✅ | Giữ nguyên ✅ |
| Race condition username | Không có UNIQUE ⚠️ | UNIQUE constraint + kiểm tra tồn tại ✅ |
| Kết nối DB | Mở mới mỗi request ⛔ | Connection Pool HikariCP ✅ |
| Nuốt lỗi (`printStackTrace`) | Rải rác ⚠️ | `ServiceException` nhất quán ✅ |
| CSRF | Không ⚠️ | Chưa triển khai (khuyến nghị) |

---

## 8. KHUYẾN NGHỊ CÒN LẠI (CHƯA TRIỂN KHAI)

### Ưu tiên cao
- [ ] **CSRF token** cho các form POST (login/register/note/category)
- [ ] **Validate server-side** đầy đủ: độ dài username/password, title/content không rỗng
- [ ] Đưa `db.password` ra biến môi trường, không hardcode `123456`

### Ưu tiên trung bình
- [ ] Thêm `successMsg` flash sau khi thêm/sửa/xóa thành công
- [ ] **Pagination** cho danh sách ghi chú
- [ ] Format `dueTime` đẹp trong `note-list.jsp` (hiện đang raw `2026-08-13 10:00:00.0`)
- [ ] Label thêm `for` attribute (accessibility)
- [ ] Dùng `<c:url>` cho các link relative

### Ưu tiên thấp / Giai đoạn 4
- [ ] Unit test cho Service: `UserServiceTest`, `NoteServiceTest` (validation, mock DAO)
- [ ] Unit test DAO (mock JDBC / Testcontainers)
- [ ] README.md hướng dẫn chạy dự án (import schema.sql, deploy Tomcat, credentials)
- [ ] CI (GitHub Actions): build Gradle tự động

---

## 9. HƯỚNG DẪN CHẠY ỨNG DỤNG

1. **Tạo database:** chạy `src/main/resources/schema.sql` trong MySQL
2. **Cấu hình:** kiểm tra `src/main/resources/db.properties` (url/username/password) khớp máy
3. **Build WAR:** `gradlew clean build`
4. **Deploy:** copy `build/libs/i-notes-1.0-SNAPSHOT.war` vào `webapps/` Tomcat 10.1+
5. **Truy cập:** `http://localhost:8080/i-notes/` → tự redirect `/admin/notes` → đến login
6. **Tài khoản mẫu:** `admin / 123456`