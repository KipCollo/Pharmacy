package com.kipcollo.reports;

import com.kipcollo.orders.RevenueReportResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import java.io.IOException;
import java.util.Objects;
import org.springframework.stereotype.Service;

import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    public byte[] generateRevenuePdf(List<RevenueReportResponse> rows) throws JRException {
        try (InputStream template = new ClassPathResource("reports/revenue_report.jrxml").getInputStream()) {
            JasperReport jasperReport = JasperCompileManager.compileReport(template);

            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(rows == null ? List.of() : rows);

            BigDecimal total = (rows == null ? List.<RevenueReportResponse>of() : rows).stream()
                    .filter(Objects::nonNull)
                    .map(r -> r.getRevenue() == null ? BigDecimal.ZERO : r.getRevenue())
                    .reduce(BigDecimal.ZERO, (a, b) -> a.add(b));

            Map<String, Object> params = new HashMap<>();
            params.put("TOTAL_REVENUE", total);

            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource);

            return JasperExportManager.exportReportToPdf(jasperPrint);
        } catch (IOException ioe) {
            throw new JRException("Failed to load report template", ioe);
        }
    }

}
