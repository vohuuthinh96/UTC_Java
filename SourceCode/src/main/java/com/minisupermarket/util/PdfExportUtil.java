package com.minisupermarket.util;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.minisupermarket.model.Invoice;
import com.minisupermarket.model.InvoiceDetail;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;

/**
 * Tien ich xuat hoa don ban hang ra file PDF ho tro tieng Viet Unicode.
 */
public class PdfExportUtil {

    private static BaseFont loadVietnameseFont() throws Exception {
        String[] candidates = {
                "C:\\Windows\\Fonts\\arial.ttf",
                "C:\\Windows\\Fonts\\segoeui.ttf",
                "C:\\Windows\\Fonts\\tahoma.ttf",
                "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
        };
        for (String path : candidates) {
            if (new File(path).exists()) {
                return BaseFont.createFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            }
        }
        return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
    }

    public static void exportInvoice(Invoice invoice, File targetFile) throws Exception {
        BaseFont bf = loadVietnameseFont();
        Font titleFont = new Font(bf, 16, Font.BOLD, new Color(25, 118, 210));
        Font subTitleFont = new Font(bf, 10, Font.NORMAL, Color.DARK_GRAY);
        Font headerFont = new Font(bf, 10, Font.BOLD, Color.WHITE);
        Font boldFont = new Font(bf, 10, Font.BOLD, Color.BLACK);
        Font normalFont = new Font(bf, 10, Font.NORMAL, Color.BLACK);

        Document doc = new Document(PageSize.A5, 28, 28, 28, 28);
        try (FileOutputStream fos = new FileOutputStream(targetFile)) {
            PdfWriter.getInstance(doc, fos);
            doc.open();

            Paragraph store = new Paragraph("SIÊU THỊ MINI UTC MART", titleFont);
            store.setAlignment(Element.ALIGN_CENTER);
            doc.add(store);

            Paragraph addr = new Paragraph("Địa chỉ: Số 3 Cầu Giấy, Hà Nội | Hotline: 1900-2026\n\n", subTitleFont);
            addr.setAlignment(Element.ALIGN_CENTER);
            doc.add(addr);

            Paragraph title = new Paragraph("HÓA ĐƠN BÁN LẺ", new Font(bf, 13, Font.BOLD));
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10f);
            doc.add(title);

            doc.add(new Paragraph("Mã hóa đơn: " + invoice.getMaHd(), boldFont));
            doc.add(new Paragraph("Ngày lập: " + FormatUtil.formatDisplayDateTime(invoice.getNgayLap()), normalFont));
            doc.add(new Paragraph("Thu ngân: " + (invoice.getTenNv() != null ? invoice.getTenNv() : invoice.getMaNv()), normalFont));
            String customerName = (invoice.getTenKh() != null && !invoice.getTenKh().isEmpty())
                    ? invoice.getTenKh() : "Khách vãng lai";
            doc.add(new Paragraph("Khách hàng: " + customerName, normalFont));
            doc.add(new Paragraph("Phương thức thanh toán: " + invoice.getPhuongThucTt(), normalFont));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(new float[]{1.0f, 4.2f, 1.2f, 2.0f, 2.2f});
            table.setWidthPercentage(100);

            String[] headers = {"STT", "Tên sản phẩm", "SL", "Đơn giá", "Thành tiền"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(new Color(25, 118, 210));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(6f);
                table.addCell(cell);
            }

            int idx = 1;
            for (InvoiceDetail d : invoice.getChiTiet()) {
                table.addCell(makeCell(String.valueOf(idx++), normalFont, Element.ALIGN_CENTER));
                table.addCell(makeCell(d.getTenSp(), normalFont, Element.ALIGN_LEFT));
                table.addCell(makeCell(String.valueOf(d.getSoLuong()), normalFont, Element.ALIGN_CENTER));
                table.addCell(makeCell(FormatUtil.formatNumber(d.getDonGia()), normalFont, Element.ALIGN_RIGHT));
                table.addCell(makeCell(FormatUtil.formatNumber(d.getThanhTien()), normalFont, Element.ALIGN_RIGHT));
            }
            doc.add(table);

            doc.add(new Paragraph(" "));
            Paragraph sum1 = new Paragraph("Tổng tiền hàng: " + FormatUtil.formatCurrency(invoice.getTongTienHang()), normalFont);
            sum1.setAlignment(Element.ALIGN_RIGHT);
            doc.add(sum1);

            Paragraph sum2 = new Paragraph("Giảm giá: -" + FormatUtil.formatCurrency(invoice.getGiamGia()), normalFont);
            sum2.setAlignment(Element.ALIGN_RIGHT);
            doc.add(sum2);

            Paragraph sum3 = new Paragraph("THÀNH TIỀN THANH TOÁN: " + FormatUtil.formatCurrency(invoice.getThanhToan()), boldFont);
            sum3.setAlignment(Element.ALIGN_RIGHT);
            doc.add(sum3);

            Paragraph sum4 = new Paragraph("Tiền khách đưa: " + FormatUtil.formatCurrency(invoice.getTienKhachDua())
                    + " | Tiền thừa: " + FormatUtil.formatCurrency(invoice.getTienThua()), normalFont);
            sum4.setAlignment(Element.ALIGN_RIGHT);
            doc.add(sum4);

            Paragraph footer = new Paragraph("\nCảm ơn quý khách và hẹn gặp lại!", subTitleFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            doc.add(footer);

            doc.close();
        }
    }

    private static PdfPCell makeCell(String text, Font font, int align) {
        PdfPCell c = new PdfPCell(new Phrase(text == null ? "" : text, font));
        c.setHorizontalAlignment(align);
        c.setPadding(5f);
        return c;
    }
}
