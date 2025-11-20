package com.example.invoice.service.service;

import com.example.common.dto.invoice.InvoiceCreateMessage;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;

@Service
public class PdfGeneratorService {

    public void generateInvoice(InvoiceCreateMessage message) {
        File directory = new File("faturalar");
        if (!directory.exists()) {
            directory.mkdirs();
        }

        String fileName = "faturalar/fatura_" + message.orderId() + ".pdf";

        try (FileOutputStream fos = new FileOutputStream(fileName)) {
            Document document = new Document();
            PdfWriter.getInstance(document, fos);
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 20, Font.BOLD);
            Paragraph title = new Paragraph("E-TICARET FATURASI", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" ")); // Boşluk

            document.add(new Paragraph("Sipariş No: " + message.orderId()));
            document.add(new Paragraph("Tarih: " + message.createdAt()));
            document.add(new Paragraph("Müşteri: " + message.customerEmail()));

            String address = message.street() + " " + message.city() + "/" + message.state();
            document.add(new Paragraph("Adres: " + address));
            document.add(new Paragraph("------------------------------------------------"));

            for (var item : message.items()) {
                String line = String.format("• %s (x%d) - %s TL",
                        item.productName(), item.quantity(), item.lineTotal());
                document.add(new Paragraph(line));
            }

            document.add(new Paragraph("------------------------------------------------"));
            Font totalFont = new Font(Font.HELVETICA, 16, Font.BOLD);
            Paragraph total = new Paragraph("GENEL TOPLAM: " + message.totalAmount() + " TL", totalFont);
            total.setAlignment(Element.ALIGN_RIGHT);
            document.add(total);

            document.close();
            System.out.println(" Fatura oluşturuldu: " + fileName);

        } catch (Exception e) {
            System.err.println(" PDF hatası: " + e.getMessage());
            e.printStackTrace();
        }
    }
}