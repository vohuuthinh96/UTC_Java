package com.minisupermarket.model;

public class Product {
    private String maSp;
    private String tenSp;
    private String maDm;
    private String tenDm;
    private String donViTinh;
    private double giaBan;
    private int soLuongTon;

    public Product() {}

    public Product(String maSp, String tenSp, String maDm, String donViTinh, double giaBan, int soLuongTon) {
        this.maSp = maSp;
        this.tenSp = tenSp;
        this.maDm = maDm;
        this.donViTinh = donViTinh;
        this.giaBan = giaBan;
        this.soLuongTon = soLuongTon;
    }

    public String getMaSp() { return maSp; }
    public void setMaSp(String maSp) { this.maSp = maSp; }

    public String getTenSp() { return tenSp; }
    public void setTenSp(String tenSp) { this.tenSp = tenSp; }

    public String getMaDm() { return maDm; }
    public void setMaDm(String maDm) { this.maDm = maDm; }

    public String getTenDm() { return tenDm; }
    public void setTenDm(String tenDm) { this.tenDm = tenDm; }

    public String getDonViTinh() { return donViTinh; }
    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }

    public double getGiaBan() { return giaBan; }
    public void setGiaBan(double giaBan) { this.giaBan = giaBan; }

    public int getSoLuongTon() { return soLuongTon; }
    public void setSoLuongTon(int soLuongTon) { this.soLuongTon = soLuongTon; }
}
