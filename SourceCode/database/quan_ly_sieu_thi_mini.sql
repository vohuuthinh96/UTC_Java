-- =============================================================================
-- CO SO DU LIEU: HE THONG QUAN LY SIEU THI MINI
-- Hoc phan: Cong nghe Java (Java Swing + JDBC + MySQL)
-- Nhom thuc hien:
--   1. Vo Huu Thinh - 26T600573 (Nhom truong)
--   2. Nguyen Tran Nhat Vu - 26T600582
--   3. Duong Thu Trang - 26T600577
--   4. Nguyen Tuan Anh - 26T600512
-- =============================================================================

DROP DATABASE IF EXISTS quan_ly_sieu_thi_mini;
CREATE DATABASE quan_ly_sieu_thi_mini
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE quan_ly_sieu_thi_mini;

-- -----------------------------------------------------------------------------
-- 1. Bang nhan_vien: Luu thong tin nhan vien sieu thi
-- -----------------------------------------------------------------------------
CREATE TABLE nhan_vien (
    ma_nv        VARCHAR(20)  PRIMARY KEY,
    ho_ten       VARCHAR(100) NOT NULL,
    gioi_tinh    VARCHAR(10)  NOT NULL DEFAULT 'Nam',
    ngay_sinh    DATE         NULL,
    so_dien_thoai VARCHAR(15) NOT NULL UNIQUE,
    email        VARCHAR(100) NULL,
    dia_chi      VARCHAR(200) NULL,
    chuc_vu      VARCHAR(50)  NOT NULL DEFAULT 'Thu ngân',
    luong_co_ban DECIMAL(12,2) NOT NULL DEFAULT 6000000,
    trang_thai   TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '1: Dang lam, 0: Da nghi',
    ngay_tao     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 2. Bang tai_khoan: Luu tai khoan dang nhap & phan quyen (Mat khau SHA-256)
-- -----------------------------------------------------------------------------
CREATE TABLE tai_khoan (
    ma_tk        INT          AUTO_INCREMENT PRIMARY KEY,
    ten_dang_nhap VARCHAR(50) NOT NULL UNIQUE,
    mat_khau_hash VARCHAR(64) NOT NULL COMMENT 'SHA-256 hex lowercase',
    vai_tro      VARCHAR(20)  NOT NULL DEFAULT 'THU_NGAN' COMMENT 'ADMIN hoac THU_NGAN',
    ma_nv        VARCHAR(20)  NOT NULL UNIQUE,
    trang_thai   TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '1: Hoat dong, 0: Khoa',
    ngay_tao     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_taikhoan_nhanvien FOREIGN KEY (ma_nv)
        REFERENCES nhan_vien(ma_nv) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 3. Bang danh_muc: Phan loai san pham
-- -----------------------------------------------------------------------------
CREATE TABLE danh_muc (
    ma_dm        VARCHAR(20)  PRIMARY KEY,
    ten_dm       VARCHAR(100) NOT NULL UNIQUE,
    mo_ta        VARCHAR(255) NULL
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 4. Bang nha_cung_cap: Thong tin nha cung cap hang hoa
-- -----------------------------------------------------------------------------
CREATE TABLE nha_cung_cap (
    ma_ncc        VARCHAR(20)  PRIMARY KEY,
    ten_ncc       VARCHAR(150) NOT NULL,
    so_dien_thoai VARCHAR(15)  NOT NULL,
    email         VARCHAR(100) NULL,
    dia_chi       VARCHAR(255) NULL,
    ghi_chu       VARCHAR(255) NULL
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 5. Bang san_pham: Danh sach hang hoa trong sieu thi
-- -----------------------------------------------------------------------------
CREATE TABLE san_pham (
    ma_sp           VARCHAR(20)   PRIMARY KEY,
    ma_vach         VARCHAR(50)   NULL UNIQUE,
    ten_sp          VARCHAR(150)  NOT NULL,
    ma_dm           VARCHAR(20)   NOT NULL,
    ma_ncc          VARCHAR(20)   NOT NULL,
    don_vi_tinh     VARCHAR(30)   NOT NULL DEFAULT 'Cái',
    gia_nhap        DECIMAL(12,2) NOT NULL,
    gia_ban         DECIMAL(12,2) NOT NULL,
    so_luong_ton    INT           NOT NULL DEFAULT 0,
    muc_ton_toi_thieu INT         NOT NULL DEFAULT 10,
    han_su_dung     DATE          NULL,
    hinh_anh        VARCHAR(300)  NULL,
    trang_thai      TINYINT(1)    NOT NULL DEFAULT 1 COMMENT '1: Dang ban, 0: Ngung ban',
    CONSTRAINT fk_sanpham_danhmuc FOREIGN KEY (ma_dm)
        REFERENCES danh_muc(ma_dm) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_sanpham_ncc FOREIGN KEY (ma_ncc)
        REFERENCES nha_cung_cap(ma_ncc) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 6. Bang khach_hang: Khach hang thanh vien tich diem
-- -----------------------------------------------------------------------------
CREATE TABLE khach_hang (
    ma_kh         VARCHAR(20)  PRIMARY KEY,
    ho_ten        VARCHAR(100) NOT NULL,
    so_dien_thoai VARCHAR(15)  NOT NULL UNIQUE,
    email         VARCHAR(100) NULL,
    dia_chi       VARCHAR(200) NULL,
    diem_tich_luy INT          NOT NULL DEFAULT 0,
    ngay_tham_gia DATE         NOT NULL DEFAULT (CURRENT_DATE)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 7. Bang hoa_don: Hoa don ban hang POS
-- -----------------------------------------------------------------------------
CREATE TABLE hoa_don (
    ma_hd           VARCHAR(25)   PRIMARY KEY,
    ngay_lap        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ma_nv           VARCHAR(20)   NOT NULL,
    ma_kh           VARCHAR(20)   NULL COMMENT 'NULL neu la khach vang lai',
    tong_tien_hang  DECIMAL(14,2) NOT NULL DEFAULT 0,
    giam_gia        DECIMAL(14,2) NOT NULL DEFAULT 0,
    thanh_toan      DECIMAL(14,2) NOT NULL DEFAULT 0,
    tien_khach_dua  DECIMAL(14,2) NOT NULL DEFAULT 0,
    tien_thua       DECIMAL(14,2) NOT NULL DEFAULT 0,
    phuong_thuc_tt  VARCHAR(30)   NOT NULL DEFAULT 'Tiền mặt',
    ghi_chu         VARCHAR(255)  NULL,
    CONSTRAINT fk_hoadon_nhanvien FOREIGN KEY (ma_nv)
        REFERENCES nhan_vien(ma_nv) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_hoadon_khachhang FOREIGN KEY (ma_kh)
        REFERENCES khach_hang(ma_kh) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 8. Bang chi_tiet_hoa_don: Chi tiet tung san pham trong hoa don
-- -----------------------------------------------------------------------------
CREATE TABLE chi_tiet_hoa_don (
    ma_hd       VARCHAR(25)   NOT NULL,
    ma_sp       VARCHAR(20)   NOT NULL,
    so_luong    INT           NOT NULL,
    don_gia     DECIMAL(12,2) NOT NULL,
    thanh_tien  DECIMAL(14,2) NOT NULL,
    PRIMARY KEY (ma_hd, ma_sp),
    CONSTRAINT fk_cthd_hoadon FOREIGN KEY (ma_hd)
        REFERENCES hoa_don(ma_hd) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_cthd_sanpham FOREIGN KEY (ma_sp)
        REFERENCES san_pham(ma_sp) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 9. Bang phieu_nhap: Phieu nhap hang tu nha cung cap
-- -----------------------------------------------------------------------------
CREATE TABLE phieu_nhap (
    ma_pn       VARCHAR(25)   PRIMARY KEY,
    ngay_nhap   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ma_nv       VARCHAR(20)   NOT NULL,
    ma_ncc      VARCHAR(20)   NOT NULL,
    tong_tien   DECIMAL(14,2) NOT NULL DEFAULT 0,
    ghi_chu     VARCHAR(255)  NULL,
    CONSTRAINT fk_phieunhap_nhanvien FOREIGN KEY (ma_nv)
        REFERENCES nhan_vien(ma_nv) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_phieunhap_ncc FOREIGN KEY (ma_ncc)
        REFERENCES nha_cung_cap(ma_ncc) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 10. Bang chi_tiet_phieu_nhap: Chi tiet san pham nhap kho
-- -----------------------------------------------------------------------------
CREATE TABLE chi_tiet_phieu_nhap (
    ma_pn       VARCHAR(25)   NOT NULL,
    ma_sp       VARCHAR(20)   NOT NULL,
    so_luong    INT           NOT NULL,
    don_gia_nhap DECIMAL(12,2) NOT NULL,
    thanh_tien  DECIMAL(14,2) NOT NULL,
    PRIMARY KEY (ma_pn, ma_sp),
    CONSTRAINT fk_ctpn_phieunhap FOREIGN KEY (ma_pn)
        REFERENCES phieu_nhap(ma_pn) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_ctpn_sanpham FOREIGN KEY (ma_sp)
        REFERENCES san_pham(ma_sp) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- =============================================================================
-- DU LIEU MAU DE KIEM THU
-- =============================================================================

-- Nhan vien (4 thanh vien nhom)
INSERT INTO nhan_vien (ma_nv, ho_ten, gioi_tinh, ngay_sinh, so_dien_thoai, email, dia_chi, chuc_vu, luong_co_ban, trang_thai) VALUES
('NV001', 'Nguyễn Trần Nhật Vũ', 'Nam', '2004-05-12', '0901000001', 'nhatvu@minisupermarket.vn', 'Cầu Giấy, Hà Nội', 'Quản lý cửa hàng', 12000000, 1),
('NV002', 'Võ Hữu Thịnh',        'Nam', '2004-08-20', '0901000002', 'huuthinh@minisupermarket.vn', 'Đống Đa, Hà Nội', 'Nhân viên thu ngân', 8000000, 1),
('NV003', 'Dương Thu Trang',     'Nữ',  '2004-03-15', '0901000003', 'thutrang@minisupermarket.vn', 'Ba Đình, Hà Nội', 'Quản lý kho', 9000000, 1),
('NV004', 'Nguyễn Tuấn Anh',     'Nam', '2004-11-02', '0901000004', 'tuananh@minisupermarket.vn', 'Thanh Xuân, Hà Nội', 'Nhân viên thu ngân', 8000000, 1);

-- Tai khoan mac dinh (Mat khau tat ca la: 123456)
-- SHA-256('123456') = 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92
INSERT INTO tai_khoan (ten_dang_nhap, mat_khau_hash, vai_tro, ma_nv, trang_thai) VALUES
('admin',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'ADMIN',    'NV001', 1),
('thinh',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'THU_NGAN', 'NV002', 1),
('trang',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'ADMIN',    'NV003', 1),
('tuananh', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'THU_NGAN', 'NV004', 1);

-- Danh muc san pham
INSERT INTO danh_muc (ma_dm, ten_dm, mo_ta) VALUES
('DM01', 'Đồ uống & Giải khát', 'Nước ngọt, nước suối, trà đóng chai, sữa tươi'),
('DM02', 'Bánh kẹo & Đồ ăn vặt', 'Snack, bánh quy, kẹo, socola'),
('DM03', 'Thực phẩm khô & Mì gói', 'Mì ăn liền, gạo, gia vị, đồ hộp'),
('DM04', 'Sữa & Chế phẩm sữa', 'Sữa tươi, sữa chua, phô mai'),
('DM05', 'Hóa mỹ phẩm & Gia dụng', 'Dầu gội, sữa tắm, nước giặt, giấy ăn'),
('DM06', 'Thực phẩm tươi sống', 'Rau củ, trái cây, thịt trứng đóng gói');

-- Nha cung cap
INSERT INTO nha_cung_cap (ma_ncc, ten_ncc, so_dien_thoai, email, dia_chi, ghi_chu) VALUES
('NCC01', 'Công ty TNHH Nước Giải Khát Suntory PepsiCo', '02438123456', 'sales@pepsico.vn', 'KCN Bắc Thăng Long, Hà Nội', 'Giao hàng thứ 2, 4, 6'),
('NCC02', 'Công ty Cổ phần Sữa Việt Nam Vinamilk', '02854155555', 'kinhdoanh@vinamilk.com.vn', 'Quận 7, TP. Hồ Chí Minh', 'Hàng lạnh bảo quản 4°C'),
('NCC03', 'Công ty Cổ phần Acecook Việt Nam', '02437654321', 'order@acecookvietnam.vn', 'KCN Tiên Sơn, Bắc Ninh', 'Chiết khấu 5% đơn > 10tr'),
('NCC04', 'Công ty TNHH Unilever Việt Nam', '02838236651', 'support@unilever.vn', 'Quận 1, TP. Hồ Chí Minh', 'Hóa mỹ phẩm & chăm sóc nhà cửa'),
('NCC05', 'Công ty Cổ phần Bánh Kẹo Kinh Đô (Mondelez)', '02439876543', 'b2b@mdlz.vn', 'Mỹ Hào, Hưng Yên', 'Bánh kẹo & đồ ăn nhanh');

-- San pham (co ca san pham sap het hang va sap het han de test canh bao)
INSERT INTO san_pham (ma_sp, ma_vach, ten_sp, ma_dm, ma_ncc, don_vi_tinh, gia_nhap, gia_ban, so_luong_ton, muc_ton_toi_thieu, han_su_dung, trang_thai) VALUES
('SP001', '8934588012112', 'Nước ngọt Pepsi lon 330ml',           'DM01', 'NCC01', 'Lon',  7500,   10000,  120, 20, DATE_ADD(CURRENT_DATE, INTERVAL 180 DAY), 1),
('SP002', '8934588022227', 'Trà Ô Long TEA+ Plus 455ml',          'DM01', 'NCC01', 'Chai', 8000,   11000,  85,  15, DATE_ADD(CURRENT_DATE, INTERVAL 150 DAY), 1),
('SP003', '8934588033339', 'Nước tinh khiết Aquafina 500ml',      'DM01', 'NCC01', 'Chai', 3500,   5000,   200, 30, DATE_ADD(CURRENT_DATE, INTERVAL 300 DAY), 1),
('SP004', '8934673100116', 'Sữa tươi Vinamilk 100% có đường 1L',  'DM04', 'NCC02', 'Hộp',  29000,  36000,  42,  10, DATE_ADD(CURRENT_DATE, INTERVAL 14 DAY),  1),
('SP005', '8934673200222', 'Sữa chua ăn Vinamilk có đường (Lốc 4)','DM04', 'NCC02', 'Lốc',  21000,  27000,  8,   12, DATE_ADD(CURRENT_DATE, INTERVAL 10 DAY),  1),
('SP006', '8934563138165', 'Mì Hảo Hảo Tôm Chua Cay 75g',         'DM03', 'NCC03', 'Gói',  3600,   4500,   350, 50, DATE_ADD(CURRENT_DATE, INTERVAL 120 DAY), 1),
('SP007', '8934563199005', 'Phở Đệ Nhất Bò 65g',                  'DM03', 'NCC03', 'Gói',  6800,   9000,   75,  20, DATE_ADD(CURRENT_DATE, INTERVAL 110 DAY), 1),
('SP008', '8934868151234', 'Nước giặt OMO Matic Cửa Trước 3.6kg', 'DM05', 'NCC04', 'Túi',  148000, 185000, 18,  8,  DATE_ADD(CURRENT_DATE, INTERVAL 540 DAY), 1),
('SP009', '8934868162346', 'Dầu gội Clear Bạc Hà Mát Lạnh 630g',  'DM05', 'NCC04', 'Chai', 135000, 169000, 6,   10, DATE_ADD(CURRENT_DATE, INTERVAL 450 DAY), 1),
('SP010', '8934868173458', 'Nước rửa chén Sunlight Chanh 750g',   'DM05', 'NCC04', 'Chai', 23000,  31000,  45,  10, DATE_ADD(CURRENT_DATE, INTERVAL 400 DAY), 1),
('SP011', '8934680012341', 'Bánh Oreo Vani 133g',                 'DM02', 'NCC05', 'Gói',  14500,  19500,  60,  15, DATE_ADD(CURRENT_DATE, INTERVAL 200 DAY), 1),
('SP012', '8934680023453', 'Bánh Cosy Marie 144g',                'DM02', 'NCC05', 'Gói',  13000,  17500,  5,   15, DATE_ADD(CURRENT_DATE, INTERVAL 25 DAY),  1),
('SP013', '8934680034565', 'Bánh AFC Vị Rau Cải 200g',            'DM02', 'NCC05', 'Hộp',  22000,  29000,  32,  10, DATE_ADD(CURRENT_DATE, INTERVAL 180 DAY), 1),
('SP014', '8934673300338', 'Sữa đặc Ông Thọ Đỏ 380g',             'DM04', 'NCC02', 'Lon',  21500,  27500,  50,  12, DATE_ADD(CURRENT_DATE, INTERVAL 240 DAY), 1),
('SP015', '8934588044441', 'Nước tăng lực Sting Dâu 330ml',       'DM01', 'NCC01', 'Chai', 8200,   11500,  95,  20, DATE_ADD(CURRENT_DATE, INTERVAL 190 DAY), 1);

-- Khach hang thanh vien
INSERT INTO khach_hang (ma_kh, ho_ten, so_dien_thoai, email, dia_chi, diem_tich_luy, ngay_tham_gia) VALUES
('KH001', 'Trần Minh Khang',   '0912345671', 'minhkhang@gmail.com',  'Cầu Giấy, Hà Nội',  320, DATE_SUB(CURRENT_DATE, INTERVAL 90 DAY)),
('KH002', 'Lê Thị Hồng Nhung', '0912345672', 'hongnhung@gmail.com',  'Đống Đa, Hà Nội',   150, DATE_SUB(CURRENT_DATE, INTERVAL 60 DAY)),
('KH003', 'Phạm Quốc Bảo',     '0912345673', 'quocbao@gmail.com',    'Nam Từ Liêm, HN',   85,  DATE_SUB(CURRENT_DATE, INTERVAL 45 DAY)),
('KH004', 'Hoàng Lan Anh',     '0912345674', 'lananh@gmail.com',     'Ba Đình, Hà Nội',   540, DATE_SUB(CURRENT_DATE, INTERVAL 120 DAY)),
('KH005', 'Đỗ Gia Huy',        '0912345675', 'giahuy@gmail.com',     'Hai Bà Trưng, HN',  40,  DATE_SUB(CURRENT_DATE, INTERVAL 15 DAY));

-- Phieu nhap mau
INSERT INTO phieu_nhap (ma_pn, ngay_nhap, ma_nv, ma_ncc, tong_tien, ghi_chu) VALUES
('PN20260001', DATE_SUB(NOW(), INTERVAL 10 DAY), 'NV003', 'NCC01', 1550000, 'Nhập bổ sung nước giải khát tuần 1'),
('PN20260002', DATE_SUB(NOW(), INTERVAL 5 DAY),  'NV003', 'NCC04', 2830000, 'Nhập hóa mỹ phẩm tháng');

INSERT INTO chi_tiet_phieu_nhap (ma_pn, ma_sp, so_luong, don_gia_nhap, thanh_tien) VALUES
('PN20260001', 'SP001', 100, 7500,   750000),
('PN20260001', 'SP002', 100, 8000,   800000),
('PN20260002', 'SP008', 10,  148000, 1480000),
('PN20260002', 'SP009', 10,  135000, 1350000);

-- Hoa don mau rai deu trong 7 ngay gan nhat de bieu do thong ke dep ngay khi mo app
INSERT INTO hoa_don (ma_hd, ngay_lap, ma_nv, ma_kh, tong_tien_hang, giam_gia, thanh_toan, tien_khach_dua, tien_thua, phuong_thuc_tt, ghi_chu) VALUES
('HD20260001', DATE_SUB(NOW(), INTERVAL 6 DAY), 'NV002', 'KH001', 257000, 0,     257000, 300000, 43000, 'Tiền mặt',    'Khách mua đồ gia dụng'),
('HD20260002', DATE_SUB(NOW(), INTERVAL 5 DAY), 'NV004', 'KH002', 179000, 9000,  170000, 200000, 30000, 'Chuyển khoản','Áp dụng đổi điểm'),
('HD20260003', DATE_SUB(NOW(), INTERVAL 4 DAY), 'NV002', NULL,    124500, 0,     124500, 150000, 25500, 'Tiền mặt',    'Khách vãng lai'),
('HD20260004', DATE_SUB(NOW(), INTERVAL 3 DAY), 'NV001', 'KH004', 416000, 20000, 396000, 400000, 4000,  'QR Code',     'Đơn hàng cuối tuần'),
('HD20260005', DATE_SUB(NOW(), INTERVAL 2 DAY), 'NV004', 'KH003', 282000, 0,     282000, 300000, 18000, 'Tiền mặt',    NULL),
('HD20260006', DATE_SUB(NOW(), INTERVAL 1 DAY), 'NV002', 'KH001', 354000, 0,     354000, 400000, 46000, 'Chuyển khoản',NULL),
('HD20260007', NOW(),                           'NV002', 'KH005', 218500, 0,     218500, 250000, 31500, 'Tiền mặt',    'Đơn bán hôm nay');

INSERT INTO chi_tiet_hoa_don (ma_hd, ma_sp, so_luong, don_gia, thanh_tien) VALUES
('HD20260001', 'SP008', 1, 185000, 185000),
('HD20260001', 'SP004', 2, 36000,  72000),

('HD20260002', 'SP001', 6, 10000,  60000),
('HD20260002', 'SP006', 10, 4500,  45000),
('HD20260002', 'SP005', 2, 27000,  54000),
('HD20260002', 'SP003', 4, 5000,   20000),

('HD20260003', 'SP011', 3, 19500,  58500),
('HD20260003', 'SP002', 6, 11000,  66000),

('HD20260004', 'SP009', 2, 169000, 338000),
('HD20260004', 'SP011', 4, 19500,  78000),

('HD20260005', 'SP008', 1, 185000, 185000),
('HD20260005', 'SP010', 2, 31000,  62000),
('HD20260005', 'SP012', 2, 17500,  35000),

('HD20260006', 'SP009', 1, 169000, 169000),
('HD20260006', 'SP008', 1, 185000, 185000),

('HD20260007', 'SP004', 2, 36000,  72000),
('HD20260007', 'SP014', 2, 27500,  55000),
('HD20260007', 'SP013', 2, 29000,  58000),
('HD20260007', 'SP001', 2, 10000,  20000),
('HD20260007', 'SP006', 3, 4500,   13500);
