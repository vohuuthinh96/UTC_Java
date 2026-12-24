package com.minisupermarket.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Model dai dien cho bang phieu_nhap.
 */
public class ImportReceipt {
    private String maPn;
    private LocalDateTime ngayNhap;
    private String maNv;
    private String tenNv;
    private String maNcc;
    private String tenNcc;
    private BigDecimal tongTien;
    private String ghiChu;
    private List<ImportDetail> chiTiet = new ArrayList<>();

    public String getMaPn() { return maPn; }
    public void setMaPn(String maPn) { this.maPn = maPn; }

    public LocalDateTime getNgayNhap() { return ngayNhap; }
    public void setNgayNhap(LocalDateTime ngayNhap) { this.ngayNhap = ngayNhap; }

    public String getMaNv() { return maNv; }
    public void setMaNv(String maNv) { this.maNv = maNv; }

    public String getTenNv() { return tenNv; }
    public void setTenNv(String tenNv) { this.tenNv = tenNv; }

    public String getMaNcc() { return maNcc; }
    public void setMaNcc(String maNcc) { this.maNcc = maNcc; }

    public String getTenNcc() { return tenNcc; }
    public void setTenNcc(String tenNcc) { this.tenNcc = tenNcc; }

    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public List<ImportDetail> getChiTiet() { return chiTiet; }
    public void setChiTiet(List<ImportDetail> chiTiet) { this.chiTiet = chiTiet; }
}
