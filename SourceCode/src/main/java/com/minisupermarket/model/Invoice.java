package com.minisupermarket.model;

import java.sql.Timestamp;

public class Invoice {
    private String maHd;
    private Timestamp ngayLap;
    private String nguoiLap;
    private String tenNguoiLap;
    private String maKh;
    private String tenKh;
    private double tongTien;

    public Invoice() {}

    public String getMaHd() { return maHd; }
    public void setMaHd(String maHd) { this.maHd = maHd; }

    public Timestamp getNgayLap() { return ngayLap; }
    public void setNgayLap(Timestamp ngayLap) { this.ngayLap = ngayLap; }

    public String getNguoiLap() { return nguoiLap; }
    public void setNguoiLap(String nguoiLap) { this.nguoiLap = nguoiLap; }

    public String getTenNguoiLap() { return tenNguoiLap; }
    public void setTenNguoiLap(String tenNguoiLap) { this.tenNguoiLap = tenNguoiLap; }

    public String getMaKh() { return maKh; }
    public void setMaKh(String maKh) { this.maKh = maKh; }

    public String getTenKh() { return tenKh; }
    public void setTenKh(String tenKh) { this.tenKh = tenKh; }

    public double getTongTien() { return tongTien; }
    public void setTongTien(double tongTien) { this.tongTien = tongTien; }
}
