-- =============================================================================
-- CO SO DU LIEU: QUAN LY SIEU THI MINI (6 BANG CO BAN)
-- Hoc phan: Cong nghe Java (Java Swing + JDBC + MySQL)
-- Nhom:
--   1. Vo Huu Thinh - 26T600573 (Nhom truong)
--   2. Nguyen Tran Nhat Vu - 26T600582
--   3. Duong Thu Trang - 26T600577
--   4. Nguyen Tuan Anh - 26T600512
-- =============================================================================

SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci;

DROP DATABASE IF EXISTS quan_ly_sieu_thi_mini;
CREATE DATABASE quan_ly_sieu_thi_mini
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE quan_ly_sieu_thi_mini;

-- 1. Bang tai_khoan (Dang nhap & phan quyen)
CREATE TABLE tai_khoan (
    ten_dang_nhap VARCHAR(50)  PRIMARY KEY,
    mat_khau      VARCHAR(100) NOT NULL,
    ho_ten        VARCHAR(100) NOT NULL,
    vai_tro       VARCHAR(20)  NOT NULL DEFAULT 'NHAN_VIEN' -- ADMIN hoac NHAN_VIEN
) ENGINE=InnoDB;

-- 2. Bang danh_muc (Loai san pham)
CREATE TABLE danh_muc (
    ma_dm  VARCHAR(20)  PRIMARY KEY,
    ten_dm VARCHAR(100) NOT NULL UNIQUE,
    mo_ta  VARCHAR(200) NULL
) ENGINE=InnoDB;

-- 3. Bang san_pham (Hang hoa trong sieu thi)
CREATE TABLE san_pham (
    ma_sp        VARCHAR(20)   PRIMARY KEY,
    ten_sp       VARCHAR(150)  NOT NULL,
    ma_dm        VARCHAR(20)   NOT NULL,
    don_vi_tinh  VARCHAR(30)   NOT NULL,
    gia_ban      DOUBLE        NOT NULL,
    so_luong_ton INT           NOT NULL DEFAULT 0,
    CONSTRAINT fk_sp_dm FOREIGN KEY (ma_dm)
        REFERENCES danh_muc(ma_dm) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 4. Bang khach_hang
CREATE TABLE khach_hang (
    ma_kh         VARCHAR(20)  PRIMARY KEY,
    ho_ten        VARCHAR(100) NOT NULL,
    so_dien_thoai VARCHAR(15)  NOT NULL UNIQUE,
    dia_chi       VARCHAR(200) NULL
) ENGINE=InnoDB;

-- 5. Bang hoa_don
CREATE TABLE hoa_don (
    ma_hd     VARCHAR(25) PRIMARY KEY,
    ngay_lap  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    nguoi_lap VARCHAR(50) NOT NULL,
    ma_kh     VARCHAR(20) NULL,
    tong_tien DOUBLE      NOT NULL DEFAULT 0,
    CONSTRAINT fk_hd_tk FOREIGN KEY (nguoi_lap)
        REFERENCES tai_khoan(ten_dang_nhap) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_hd_kh FOREIGN KEY (ma_kh)
        REFERENCES khach_hang(ma_kh) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- 6. Bang chi_tiet_hoa_don
CREATE TABLE chi_tiet_hoa_don (
    ma_hd      VARCHAR(25) NOT NULL,
    ma_sp      VARCHAR(20) NOT NULL,
    so_luong   INT         NOT NULL,
    don_gia    DOUBLE      NOT NULL,
    thanh_tien DOUBLE      NOT NULL,
    PRIMARY KEY (ma_hd, ma_sp),
    CONSTRAINT fk_cthd_hd FOREIGN KEY (ma_hd)
        REFERENCES hoa_don(ma_hd) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_cthd_sp FOREIGN KEY (ma_sp)
        REFERENCES san_pham(ma_sp) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- =============================================================================
-- DU LIEU MAU
-- =============================================================================

INSERT INTO tai_khoan (ten_dang_nhap, mat_khau, ho_ten, vai_tro) VALUES
('admin',   '123456', 'Nguyễn Trần Nhật Vũ', 'ADMIN'),
('thinh',   '123456', 'Võ Hữu Thịnh',        'NHAN_VIEN'),
('trang',   '123456', 'Dương Thu Trang',     'ADMIN'),
('tuananh', '123456', 'Nguyễn Tuấn Anh',     'NHAN_VIEN');

INSERT INTO danh_muc (ma_dm, ten_dm, mo_ta) VALUES
('DM01', 'Đồ uống',       'Nước ngọt, nước suối, trà đóng chai'),
('DM02', 'Bánh kẹo',      'Snack, bánh quy, kẹo các loại'),
('DM03', 'Thực phẩm khô', 'Mì gói, phở ăn liền, gia vị'),
('DM04', 'Sữa các loại',  'Sữa tươi, sữa chua, sữa đặc'),
('DM05', 'Đồ gia dụng',   'Nước giặt, dầu gội, nước rửa chén');

INSERT INTO san_pham (ma_sp, ten_sp, ma_dm, don_vi_tinh, gia_ban, so_luong_ton) VALUES
('SP01', 'Nước ngọt Pepsi lon 330ml',      'DM01', 'Lon',  10000,  100),
('SP02', 'Trà Ô Long TEA+ 455ml',          'DM01', 'Chai', 11000,  80),
('SP03', 'Nước suối Aquafina 500ml',       'DM01', 'Chai', 5000,   150),
('SP04', 'Bánh Oreo Vani 133g',            'DM02', 'Gói',  19500,  50),
('SP05', 'Bánh Cosy Marie 144g',           'DM02', 'Gói',  17500,  40),
('SP06', 'Mì Hảo Hảo Tôm Chua Cay',        'DM03', 'Gói',  4500,   200),
('SP07', 'Phở Đệ Nhất Bò 65g',             'DM03', 'Gói',  9000,   70),
('SP08', 'Sữa tươi Vinamilk 1L',           'DM04', 'Hộp',  36000,  45),
('SP09', 'Sữa chua Vinamilk (Lốc 4)',      'DM04', 'Lốc',  27000,  30),
('SP10', 'Nước giặt OMO Matic 3.6kg',      'DM05', 'Túi',  185000, 20),
('SP11', 'Dầu gội Clear Bạc Hà 630g',      'DM05', 'Chai', 169000, 15),
('SP12', 'Nước rửa chén Sunlight 750g',    'DM05', 'Chai', 31000,  35);

INSERT INTO khach_hang (ma_kh, ho_ten, so_dien_thoai, dia_chi) VALUES
('KH01', 'Trần Minh Khang',   '0912345671', 'Cầu Giấy, Hà Nội'),
('KH02', 'Lê Thị Hồng Nhung', '0912345672', 'Đống Đa, Hà Nội'),
('KH03', 'Phạm Quốc Bảo',     '0912345673', 'Nam Từ Liêm, Hà Nội'),
('KH04', 'Hoàng Lan Anh',     '0912345674', 'Ba Đình, Hà Nội');

INSERT INTO hoa_don (ma_hd, ngay_lap, nguoi_lap, ma_kh, tong_tien) VALUES
('HD001', DATE_SUB(NOW(), INTERVAL 3 DAY), 'thinh',   'KH01', 257000),
('HD002', DATE_SUB(NOW(), INTERVAL 2 DAY), 'tuananh', 'KH02', 112500),
('HD003', DATE_SUB(NOW(), INTERVAL 1 DAY), 'thinh',   NULL,   199000),
('HD004', NOW(),                           'admin',   'KH03', 105000);

INSERT INTO chi_tiet_hoa_don (ma_hd, ma_sp, so_luong, don_gia, thanh_tien) VALUES
('HD001', 'SP10', 1, 185000, 185000),
('HD001', 'SP08', 2, 36000,  72000),
('HD002', 'SP01', 5, 10000,  50000),
('HD002', 'SP06', 10, 4500,  45000),
('HD002', 'SP05', 1, 17500,  17500),
('HD003', 'SP11', 1, 169000, 169000),
('HD003', 'SP01', 3, 10000,  30000),
('HD004', 'SP08', 2, 36000,  72000),
('HD004', 'SP02', 3, 11000,  33000);
