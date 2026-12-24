package com.minisupermarket.model;

import java.time.LocalDate;

/**
 * Model dai dien cho bang khach_hang (Khach hang thanh vien).
 */
public class Customer {
    private String maKh;
    private String hoTen;
    private String soDienThoai;
    private String email;
    private String diaChi;
    private int diemTichLuy;
    private LocalDate ngayThamGia;

    public Customer() {}

    public String getMaKh() { return maKh; }
    public void setMaKh(String maKh) { this.maKh = maKh; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public int getDiemTichLuy() { return diemTichLuy; }
    public void setDiemTichLuy(int diemTichLuy) { this.diemTichLuy = diemTichLuy; }

    public LocalDate getNgayThamGia() { return ngayThamGia; }
    public void setNgayThamGia(LocalDate ngayThamGia) { this.ngayThamGia = ngayThamGia; }

    public String getHangThanhVien() {
        if (diemTichLuy >= 500) return "Vàng";
        if (diemTichLuy >= 200) return "Bạc";
        return "Thân thiết";
    }

    @Override
    public String toString() {
        return maKh + " - " + hoTen + " (" + soDienThoai + ")";
    }
}
