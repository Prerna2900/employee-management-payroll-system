package com.employee.employee_managment.service;

import com.employee.employee_managment.dto.AllowanceResponse;
import com.employee.employee_managment.dto.DeductionResponse;
import com.employee.employee_managment.dto.PayslipResponse;
import com.employee.employee_managment.entity.AllowanceType;
import com.employee.employee_managment.entity.PaymentStatus;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class PayslipPdfService {

    private static final Color NAVY = new Color(15, 23, 42);
    private static final Color PURPLE = new Color(109, 40, 217);
    private static final Color SLATE = new Color(100, 116, 139);
    private static final Color LIGHT = new Color(244, 245, 249);
    private static final Color SUCCESS = new Color(5, 150, 105);
    private static final Color BORDER = new Color(226, 232, 240);

    private static final Font COMPANY_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, NAVY);
    private static final Font SMALL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, SLATE);
    private static final Font LABEL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, SLATE);
    private static final Font VALUE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, NAVY);
    private static final Font SECTION_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
    private static final Font BODY_FONT = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, NAVY);
    private static final Font BOLD_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, NAVY);
    private static final Font NET_LABEL_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
    private static final Font NET_VALUE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, Color.WHITE);
    private static final Font PAID_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, SUCCESS);

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public byte[] render(PayslipResponse slip) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 42, 42, 40, 40);
        try {
            PdfWriter.getInstance(document, output);
            document.open();

            document.add(header(slip));
            document.add(spacer(6));
            document.add(employeeInfo(slip));
            document.add(spacer(14));
            document.add(earningsAndDeductions(slip));
            document.add(spacer(14));
            document.add(netPayBox(slip));
            document.add(spacer(18));
            document.add(footer(slip));

            document.close();
            return output.toByteArray();
        } catch (DocumentException ex) {
            throw new IllegalStateException("Could not generate the payslip PDF", ex);
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
    }

    private PdfPTable header(PayslipResponse slip) {
        PdfPTable table = new PdfPTable(new float[]{2.2f, 1f});
        table.setWidthPercentage(100);

        PdfPCell companyCell = borderlessCell();
        companyCell.addElement(new Paragraph(slip.companyName(), COMPANY_FONT));
        if (slip.companyAddress() != null && !slip.companyAddress().isBlank()) {
            companyCell.addElement(new Paragraph(slip.companyAddress(), SMALL_FONT));
        }
        String contact = joinContact(slip.companyEmail(), slip.companyPhone());
        if (!contact.isBlank()) {
            companyCell.addElement(new Paragraph(contact, SMALL_FONT));
        }

        PdfPCell titleCell = borderlessCell();
        titleCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        Paragraph title = new Paragraph("PAYSLIP", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, PURPLE));
        title.setAlignment(Element.ALIGN_RIGHT);
        titleCell.addElement(title);
        Paragraph period = new Paragraph(slip.monthLabel(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, NAVY));
        period.setAlignment(Element.ALIGN_RIGHT);
        titleCell.addElement(period);
        Paragraph code = new Paragraph("Payroll #" + slip.payrollId(), SMALL_FONT);
        code.setAlignment(Element.ALIGN_RIGHT);
        titleCell.addElement(code);

        table.addCell(companyCell);
        table.addCell(titleCell);

        PdfPTable combined = new PdfPTable(1);
        combined.setWidthPercentage(100);
        PdfPCell top = borderlessCell();
        top.addElement(table);
        top.setBorderWidthBottom(1.2f);
        top.setBorderColorBottom(PURPLE);
        top.setPaddingBottom(10);
        combined.addCell(top);
        return combined;
    }

    private PdfPTable employeeInfo(PayslipResponse slip) {
        PdfPTable table = new PdfPTable(new float[]{1f, 2.1f, 1f, 2.1f});
        table.setWidthPercentage(100);
        addInfo(table, "Employee", slip.employeeName());
        addInfo(table, "Employee ID", slip.employeeCode());
        addInfo(table, "Department", slip.departmentName());
        addInfo(table, "Designation", slip.designation());
        addInfo(table, "Date of joining", formatDate(slip.joiningDate()));
        addInfo(table, "Pay period", slip.monthLabel());
        addInfo(table, "Payment status", slip.paymentStatus() == PaymentStatus.PAID ? "Paid" : "Pending");
        addInfo(table, "Payment date", slip.paymentDate() == null ? "—" : formatDate(slip.paymentDate()));
        return table;
    }

    private PdfPTable earningsAndDeductions(PayslipResponse slip) {
        PdfPTable container = new PdfPTable(new float[]{1f, 1f});
        container.setWidthPercentage(100);
        container.setSpacingBefore(2);

        PdfPCell earnings = sectionTable("EARNINGS", earningsRows(slip), slip);
        PdfPCell deductions = sectionTable("DEDUCTIONS", deductionRows(slip), slip);
        earnings.setPaddingRight(5);
        deductions.setPaddingLeft(5);
        container.addCell(earnings);
        container.addCell(deductions);
        return container;
    }

    private PdfPTable earningsRows(PayslipResponse slip) {
        PdfPTable table = new PdfPTable(new float[]{2.4f, 1.2f});
        table.setWidthPercentage(100);
        row(table, "Basic salary", money(slip, slip.basicSalary()), false);
        for (AllowanceResponse allowance : slip.allowances()) {
            if (allowance.type() == AllowanceType.ALLOWANCE) {
                row(table, allowance.name(), money(slip, allowance.amount()), false);
            }
        }
        for (AllowanceResponse allowance : slip.allowances()) {
            if (allowance.type() == AllowanceType.BONUS) {
                row(table, allowance.name() + " (bonus)", money(slip, allowance.amount()), false);
            }
        }
        row(table, "Gross earnings", money(slip, slip.grossSalary()), true);
        return table;
    }

    private PdfPTable deductionRows(PayslipResponse slip) {
        PdfPTable table = new PdfPTable(new float[]{2.4f, 1.2f});
        table.setWidthPercentage(100);
        List<DeductionResponse> deductions = slip.deductions();
        if (deductions.isEmpty()) {
            row(table, "No fixed deductions", "—", false);
        } else {
            for (DeductionResponse deduction : deductions) {
                row(table, deduction.name(), money(slip, deduction.amount()), false);
            }
        }
        row(table, "Tax (payroll rate)", money(slip, slip.taxAmount()), false);
        row(table, "Total deductions", money(slip, slip.totalDeductions()), true);
        return table;
    }

    private PdfPCell sectionTable(String title, PdfPTable content, PayslipResponse slip) {
        PdfPTable wrapper = new PdfPTable(1);
        wrapper.setWidthPercentage(100);

        PdfPCell header = new PdfPCell(new Phrase(title, SECTION_FONT));
        header.setBackgroundColor(NAVY);
        header.setBorder(0);
        header.setPadding(8);
        wrapper.addCell(header);

        PdfPCell body = new PdfPCell(content);
        body.setBorderColor(BORDER);
        body.setBorderWidth(1);
        body.setPadding(8);
        body.setBackgroundColor(Color.WHITE);
        wrapper.addCell(body);

        PdfPCell outer = new PdfPCell(wrapper);
        outer.setBorder(0);
        return outer;
    }

    private void row(PdfPTable table, String label, String value, boolean emphasised) {
        Font labelFont = emphasised ? BOLD_FONT : BODY_FONT;
        Font valueFont = emphasised ? BOLD_FONT : BODY_FONT;

        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(0);
        labelCell.setPaddingTop(5);
        labelCell.setPaddingBottom(5);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(0);
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        valueCell.setPaddingTop(5);
        valueCell.setPaddingBottom(5);

        if (emphasised) {
            labelCell.setBackgroundColor(LIGHT);
            valueCell.setBackgroundColor(LIGHT);
        }
        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private PdfPTable netPayBox(PayslipResponse slip) {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(PURPLE);
        cell.setBorder(0);
        cell.setPadding(14);

        Paragraph label = new Paragraph("NET PAY", NET_LABEL_FONT);
        cell.addElement(label);
        cell.addElement(new Paragraph(money(slip, slip.netSalary()), NET_VALUE_FONT));
        cell.addElement(new Paragraph("Paid via bank transfer", FontFactory.getFont(
                FontFactory.HELVETICA, 8.5f, new Color(221, 214, 254))));
        table.addCell(cell);
        return table;
    }

    private PdfPTable footer(PayslipResponse slip) {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);

        PdfPCell status = borderlessCell();
        String statusText = slip.paymentStatus() == PaymentStatus.PAID
                ? "Payment completed on " + formatDate(slip.paymentDate())
                : "Payment is pending for this pay period";
        Paragraph statusParagraph = new Paragraph(statusText,
                slip.paymentStatus() == PaymentStatus.PAID ? PAID_FONT : LABEL_FONT);
        status.addElement(statusParagraph);
        status.addElement(new Paragraph("Generated on " + slip.generatedAt().format(
                DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")), SMALL_FONT));
        table.addCell(status);

        PdfPCell note = borderlessCell();
        Paragraph noteParagraph = new Paragraph(
                "This is a computer-generated payslip and does not require a signature. "
                        + "Tax shown here is calculated using the configurable payroll tax rate in Settings "
                        + "and is for demonstration purposes only.",
                FontFactory.getFont(FontFactory.HELVETICA, 7.5f, SLATE));
        noteParagraph.setSpacingBefore(12);
        note.addElement(noteParagraph);
        table.addCell(note);

        return table;
    }

    private void addInfo(PdfPTable table, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, LABEL_FONT));
        labelCell.setBorder(0);
        labelCell.setPadding(4);

        PdfPCell valueCell = new PdfPCell(new Phrase(value == null ? "—" : value, VALUE_FONT));
        valueCell.setBorder(0);
        valueCell.setPadding(4);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private PdfPCell borderlessCell() {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(0);
        cell.setPadding(2);
        return cell;
    }

    private Paragraph spacer(float height) {
        Paragraph paragraph = new Paragraph(" ");
        paragraph.setSpacingAfter(height);
        return paragraph;
    }

    private String money(PayslipResponse slip, BigDecimal value) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"));
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        String code = slip.currencyCode() == null || slip.currencyCode().isBlank() ? "" : slip.currencyCode() + " ";
        return code + format.format(value == null ? BigDecimal.ZERO : value);
    }

    private String formatDate(java.time.LocalDate date) {
        return date == null ? "—" : date.format(DATE_FORMAT);
    }

    private String joinContact(String email, String phone) {
        StringBuilder builder = new StringBuilder();
        if (email != null && !email.isBlank()) {
            builder.append(email);
        }
        if (phone != null && !phone.isBlank()) {
            if (!builder.isEmpty()) {
                builder.append("  •  ");
            }
            builder.append(phone);
        }
        return builder.toString();
    }
}
