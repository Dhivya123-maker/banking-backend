package com.bank.bank_backend.service;

import com.bank.bank_backend.model.entity.Account;
import com.bank.bank_backend.model.entity.Transaction;
import com.bank.bank_backend.model.entity.User;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Slf4j
public class PdfService {

    public byte[] generateStatement(Account account, User user, List<Transaction> transactions,
                                    LocalDateTime startDate, LocalDateTime endDate) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // Header
            addHeader(document, account, user, startDate, endDate);

            // Account Summary
            addAccountSummary(document, account);

            // Transactions Table
            addTransactionsTable(document, transactions);

            // Footer with Summary
            addFooter(document, transactions);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            log.error("Error generating PDF statement", e);
            throw new RuntimeException("Failed to generate statement");
        }
    }

    private void addHeader(Document document, Account account, User user,
                           LocalDateTime startDate, LocalDateTime endDate) {
        // Bank Name
        Paragraph bankName = new Paragraph("DIGITAL BANK")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(5);
        document.add(bankName);

        // Statement Title
        Paragraph title = new Paragraph("ACCOUNT STATEMENT")
                .setFontSize(16)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(title);

        // Customer Details
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

        Table headerTable = new Table(2);
        headerTable.setWidth(UnitValue.createPercentValue(100));

        headerTable.addCell(createCell("Customer Name:", true));
        headerTable.addCell(createCell(user.getFullName(), false));

        headerTable.addCell(createCell("Account Number:", true));
        headerTable.addCell(createCell(account.getAccountNumber(), false));

        headerTable.addCell(createCell("Account Type:", true));
        headerTable.addCell(createCell(account.getAccountType(), false));

        headerTable.addCell(createCell("Statement Period:", true));
        headerTable.addCell(createCell(startDate.format(formatter) + " to " + endDate.format(formatter), false));

        headerTable.addCell(createCell("Generated On:", true));
        headerTable.addCell(createCell(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm")), false));

        document.add(headerTable);
        document.add(new Paragraph("\n"));
    }

    private void addAccountSummary(Document document, Account account) {
        Paragraph summaryTitle = new Paragraph("Account Summary")
                .setFontSize(14)
                .setBold()
                .setMarginBottom(10);
        document.add(summaryTitle);

        Table summaryTable = new Table(2);
        summaryTable.setWidth(UnitValue.createPercentValue(100));

        summaryTable.addCell(createCell("Current Balance:", true));
        summaryTable.addCell(createCell("₹ " + String.format("%,.2f", account.getBalance()), false));

        summaryTable.addCell(createCell("Available Balance:", true));
        summaryTable.addCell(createCell("₹ " + String.format("%,.2f", account.getAvailableBalance()), false));

        document.add(summaryTable);
        document.add(new Paragraph("\n"));
    }

    private void addTransactionsTable(Document document, List<Transaction> transactions) {
        Paragraph transactionsTitle = new Paragraph("Transaction Details")
                .setFontSize(14)
                .setBold()
                .setMarginBottom(10);
        document.add(transactionsTitle);

        float[] columnWidths = {15, 20, 30, 15, 20};
        Table table = new Table(columnWidths);
        table.setWidth(UnitValue.createPercentValue(100));

        // Header
        table.addHeaderCell(createHeaderCell("Date"));
        table.addHeaderCell(createHeaderCell("Type"));
        table.addHeaderCell(createHeaderCell("Description"));
        table.addHeaderCell(createHeaderCell("Reference"));
        table.addHeaderCell(createHeaderCell("Amount (₹)"));

        // Rows
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
        for (Transaction txn : transactions) {
            table.addCell(createCell(txn.getCreatedAt().format(formatter), false));
            table.addCell(createCell(txn.getTransactionType(), false));
            table.addCell(createCell(txn.getDescription(), false));
            table.addCell(createCell(txn.getReferenceNumber(), false));

            String amount = String.format("%,.2f", txn.getAmount());
            if (isCredit(txn.getTransactionType())) {
                amount = "+ " + amount;
            } else {
                amount = "- " + amount;
            }
            table.addCell(createCell(amount, false));
        }

        document.add(table);
    }

    private void addFooter(Document document, List<Transaction> transactions) {
        document.add(new Paragraph("\n"));

        BigDecimal totalCredit = transactions.stream()
                .filter(t -> isCredit(t.getTransactionType()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDebit = transactions.stream()
                .filter(t -> !isCredit(t.getTransactionType()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Table summaryTable = new Table(2);
        summaryTable.setWidth(UnitValue.createPercentValue(50));

        summaryTable.addCell(createCell("Total Credits:", true));
        summaryTable.addCell(createCell("₹ " + String.format("%,.2f", totalCredit), false));

        summaryTable.addCell(createCell("Total Debits:", true));
        summaryTable.addCell(createCell("₹ " + String.format("%,.2f", totalDebit), false));

        document.add(summaryTable);

        // Disclaimer
        document.add(new Paragraph("\n\n"));
        Paragraph disclaimer = new Paragraph("This is a computer-generated statement and does not require a signature.")
                .setFontSize(8)
                .setItalic()
                .setTextAlignment(TextAlignment.CENTER);
        document.add(disclaimer);
    }

    private Cell createHeaderCell(String text) {
        return new Cell()
                .add(new Paragraph(text).setBold())
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setTextAlignment(TextAlignment.CENTER)
                .setPadding(5);
    }

    private Cell createCell(String text, boolean bold) {
        Paragraph p = new Paragraph(text);
        if (bold) {
            p.setBold();
        }
        return new Cell()
                .add(p)
                .setBorder(Border.NO_BORDER)
                .setPadding(5);
    }

    private boolean isCredit(String transactionType) {
        return transactionType.equals("DEPOSIT") ||
                transactionType.equals("TRANSFER_IN") ||
                transactionType.equals("INTEREST_CREDIT");
    }
}