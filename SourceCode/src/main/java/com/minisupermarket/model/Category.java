package com.minisupermarket.model;

/**
 * Model dai dien cho bang danh_muc (Loai san pham).
 */
public class Category {
    private String maDm;
    private String tenDm;
    private String moTa;

    public Category() {}

    public Category(String maDm, String tenDm, String moTa) {
        this.maDm = maDm;
        this.tenDm = tenDm;
        this.moTa = moTa;
    }

    public String getMaDm() { return maDm; }
    public void setMaDm(String maDm) { this.maDm = maDm; }

    public String getTenDm() { return tenDm; }
    public void setTenDm(String tenDm) { this.tenDm = tenDm; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    @Override
    public String toString() {
        return maDm + " - " + tenDm;
    }
}
