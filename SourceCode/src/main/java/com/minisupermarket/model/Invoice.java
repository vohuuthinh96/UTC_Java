package com.minisupermarket.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Model dai dien cho bang hoa_don.
 */
public class Invoice {
    private String maHd;
    private LocalDateTime ngayLap;
    private String maNv;
    private String tenNv;
    private String maKh;
    private String tenKh;
    private BigDecimal tongTienHang;
    private BigDecimal giamGia;
    private BigDecimal thanhToan;
    private BigDecimal tienKhachDua;
    private BigDecimal tienThua;
    private String phuongThucTt;
    private String ghiChu;
    private List<InvoiceDetail> chiTiet = new ArrayList<>();

    public String getMaHd() { return maHd; }
    public void setMaHd(String maHd) { this.maHd = maHd; }

    public LocalDateTime getNgayLap() { return ngayLap; }
    public void setNgayLap(LocalDateTime ngayLap) { this.ngayLap = ngayLap; }

    public String getMaNv() { return maNv; }
    public void setMaNv(String maNv) { this.maNv = maNv; }

    public String getTenNv() { return tenNv; }
    public void setTenNv(String tenNv) { this.tenNv = tenNv; }

    public String getMaKh() { return maKh; }
    public void setMaKh(String maKh) { this.maKh = maKh; }

    public String getTenKh() { return tenKh; }
    public void setTenKh(String tenKh) { this.tenKh = tenKh; }

    public BigDecimal getTongTienHang() { return tongTienHang; }
    public void setTongTienHang(BigDecimal tongTienHang) { this.tongTienHang = tongTienHang; }

    public BigDecimal getGiamGia() { return giamGia; }
    public void setGiamGia(BigDecimal giamGia) { this.giamGia = giamGia; }

    public BigDecimal getThanhToan() { return thanhToan; }
    public void setThanhToan(BigDecimal thanhToan) { this.thanhToan = thanhToan; }

    public BigDecimal getTienKhachDua() { return tienKhachDua; }
    public void setTienKhachDua(BigDecimal tienKhachDua) { this.tienKhachDua = tienKhachDua; }

    public BigDecimal getTienThua() { return tienThua; }
    public void setTienThua(BigDecimal tienThua) { this.tienThua = tienThua; }

    public String getPhuongThucTt() { return phuongThucTt; }
    public void setPhuongThucTt(String phuongThucTt) { this.phuongThucTt = phuongThucTt; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public List<InvoiceDetail> getChiTiet() { return chiTiet; }
    public void setChiTiet(List<InvoiceDetail> chiTiet) { this.chiTiet = chiTiet; }
}
