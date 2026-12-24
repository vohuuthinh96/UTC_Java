package com.minisupermarket.model;

/**
 * Model dai dien cho bang tai_khoan kem thong tin nhan vien.
 */
public class Account {
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_CASHIER = "THU_NGAN";

    private int maTk;
    private String tenDangNhap;
    private String matKhauHash;
    private String vaiTro;
    private String maNv;
    private String hoTenNv;  // Join tu nhan_vien
    private String chucVuNv; // Join tu nhan_vien
    private boolean trangThai;

    public Account() {
        this.trangThai = true;
        this.vaiTro = ROLE_CASHIER;
    }

    public int getMaTk() { return maTk; }
    public void setMaTk(int maTk) { this.maTk = maTk; }

    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }

    public String getMatKhauHash() { return matKhauHash; }
    public void setMatKhauHash(String matKhauHash) { this.matKhauHash = matKhauHash; }

    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }

    public String getMaNv() { return maNv; }
    public void setMaNv(String maNv) { this.maNv = maNv; }

    public String getHoTenNv() { return hoTenNv; }
    public void setHoTenNv(String hoTenNv) { this.hoTenNv = hoTenNv; }

    public String getChucVuNv() { return chucVuNv; }
    public void setChucVuNv(String chucVuNv) { this.chucVuNv = chucVuNv; }

    public boolean isTrangThai() { return trangThai; }
    public void setTrangThai(boolean trangThai) { this.trangThai = trangThai; }

    public boolean isAdmin() {
        return ROLE_ADMIN.equalsIgnoreCase(vaiTro);
    }
}
