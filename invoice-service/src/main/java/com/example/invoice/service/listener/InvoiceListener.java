package com.example.invoice.service.listener;

import com.example.common.dto.invoice.InvoiceCreateMessage;
import com.example.invoice.service.service.PdfGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InvoiceListener {

    private final PdfGeneratorService pdfService;

    @RabbitListener(queues = "${INVOICE_QUEUE:invoice.order.created.q}")
    public void handleInvoiceRequest(InvoiceCreateMessage message) {
        System.out.println(" Fatura isteği alındı. Sipariş ID: " + message.orderId());
        pdfService.generateInvoice(message);
    }
}