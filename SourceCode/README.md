# Hệ thống Quản lý Siêu thị Mini (Java Swing + JDBC + MySQL)

**Học phần:** Công nghệ Java  
**Đề tài:** Quản lý siêu thị mini (UTC Mart)

## Nhóm thực hiện
1. **Võ Hữu Thịnh** - 26T600573 (Nhóm trưởng)
2. **Nguyễn Trần Nhật Vũ** - 26T600582
3. **Dương Thu Trang** - 26T600577
4. **Nguyễn Tuấn Anh** - 26T600512

## Yêu cầu môi trường
- **JDK:** Java 17 trở lên (khuyên dùng Eclipse Temurin JDK 21 LTS)
- **IDE:** Apache NetBeans 25 (Maven tích hợp sẵn)
- **CSDL:** MySQL / MariaDB (XAMPP)

## Hướng dẫn cài đặt & chạy chương trình

### Bước 1: Tạo cơ sở dữ liệu trên MySQL (XAMPP)
1. Mở **XAMPP Control Panel** và bấm **Start** cho **MySQL** (và Apache nếu dùng phpMyAdmin).
2. Mở phpMyAdmin (`http://localhost/phpmyadmin`) hoặc MySQL CLI, import file:
   `database/quan_ly_sieu_thi_mini.sql`
   File này sẽ tự động tạo database `quan_ly_sieu_thi_mini` gồm **10 bảng** kèm dữ liệu mẫu.

### Bước 2: Mở và chạy bằng Apache NetBeans 25
1. Mở NetBeans 25 → **File → Open Project...** → chọn thư mục `SourceCode`.
2. Nhấn chuột phải vào project → **Build with Dependencies** (hoặc **Clean and Build**) để Maven tải thư viện (`mysql-connector-j`, `flatlaf`, `jfreechart`, `openpdf`, `poi-ooxml`).
3. Nhấn **Run (F6)** để khởi chạy ứng dụng.
4. Nếu MySQL của bạn có mật khẩu hoặc đổi port, nhấn nút **"Cấu hình kết nối MySQL..."** ngay trên màn hình Đăng nhập.

### Hoặc chạy file thực thi `.jar` độc lập
```bash
java -jar target/MiniSupermarket-1.0.0.jar
```

## Tài khoản đăng nhập mẫu
| Tên đăng nhập | Mật khẩu | Vai trò | Nhân viên |
| :--- | :--- | :--- | :--- |
| `admin` | `123456` | `ADMIN` (Quản trị viên) | Nguyễn Trần Nhật Vũ |
| `trang` | `123456` | `ADMIN` (Quản trị viên) | Dương Thu Trang |
| `thinh` | `123456` | `THU_NGAN` (Thu ngân) | Võ Hữu Thịnh |
| `tuananh` | `123456` | `THU_NGAN` (Thu ngân) | Nguyễn Tuấn Anh |

## Phân quyền
- **`ADMIN` (Quản trị viên):** toàn quyền, gồm CRUD sản phẩm, danh mục, nhà cung cấp; xóa khách hàng và sửa điểm tích lũy; nhập kho; thống kê; quản lý nhân viên & tài khoản.
- **`THU_NGAN` (Thu ngân):** bán hàng POS; xem/tìm sản phẩm, danh mục, nhà cung cấp; thêm/sửa thông tin liên hệ khách hàng. Không thêm/sửa/xóa sản phẩm, danh mục, nhà cung cấp; không xóa khách hàng; không sửa điểm tích lũy. Điểm vẫn được cộng/trừ khi bán hàng trên POS.

## Chức năng chính
- Đăng nhập, phân quyền (`ADMIN` / `THU_NGAN`), đổi mật khẩu, mã hóa mật khẩu SHA-256.
- Tổng quan (Dashboard) với các chỉ số KPI và cảnh báo sản phẩm sắp hết hàng / sắp hết hạn sử dụng.
- Bán hàng (POS): tìm sản phẩm, giỏ hàng, tra cứu & đổi/tích điểm khách hàng thành viên, thanh toán với JDBC Transaction (tự động trừ tồn kho), xuất hóa đơn PDF tiếng Việt.
- Quản lý Sản phẩm & Danh mục: `ADMIN` CRUD đầy đủ; thu ngân chỉ xem, tìm kiếm đa điều kiện (từ khóa, danh mục, khoảng giá, sắp hết hàng) và xuất danh sách Excel (`.xlsx`). Đính kèm ảnh sản phẩm dành cho admin.
- Quản lý Nhập kho: tạo phiếu nhập từ nhà cung cấp, tự động cộng tồn kho bằng JDBC Transaction, xem lịch sử phiếu nhập.
- Quản lý Nhà cung cấp: `ADMIN` CRUD; thu ngân chỉ xem và tìm kiếm.
- Quản lý Khách hàng thành viên: `ADMIN` CRUD và sửa điểm tích lũy; thu ngân thêm/sửa thông tin liên hệ, không xóa khách hàng và không sửa điểm.
- Quản lý Nhân viên & Tài khoản: chỉ dành cho `ADMIN`.
- Thống kê doanh thu theo ngày/tháng/năm kèm biểu đồ cột & biểu đồ tròn (JFreeChart), Top 10 sản phẩm bán chạy và xuất báo cáo Excel.
