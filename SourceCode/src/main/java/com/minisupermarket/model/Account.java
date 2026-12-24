package com.minisupermarket.model;

public class Account {
    private String tenDangNhap;
    private String matKhau;
    private String hoTen;
    private String vaiTro; // ADMIN hoac NHAN_VIEN

    public Account() {}

    public Account(String tenDangNhap, String matKhau, String hoTen, String vaiTro) {
        this.tenDangNhap = tenDangNhap;
        this.matKhau = matKhau;
        this.hoTen = hoTen;
        this.vaiTro = vaiTro;
    }

    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }

    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(vaiTro);
    }
}
