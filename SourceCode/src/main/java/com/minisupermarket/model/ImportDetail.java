package com.minisupermarket.model;

import java.math.BigDecimal;

/**
 * Model dai dien cho bang chi_tiet_phieu_nhap.
 */
public class ImportDetail {
    private String maPn;
    private String maSp;
    private String tenSp;
    private String donViTinh;
    private int soLuong;
    private BigDecimal donGiaNhap;
    private BigDecimal thanhTien;

    public ImportDetail() {}

    public ImportDetail(String maSp, String tenSp, String donViTinh, int soLuong, BigDecimal donGiaNhap) {
        this.maSp = maSp;
        this.tenSp = tenSp;
        this.donViTinh = donViTinh;
        this.soLuong = soLuong;
        this.donGiaNhap = donGiaNhap;
        this.thanhTien = donGiaNhap.multiply(BigDecimal.valueOf(soLuong));
    }

    public String getMaPn() { return maPn; }
    public void setMaPn(String maPn) { this.maPn = maPn; }

    public String getMaSp() { return maSp; }
    public void setMaSp(String maSp) { this.maSp = maSp; }

    public String getTenSp() { return tenSp; }
    public void setTenSp(String tenSp) { this.tenSp = tenSp; }

    public String getDonViTinh() { return donViTinh; }
    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
        if (this.donGiaNhap != null) {
            this.thanhTien = this.donGiaNhap.multiply(BigDecimal.valueOf(soLuong));
        }
    }

    public BigDecimal getDonGiaNhap() { return donGiaNhap; }
    public void setDonGiaNhap(BigDecimal donGiaNhap) {
        this.donGiaNhap = donGiaNhap;
        if (donGiaNhap != null) {
            this.thanhTien = donGiaNhap.multiply(BigDecimal.valueOf(soLuong));
        }
    }

    public BigDecimal getThanhTien() { return thanhTien; }
    public void setThanhTien(BigDecimal thanhTien) { this.thanhTien = thanhTien; }
}
