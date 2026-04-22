package com.smt.reporting.controller;

import com.lowagie.text.Document;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;

import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.batch.core.Job;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final JdbcTemplate jdbcTemplate;
    private final JobLauncher jobLauncher;
    private final Job dailyTrafficReport;

    @GetMapping("/download/pdf")
    public ResponseEntity<byte[]> downloadRealPdfReport() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Paragraph title = new Paragraph("Sistema de Monitoramento de Tráfego - SMT",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18));
            title.setAlignment(Paragraph.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            Paragraph subtitle = new Paragraph("Relatório Oficial de Infrações - Região Metropolitana do Recife");
            subtitle.setSpacingAfter(15);
            document.add(subtitle);

            String sql = "SELECT license_plate, location_id, detected_speed_kmh, speed_limit_kmh, status " +
                    "FROM infractions ORDER BY occurred_at DESC LIMIT 50";
            List<Map<String, Object>> infrações = jdbcTemplate.queryForList(sql);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);

            String[] headers = { "Placa", "Local", "Velocidade", "Limite", "Status" };
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
                cell.setBackgroundColor(Color.LIGHT_GRAY);
                cell.setPadding(5);
                table.addCell(cell);
            }

            for (Map<String, Object> row : infrações) {
                table.addCell(String.valueOf(row.get("license_plate")));
                table.addCell(String.valueOf(row.get("location_id")));
                table.addCell(row.get("detected_speed_kmh") + " km/h");
                table.addCell(row.get("speed_limit_kmh") + " km/h");
                table.addCell(String.valueOf(row.get("status")));
            }

            document.add(table);
            document.close();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar PDF real", e);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "relatorio_oficial_smt.pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .body(out.toByteArray());
    }

    @PostMapping("/trigger")
    public String triggerReport(@RequestParam("date") String date) throws Exception {
        JobParameters params = new JobParametersBuilder()
                .addString("reportDate", date)
                .addLong("time", System.currentTimeMillis())
                .toJobParameters();

        jobLauncher.run(dailyTrafficReport, params);
        return "Processamento do relatório para " + date + " iniciado!";
    }
}