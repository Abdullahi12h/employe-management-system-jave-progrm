package com.ems.util;

import com.ems.model.Employee;
import com.ems.model.Payroll;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.*;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PDFExportUtil {

    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
    private static final Font SUBTITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.GRAY);
    private static final Font HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
    private static final Font TEXT_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
    private static final Font BOLD_TEXT_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
    private static final Font FOOTER_FONT = FontFactory.getFont(FontFactory.HELVETICA, 8, Font.ITALIC, Color.LIGHT_GRAY);

    /**
     * Exports the list of employees to a PDF table.
     */
    public static void exportEmployeeList(File file, List<Employee> employees) throws IOException, DocumentException {
        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, new FileOutputStream(file));
        document.open();

        // Title
        Paragraph title = new Paragraph("EMPLOYEE DIRECTORY", TITLE_FONT);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);

        // Table
        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.2f, 2f, 2.5f, 1.5f, 1.5f, 2f, 1.2f});

        // Headers
        String[] headers = {"Code", "Name", "Email", "Phone", "Department", "Position", "Status"};
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, HEADER_FONT));
            cell.setBackgroundColor(new Color(0, 51, 102)); // Dark Blue
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(6);
            table.addCell(cell);
        }

        // Data Rows
        for (Employee emp : employees) {
            table.addCell(new PdfPCell(new Phrase(emp.getEmployeeCode(), TEXT_FONT)));
            table.addCell(new PdfPCell(new Phrase(emp.getFullName(), TEXT_FONT)));
            table.addCell(new PdfPCell(new Phrase(emp.getEmail(), TEXT_FONT)));
            table.addCell(new PdfPCell(new Phrase(emp.getPhone() != null ? emp.getPhone() : "", TEXT_FONT)));
            table.addCell(new PdfPCell(new Phrase(emp.getDepartmentName() != null ? emp.getDepartmentName() : "", TEXT_FONT)));
            table.addCell(new PdfPCell(new Phrase(emp.getPositionTitle() != null ? emp.getPositionTitle() : "", TEXT_FONT)));
            
            PdfPCell statusCell = new PdfPCell(new Phrase(emp.getStatus(), TEXT_FONT));
            if ("ACTIVE".equals(emp.getStatus())) {
                statusCell.setBackgroundColor(new Color(220, 245, 220)); // Light Green
            } else if ("INACTIVE".equals(emp.getStatus()) || "TERMINATED".equals(emp.getStatus())) {
                statusCell.setBackgroundColor(new Color(255, 220, 220)); // Light Red
            }
            table.addCell(statusCell);
        }

        document.add(table);
        document.close();
    }

    /**
     * Exports an elegant, professional Payslip to PDF.
     */
    public static void exportPayslip(File file, Payroll payroll) throws IOException, DocumentException {
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, new FileOutputStream(file));
        document.open();

        // 1. Header Box
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        headerTable.setWidths(new float[]{3f, 2f});
        
        PdfPCell companyCell = new PdfPCell();
        companyCell.setBorder(Rectangle.NO_BORDER);
        companyCell.addElement(new Paragraph("ENTERPRISE INC.", TITLE_FONT));
        companyCell.addElement(new Paragraph("Official Employee Payslip", SUBTITLE_FONT));
        headerTable.addCell(companyCell);

        PdfPCell receiptCell = new PdfPCell();
        receiptCell.setBorder(Rectangle.NO_BORDER);
        receiptCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        receiptCell.addElement(new Paragraph("Payslip ID: PAY-" + String.format("%04d", payroll.getId()), BOLD_TEXT_FONT));
        receiptCell.addElement(new Paragraph("Date: " + LocalDateString(payroll.getCreatedAt() != null ? payroll.getCreatedAt().toLocalDate() : null), TEXT_FONT));
        headerTable.addCell(receiptCell);

        document.add(headerTable);
        document.add(new Paragraph("\n"));
        
        // Draw line
        Paragraph line = new Paragraph("----------------------------------------------------------------------------------------------------------------------------------");
        line.setFont(FOOTER_FONT);
        document.add(line);
        document.add(new Paragraph("\n"));

        // 2. Employee Details
        PdfPTable detailsTable = new PdfPTable(4);
        detailsTable.setWidthPercentage(100);
        detailsTable.setWidths(new float[]{1.5f, 2f, 1.5f, 2f});

        addDetailRow(detailsTable, "Employee Code:", payroll.getEmployeeCode());
        addDetailRow(detailsTable, "Pay Period Start:", LocalDateString(payroll.getPayPeriodStart()));
        addDetailRow(detailsTable, "Employee Name:", payroll.getEmployeeName());
        addDetailRow(detailsTable, "Pay Period End:", LocalDateString(payroll.getPayPeriodEnd()));
        addDetailRow(detailsTable, "Department:", payroll.getDepartmentName());
        addDetailRow(detailsTable, "Job Title:", payroll.getPositionTitle());

        detailsTable.setSpacingAfter(20);
        document.add(detailsTable);

        // 3. Earnings & Deductions Table
        PdfPTable breakdownTable = new PdfPTable(4);
        breakdownTable.setWidthPercentage(100);
        breakdownTable.setWidths(new float[]{2f, 1.5f, 2f, 1.5f});

        // Header cells
        PdfPCell earnHeader = new PdfPCell(new Phrase("Earnings", HEADER_FONT));
        earnHeader.setBackgroundColor(new Color(0, 51, 102));
        earnHeader.setPadding(6);
        breakdownTable.addCell(earnHeader);

        PdfPCell earnAmtHeader = new PdfPCell(new Phrase("Amount ($)", HEADER_FONT));
        earnAmtHeader.setBackgroundColor(new Color(0, 51, 102));
        earnAmtHeader.setPadding(6);
        earnAmtHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);
        breakdownTable.addCell(earnAmtHeader);

        PdfPCell dedHeader = new PdfPCell(new Phrase("Deductions", HEADER_FONT));
        dedHeader.setBackgroundColor(new Color(0, 51, 102));
        dedHeader.setPadding(6);
        breakdownTable.addCell(dedHeader);

        PdfPCell dedAmtHeader = new PdfPCell(new Phrase("Amount ($)", HEADER_FONT));
        dedAmtHeader.setBackgroundColor(new Color(0, 51, 102));
        dedAmtHeader.setPadding(6);
        dedAmtHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);
        breakdownTable.addCell(dedAmtHeader);

        // Row 1: Basic Salary & Tax
        breakdownTable.addCell(new PdfPCell(new Phrase("Basic Salary", TEXT_FONT)));
        breakdownTable.addCell(createRightAlignedCell(String.format("%.2f", payroll.getBasicSalary())));
        breakdownTable.addCell(new PdfPCell(new Phrase("Income Tax", TEXT_FONT)));
        breakdownTable.addCell(createRightAlignedCell(String.format("%.2f", payroll.getTax())));

        // Row 2: Allowance & Other Deductions
        breakdownTable.addCell(new PdfPCell(new Phrase("Allowance", TEXT_FONT)));
        breakdownTable.addCell(createRightAlignedCell(String.format("%.2f", payroll.getAllowance())));
        breakdownTable.addCell(new PdfPCell(new Phrase("Deductions", TEXT_FONT)));
        breakdownTable.addCell(createRightAlignedCell(String.format("%.2f", payroll.getDeduction())));

        // Row 3: Bonus & Empty
        breakdownTable.addCell(new PdfPCell(new Phrase("Bonus", TEXT_FONT)));
        breakdownTable.addCell(createRightAlignedCell(String.format("%.2f", payroll.getBonus())));
        breakdownTable.addCell(new PdfPCell(new Phrase("", TEXT_FONT)));
        breakdownTable.addCell(createRightAlignedCell(""));

        // Totals
        double totalEarnings = payroll.getBasicSalary() + payroll.getAllowance() + payroll.getBonus();
        double totalDeductions = payroll.getTax() + payroll.getDeduction();

        PdfPCell totalEarnLabel = new PdfPCell(new Phrase("Total Earnings", BOLD_TEXT_FONT));
        totalEarnLabel.setBackgroundColor(Color.LIGHT_GRAY);
        breakdownTable.addCell(totalEarnLabel);

        PdfPCell totalEarnVal = createRightAlignedCell(String.format("%.2f", totalEarnings));
        totalEarnVal.setBackgroundColor(Color.LIGHT_GRAY);
        breakdownTable.addCell(totalEarnVal);

        PdfPCell totalDedLabel = new PdfPCell(new Phrase("Total Deductions", BOLD_TEXT_FONT));
        totalDedLabel.setBackgroundColor(Color.LIGHT_GRAY);
        breakdownTable.addCell(totalDedLabel);

        PdfPCell totalDedVal = createRightAlignedCell(String.format("%.2f", totalDeductions));
        totalDedVal.setBackgroundColor(Color.LIGHT_GRAY);
        breakdownTable.addCell(totalDedVal);

        breakdownTable.setSpacingAfter(25);
        document.add(breakdownTable);

        // 4. Net Salary Card
        PdfPTable netTable = new PdfPTable(2);
        netTable.setWidthPercentage(50);
        netTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
        
        PdfPCell netLabel = new PdfPCell(new Phrase("NET SALARY:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.WHITE)));
        netLabel.setBackgroundColor(new Color(0, 102, 51)); // Green
        netLabel.setPadding(8);
        netLabel.setHorizontalAlignment(Element.ALIGN_LEFT);
        netTable.addCell(netLabel);

        PdfPCell netVal = new PdfPCell(new Phrase(String.format("$ %.2f", payroll.getNetSalary()), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.WHITE)));
        netVal.setBackgroundColor(new Color(0, 102, 51));
        netVal.setPadding(8);
        netVal.setHorizontalAlignment(Element.ALIGN_RIGHT);
        netTable.addCell(netVal);

        document.add(netTable);
        document.add(new Paragraph("\n\n\n\n"));

        // 5. Signatures
        PdfPTable sigTable = new PdfPTable(2);
        sigTable.setWidthPercentage(100);
        sigTable.setWidths(new float[]{1f, 1f});

        PdfPCell leftSig = new PdfPCell();
        leftSig.setBorder(Rectangle.NO_BORDER);
        leftSig.addElement(new Paragraph("__________________________", TEXT_FONT));
        leftSig.addElement(new Paragraph("Employee Signature", BOLD_TEXT_FONT));
        sigTable.addCell(leftSig);

        PdfPCell rightSig = new PdfPCell();
        rightSig.setBorder(Rectangle.NO_BORDER);
        rightSig.setHorizontalAlignment(Element.ALIGN_RIGHT);
        rightSig.addElement(new Paragraph("__________________________", TEXT_FONT));
        rightSig.addElement(new Paragraph("Authorized Signatory", BOLD_TEXT_FONT));
        sigTable.addCell(rightSig);

        document.add(sigTable);

        // Footer
        document.add(new Paragraph("\n\n"));
        Paragraph footer = new Paragraph("This payslip is computer-generated. No physical seal is required.", FOOTER_FONT);
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);

        document.close();
    }

    private static void addDetailRow(PdfPTable table, String label, String value) {
        PdfPCell cellLabel = new PdfPCell(new Phrase(label, BOLD_TEXT_FONT));
        cellLabel.setBorder(Rectangle.NO_BORDER);
        cellLabel.setPadding(4);
        table.addCell(cellLabel);

        PdfPCell cellVal = new PdfPCell(new Phrase(value != null ? value : "", TEXT_FONT));
        cellVal.setBorder(Rectangle.NO_BORDER);
        cellVal.setPadding(4);
        table.addCell(cellVal);
    }

    private static PdfPCell createRightAlignedCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, TEXT_FONT));
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cell.setPadding(5);
        return cell;
    }

    private static String LocalDateString(java.time.LocalDate date) {
        if (date == null) return "";
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }
}
