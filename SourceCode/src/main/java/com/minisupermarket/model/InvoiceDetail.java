package com.minisupermarket.model;

import java.math.BigDecimal;

/**
 * Model dai dien cho bang chi_tiet_hoa_don.
 */
public class InvoiceDetail {
    private String maHd;
    private String maSp;
    private String tenSp;
    private String donViTinh;
    private int soLuong;
    private BigDecimal donGia;
    private BigDecimal thanhTien;

    public InvoiceDetail() {}

    public InvoiceDetail(String maSp, String tenSp, String donViTinh, int soLuong, BigDecimal donGia) {
        this.maSp = maSp;
        this.tenSp = tenSp;
        this.donViTinh = donViTinh;
        this.soLuong = soLuong;
        this.donGia = donGia;
        this.thanhTien = donGia.multiply(BigDecimal.valueOf(soLuong));
    }

    public String getMaHd() { return maHd; }
    public void setMaHd(String maHd) { this.maHd = maHd; }

    public String getMaSp() { return maSp; }
    public void setMaSp(String maSp) { this.maSp = maSp; }

    public String getTenSp() { return tenSp; }
    public void setTenSp(String tenSp) { this.tenSp = tenSp; }

    public String getDonViTinh() { return donViTinh; }
    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
        if (this.donGia != null) {
            this.thanhTien = this.donGia.multiply(BigDecimal.valueOf(soLuong));
        }
    }

    public BigDecimal getDonGia() { return donGia; }
    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
        if (donGia != null) {
            this.thanhTien = donGia.multiply(BigDecimal.valueOf(soLuong));
        }
    }

    public BigDecimal getThanhTien() { return thanhTien; }
    public void setThanhTien(BigDecimal thanhTien) { this.thanhTien = thanhTien; }
}
