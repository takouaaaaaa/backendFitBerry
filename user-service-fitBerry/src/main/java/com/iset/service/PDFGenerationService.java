package com.iset.service;

import com.iset.entity.PlanNutritionnel;
import com.itextpdf.text.*;
import com.itextpdf.text.Font;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;

import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class PDFGenerationService {
    
    private static final Font TITLE_FONT = new Font(Font.FontFamily.HELVETICA, 24, Font.BOLD, new BaseColor(155, 126, 222));
    private static final Font HEADING_FONT = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, new BaseColor(51, 51, 51));
    private static final Font SUBHEADING_FONT = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, new BaseColor(102, 102, 102));
    private static final Font NORMAL_FONT = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, new BaseColor(51, 51, 51));
    private static final Font SMALL_FONT = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, new BaseColor(102, 102, 102));
    
    public byte[] generatePlanPDF(PlanNutritionnel plan) throws Exception {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 50, 50, 50, 50);
        
        try {
            PdfWriter.getInstance(document, outputStream);
            document.open();
            
            addHeader(document, plan);
            addSpacer(document, 20);
            
            addDescription(document, plan);
            addSpacer(document, 15);
            
            addNutritionalInfo(document, plan);
            addSpacer(document, 15);
            
            addRecommendations(document, plan);
            addSpacer(document, 20);
            
            addFooter(document, plan);
            
            document.close();
            
        } catch (Exception e) {
            document.close();
            throw new RuntimeException("Error generating PDF", e);
        }
        
        return outputStream.toByteArray();
    }
    
    private void addHeader(Document document, PlanNutritionnel plan) throws DocumentException {
        Paragraph title = new Paragraph(plan.getTitre(), TITLE_FONT);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(10);
        document.add(title);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
        String dateStr = plan.getCreatedAt().format(formatter);
        Paragraph date = new Paragraph("Generated on: " + dateStr, SMALL_FONT);
        date.setAlignment(Element.ALIGN_CENTER);
        document.add(date);
        
        LineSeparator line = new LineSeparator();
        line.setLineColor(new BaseColor(155, 126, 222));
        line.setLineWidth(2);
        document.add(new Chunk(line));
    }
    
    private void addDescription(Document document, PlanNutritionnel plan) throws DocumentException {
        Paragraph heading = new Paragraph("Plan Overview", HEADING_FONT);
        heading.setSpacingBefore(10);
        heading.setSpacingAfter(10);
        document.add(heading);
        
        Paragraph description = new Paragraph(plan.getDescription(), NORMAL_FONT);
        description.setAlignment(Element.ALIGN_JUSTIFIED);
        document.add(description);
    }
    
    private void addNutritionalInfo(Document document, PlanNutritionnel plan) throws DocumentException {
        Paragraph heading = new Paragraph("Daily Nutritional Targets", HEADING_FONT);
        heading.setSpacingBefore(10);
        heading.setSpacingAfter(15);
        document.add(heading);
        
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(10);
        
        PdfPCell headerCell = new PdfPCell();
        headerCell.setBackgroundColor(new BaseColor(155, 126, 222));
        headerCell.setPadding(10);
        headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        
        PdfPCell nutrientHeader = new PdfPCell(new Phrase("Nutrient", new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.WHITE)));
        nutrientHeader.setBackgroundColor(new BaseColor(155, 126, 222));
        nutrientHeader.setPadding(10);
        nutrientHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(nutrientHeader);
        
        PdfPCell amountHeader = new PdfPCell(new Phrase("Daily Target", new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.WHITE)));
        amountHeader.setBackgroundColor(new BaseColor(155, 126, 222));
        amountHeader.setPadding(10);
        amountHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(amountHeader);
        
        addTableRow(table, "Calories", plan.getCalories() + " kcal");
        addTableRow(table, "Proteins", plan.getProteins() + " g");
        addTableRow(table, "Carbohydrates", plan.getCarbs() + " g");
        addTableRow(table, "Fats", plan.getFats() + " g");
        
        document.add(table);
    }
    
    private void addTableRow(PdfPTable table, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, SUBHEADING_FONT));
        labelCell.setPadding(8);
        labelCell.setBorder(Rectangle.BOTTOM);
        labelCell.setBorderColor(new BaseColor(230, 230, 230));
        table.addCell(labelCell);
        
        PdfPCell valueCell = new PdfPCell(new Phrase(value, NORMAL_FONT));
        valueCell.setPadding(8);
        valueCell.setBorder(Rectangle.BOTTOM);
        valueCell.setBorderColor(new BaseColor(230, 230, 230));
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(valueCell);
    }
    
    private void addRecommendations(Document document, PlanNutritionnel plan) throws DocumentException {
        Paragraph heading = new Paragraph("Detailed Recommendations", HEADING_FONT);
        heading.setSpacingBefore(10);
        heading.setSpacingAfter(15);
        document.add(heading);
        
        String[] lines = plan.getRecommendations().split("\n");
        for (String line : lines) {
            if (line.trim().isEmpty()) {
                addSpacer(document, 5);
            } else if (line.trim().endsWith(":")) {
                Paragraph subHeading = new Paragraph(line.trim(), SUBHEADING_FONT);
                subHeading.setSpacingBefore(10);
                subHeading.setSpacingAfter(5);
                document.add(subHeading);
            } else if (line.trim().startsWith("-")) {
                Paragraph bullet = new Paragraph(line.trim(), NORMAL_FONT);
                bullet.setIndentationLeft(20);
                bullet.setFirstLineIndent(-15);
                document.add(bullet);
            } else {
                Paragraph text = new Paragraph(line.trim(), NORMAL_FONT);
                text.setAlignment(Element.ALIGN_JUSTIFIED);
                document.add(text);
            }
        }
    }
    
    private void addFooter(Document document, PlanNutritionnel plan) throws DocumentException {
        LineSeparator line = new LineSeparator();
        line.setLineColor(new BaseColor(155, 126, 222));
        line.setLineWidth(1);
        document.add(new Chunk(line));
        
        Paragraph footer = new Paragraph("FitBerry Nutrition Platform", SMALL_FONT);
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(10);
        document.add(footer);
        
        Paragraph disclaimer = new Paragraph(
            "This nutrition plan is generated based on your profile. Please consult with a healthcare professional before making significant dietary changes.",
            new Font(Font.FontFamily.HELVETICA, 8, Font.ITALIC, new BaseColor(150, 150, 150))
        );
        disclaimer.setAlignment(Element.ALIGN_CENTER);
        disclaimer.setSpacingBefore(5);
        document.add(disclaimer);
    }
    
    private void addSpacer(Document document, float space) throws DocumentException {
        Paragraph spacer = new Paragraph(" ");
        spacer.setSpacingAfter(space);
        document.add(spacer);
    }
}