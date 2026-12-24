package com.minisupermarket.model;

/**
 * Model dai dien cho bang nha_cung_cap.
 */
public class Supplier {
    private String maNcc;
    private String tenNcc;
    private String soDienThoai;
    private String email;
    private String diaChi;
    private String ghiChu;

    public Supplier() {}

    public Supplier(String maNcc, String tenNcc, String soDienThoai, String email, String diaChi, String ghiChu) {
        this.maNcc = maNcc;
        this.tenNcc = tenNcc;
        this.soDienThoai = soDienThoai;
        this.email = email;
        this.diaChi = diaChi;
        this.ghiChu = ghiChu;
    }

    public String getMaNcc() { return maNcc; }
    public void setMaNcc(String maNcc) { this.maNcc = maNcc; }

    public String getTenNcc() { return tenNcc; }
    public void setTenNcc(String tenNcc) { this.tenNcc = tenNcc; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    @Override
    public String toString() {
        return maNcc + " - " + tenNcc;
    }
}
