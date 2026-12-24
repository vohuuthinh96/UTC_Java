package com.minisupermarket.model;

public class Customer {
    private String maKh;
    private String hoTen;
    private String soDienThoai;
    private String diaChi;

    public Customer() {}

    public Customer(String maKh, String hoTen, String soDienThoai, String diaChi) {
        this.maKh = maKh;
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
        this.diaChi = diaChi;
    }

    public String getMaKh() { return maKh; }
    public void setMaKh(String maKh) { this.maKh = maKh; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    @Override
    public String toString() {
        if (maKh == null || maKh.isEmpty()) {
            return hoTen;
        }
        return maKh + " - " + hoTen + " (" + soDienThoai + ")";
    }
}
