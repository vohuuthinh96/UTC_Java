package com.minisupermarket.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Model dai dien cho bang san_pham.
 */
public class Product {
    private String maSp;
    private String maVach;
    private String tenSp;
    private String maDm;
    private String tenDm;       // Hien thi join tu bang danh_muc
    private String maNcc;
    private String tenNcc;      // Hien thi join tu bang nha_cung_cap
    private String donViTinh;
    private BigDecimal giaNhap;
    private BigDecimal giaBan;
    private int soLuongTon;
    private int mucTonToiThieu;
    private LocalDate hanSuDung;
    private String hinhAnh;
    private boolean trangThai;  // true: Dang ban, false: Ngung ban

    public Product() {
        this.trangThai = true;
        this.mucTonToiThieu = 10;
    }

    public String getMaSp() { return maSp; }
    public void setMaSp(String maSp) { this.maSp = maSp; }

    public String getMaVach() { return maVach; }
    public void setMaVach(String maVach) { this.maVach = maVach; }

    public String getTenSp() { return tenSp; }
    public void setTenSp(String tenSp) { this.tenSp = tenSp; }

    public String getMaDm() { return maDm; }
    public void setMaDm(String maDm) { this.maDm = maDm; }

    public String getTenDm() { return tenDm; }
    public void setTenDm(String tenDm) { this.tenDm = tenDm; }

    public String getMaNcc() { return maNcc; }
    public void setMaNcc(String maNcc) { this.maNcc = maNcc; }

    public String getTenNcc() { return tenNcc; }
    public void setTenNcc(String tenNcc) { this.tenNcc = tenNcc; }

    public String getDonViTinh() { return donViTinh; }
    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }

    public BigDecimal getGiaNhap() { return giaNhap; }
    public void setGiaNhap(BigDecimal giaNhap) { this.giaNhap = giaNhap; }

    public BigDecimal getGiaBan() { return giaBan; }
    public void setGiaBan(BigDecimal giaBan) { this.giaBan = giaBan; }

    public int getSoLuongTon() { return soLuongTon; }
    public void setSoLuongTon(int soLuongTon) { this.soLuongTon = soLuongTon; }

    public int getMucTonToiThieu() { return mucTonToiThieu; }
    public void setMucTonToiThieu(int mucTonToiThieu) { this.mucTonToiThieu = mucTonToiThieu; }

    public LocalDate getHanSuDung() { return hanSuDung; }
    public void setHanSuDung(LocalDate hanSuDung) { this.hanSuDung = hanSuDung; }

    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; }

    public boolean isTrangThai() { return trangThai; }
    public void setTrangThai(boolean trangThai) { this.trangThai = trangThai; }

    @Override
    public String toString() {
        return maSp + " - " + tenSp;
    }
}
