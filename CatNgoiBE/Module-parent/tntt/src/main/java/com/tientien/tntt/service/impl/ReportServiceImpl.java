package com.tientien.tntt.service.impl;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.*;
import com.tientien.tntt.entity.Attendance;
import com.tientien.tntt.entity.Attendance.AttendanceStatus;
import com.tientien.tntt.entity.Enrollment;
import com.tientien.tntt.entity.Student;
import com.tientien.tntt.repository.AttendanceRepository;
import com.tientien.tntt.repository.EnrollmentRepository;
import com.tientien.tntt.repository.StudentRepository;
import com.tientien.tntt.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.awt.Color;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("MM/yyyy");

    @Override
    public ResponseEntity<ApiResponse<MonthlyReportDTO>> generateMonthlyReport(YearMonth yearMonth, Long classId) {
        try {
            LocalDate startDate = yearMonth.atDay(1);
            LocalDate endDate = yearMonth.atEndOfMonth();
            
            List<Student> students;
            if (classId != null) {
                students = enrollmentRepository.findStudentsByClassAndAcademicYear(classId, String.valueOf(yearMonth.getYear()));
            } else {
                students = studentRepository.findAll();
            }
            
            List<LocalDate[]> sundays = getSundaysInMonth(startDate, endDate);
            
            MonthlyReportDTO.MonthlyReportDTOBuilder reportBuilder = MonthlyReportDTO.builder()
                    .year(yearMonth.getYear())
                    .month(yearMonth.getMonthValue())
                    .monthName(yearMonth.getMonth().getDisplayName(TextStyle.FULL, new Locale("vi")));
            
            List<WeeklySummaryDTO> weeklySummaries = new ArrayList<>();
            
            for (int i = 0; i < sundays.size(); i++) {
                LocalDate[] sunday = sundays.get(i);
                LocalDate weekStart = sunday[0];
                LocalDate weekEnd = sunday[1];
                
                List<WeeklyStudentReportDTO> weekData = calculateWeeklyAttendance(students, weekStart, weekEnd);
                
                switch (i) {
                    case 0 -> reportBuilder.week1(weekData);
                    case 1 -> reportBuilder.week2(weekData);
                    case 2 -> reportBuilder.week3(weekData);
                    case 3 -> reportBuilder.week4(weekData);
                    case 4 -> reportBuilder.week5(weekData);
                }
                
                WeeklySummaryDTO summary = calculateWeeklySummary(weekData, i + 1, weekStart, weekEnd);
                weeklySummaries.add(summary);
            }
            
            MonthlySummaryDTO monthlySummary = calculateMonthlySummary(students, startDate, endDate);
            
            reportBuilder.weeklySummaries(weeklySummaries);
            reportBuilder.monthlySummary(monthlySummary);
            
            return ResponseEntity.ok(ApiResponse.success("Monthly report generated successfully", reportBuilder.build()));
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("ERROR", "Failed to generate monthly report: " + e.getMessage()));
        }
    }

    private List<LocalDate[]> getSundaysInMonth(LocalDate startDate, LocalDate endDate) {
        List<LocalDate[]> sundays = new ArrayList<>();
        LocalDate current = startDate;
        
        while (current.isBefore(endDate) || current.isEqual(endDate)) {
            if (current.getDayOfWeek() == DayOfWeek.SUNDAY) {
                sundays.add(new LocalDate[]{current, current});
            }
            current = current.plusDays(1);
        }
        
        return sundays;
    }

    private List<WeeklyStudentReportDTO> calculateWeeklyAttendance(List<Student> students, LocalDate weekStart, LocalDate weekEnd) {
        List<WeeklyStudentReportDTO> weekData = new ArrayList<>();
        int stt = 1;
        
        for (Student student : students) {
            List<Attendance> attendances = attendanceRepository
                    .findByStudentIdAndAttendanceDateBetween(student.getId(), weekStart, weekEnd);
            
            int totalSessions = attendances.size();
            int present = (int) attendances.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count();
            int absent = (int) attendances.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count();
            int late = (int) attendances.stream().filter(a -> a.getStatus() == AttendanceStatus.LATE).count();

            // 3 buổi đi muộn quy đổi = 1 buổi vắng, trừ vào tử số khi tính tỷ lệ chuyên cần
            int lateConverted = late / 3;
            double attendanceRate = totalSessions > 0 ?
                    ((double) (present + late - lateConverted) / totalSessions) * 100 : 0.0;
            
            WeeklyStudentReportDTO dto = WeeklyStudentReportDTO.builder()
                    .stt(stt++)
                    .studentCode(student.getStudentCode())
                    .christianName(student.getChristianName() != null ? student.getChristianName() : "")
                    .fullName(student.getFullName())
                    .totalSessions(totalSessions)
                    .present(present)
                    .absent(absent)
                    .late(late)
                    .attendanceRate(Math.round(attendanceRate * 10.0) / 10.0)
                    .build();
            
            weekData.add(dto);
        }
        
        return weekData;
    }

    private WeeklySummaryDTO calculateWeeklySummary(List<WeeklyStudentReportDTO> weekData, int weekNumber, 
                                                     LocalDate weekStart, LocalDate weekEnd) {
        double avgPresent = weekData.stream().mapToInt(WeeklyStudentReportDTO::getPresent).average().orElse(0.0);
        double avgAbsent = weekData.stream().mapToInt(WeeklyStudentReportDTO::getAbsent).average().orElse(0.0);
        double avgLate = weekData.stream().mapToInt(WeeklyStudentReportDTO::getLate).average().orElse(0.0);
        
        return WeeklySummaryDTO.builder()
                .weekNumber(weekNumber)
                .startDate(weekStart.format(DATE_FORMATTER))
                .endDate(weekEnd.format(DATE_FORMATTER))
                .avgPresent(Math.round(avgPresent * 10.0) / 10.0)
                .avgAbsent(Math.round(avgAbsent * 10.0) / 10.0)
                .avgLate(Math.round(avgLate * 10.0) / 10.0)
                .totalStudents(weekData.size())
                .build();
    }

    // Recomputed directly from the same countTotalSessions/countAttendedSessions repository
    // methods used by StudentServiceImpl/ClassServiceImpl (PRESENT+LATE attended, ALL statuses
    // incl. EXCUSED in total) — the previous version rebuilt "total" from WeeklySummaryDTO's
    // rounded averages, which has no avgExcused field, so EXCUSED sessions silently vanished
    // from the monthly total/rate even though calculateWeeklyAttendance counted them per week.
    private MonthlySummaryDTO calculateMonthlySummary(List<Student> students, LocalDate startDate, LocalDate endDate) {
        int totalStudents = students.size();
        long totalSessions = 0;
        double sumRate = 0.0;

        String bestStudent = "N/A";
        double bestStudentRate = -1.0;
        String worstStudent = "N/A";
        double worstStudentRate = 101.0;

        for (Student student : students) {
            long total = attendanceRepository.countTotalSessions(student.getId(), startDate, endDate);
            long attended = attendanceRepository.countAttendedSessions(student.getId(), startDate, endDate);
            double rate = total > 0 ? (attended * 100.0 / total) : 0.0;

            totalSessions += total;
            sumRate += rate;

            if (rate > bestStudentRate) {
                bestStudentRate = rate;
                bestStudent = student.getFullName();
            }
            if (rate < worstStudentRate) {
                worstStudentRate = rate;
                worstStudent = student.getFullName();
            }
        }

        double avgAttendanceRate = totalStudents > 0 ? sumRate / totalStudents : 0.0;

        return MonthlySummaryDTO.builder()
                .totalStudents(totalStudents)
                .totalSessions((int) totalSessions)
                .avgAttendanceRate(Math.round(avgAttendanceRate * 10.0) / 10.0)
                .bestStudent(bestStudent)
                .bestStudentRate(bestStudentRate >= 0 ? Math.round(bestStudentRate * 10.0) / 10.0 : 0.0)
                .worstStudent(worstStudent)
                .worstStudentRate(worstStudentRate <= 100 ? Math.round(worstStudentRate * 10.0) / 10.0 : 0.0)
                .build();
    }

    @Override
    public ResponseEntity<byte[]> exportMonthlyReportToExcel(YearMonth yearMonth, Long classId) {
        try {
            ResponseEntity<ApiResponse<MonthlyReportDTO>> response = generateMonthlyReport(yearMonth, classId);
            if (response.getBody() == null || response.getBody().getData() == null) {
                return ResponseEntity.internalServerError().build();
            }
            MonthlyReportDTO report = response.getBody().getData();
            
            try (XSSFWorkbook workbook = new XSSFWorkbook()) {
                // Create weekly sheets
                createWeeklySheets(workbook, report);
                
                // Create summary sheet
                createSummarySheet(workbook, report);
                
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                workbook.write(outputStream);
                
                String filename = String.format("BaoCaoDiemDanh_%s_%s.xlsx", 
                        report.getMonthName(), report.getYear());
                
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .body(outputStream.toByteArray());
            }
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    private void createWeeklySheets(XSSFWorkbook workbook, MonthlyReportDTO report) {
        List<List<WeeklyStudentReportDTO>> weeks = Arrays.asList(
                report.getWeek1(), report.getWeek2(), report.getWeek3(), 
                report.getWeek4(), report.getWeek5()
        ).stream().filter(Objects::nonNull).collect(Collectors.toList());
        
        Sheet sheet = workbook.createSheet("BaoCao");
        
        // Create header style
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        
        // Create week header style
        CellStyle weekHeaderStyle = workbook.createCellStyle();
        Font weekHeaderFont = workbook.createFont();
        weekHeaderFont.setBold(true);
        weekHeaderFont.setFontHeightInPoints((short) 11);
        weekHeaderFont.setColor(IndexedColors.BLUE.getIndex());
        weekHeaderStyle.setFont(weekHeaderFont);
        
        // Create data style
        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setBorderBottom(BorderStyle.THIN);
        dataStyle.setBorderTop(BorderStyle.THIN);
        dataStyle.setBorderLeft(BorderStyle.THIN);
        dataStyle.setBorderRight(BorderStyle.THIN);
        
        int currentRow = 0;
        
        for (int i = 0; i < weeks.size(); i++) {
            List<WeeklyStudentReportDTO> weekData = weeks.get(i);
            if (weekData == null || weekData.isEmpty()) continue;
            
            WeeklySummaryDTO summary = report.getWeeklySummaries().get(i);
            
            // Add week header
            Row weekHeaderRow = sheet.createRow(currentRow++);
            Cell weekHeaderCell = weekHeaderRow.createCell(0);
            weekHeaderCell.setCellValue("TUẦN " + (i + 1) + " (" + summary.getStartDate() + ")");
            weekHeaderCell.setCellStyle(weekHeaderStyle);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(currentRow - 1, currentRow - 1, 0, 8));
            
            // Create table header
            Row headerRow = sheet.createRow(currentRow++);
            String[] headers = {"STT", "Mã HV", "Tên Thánh", "Họ tên", "Tổng buổi", "Có mặt", "Vắng", "Muộn", "Tỷ lệ (%)"};
            for (int j = 0; j < headers.length; j++) {
                Cell cell = headerRow.createCell(j);
                cell.setCellValue(headers[j]);
                cell.setCellStyle(headerStyle);
                sheet.autoSizeColumn(j);
            }
            
            // Create data rows
            for (int rowNum = 0; rowNum < weekData.size(); rowNum++) {
                WeeklyStudentReportDTO dto = weekData.get(rowNum);
                Row row = sheet.createRow(currentRow++);
                
                row.createCell(0).setCellValue(dto.getStt());
                row.createCell(1).setCellValue(dto.getStudentCode());
                row.createCell(2).setCellValue(dto.getChristianName());
                row.createCell(3).setCellValue(dto.getFullName());
                row.createCell(4).setCellValue(dto.getTotalSessions());
                row.createCell(5).setCellValue(dto.getPresent());
                row.createCell(6).setCellValue(dto.getAbsent());
                row.createCell(7).setCellValue(dto.getLate());
                row.createCell(8).setCellValue(dto.getAttendanceRate());
                
                for (int j = 0; j < 9; j++) {
                    row.getCell(j).setCellStyle(dataStyle);
                }
            }
            
            // Add weekly summary
            if (summary != null) {
                Row summaryLabelRow = sheet.createRow(currentRow++);
                Row summaryDataRow = sheet.createRow(currentRow++);
                
                summaryLabelRow.createCell(0).setCellValue("Tổng kết tuần:");
                summaryDataRow.createCell(0).setCellValue("Trung bình có mặt:");
                summaryDataRow.createCell(1).setCellValue(summary.getAvgPresent());
                summaryDataRow.createCell(2).setCellValue("Trung bình vắng:");
                summaryDataRow.createCell(3).setCellValue(summary.getAvgAbsent());
                summaryDataRow.createCell(4).setCellValue("Trung bình muộn:");
                summaryDataRow.createCell(5).setCellValue(summary.getAvgLate());
            }
            
            // Add empty row between weeks
            currentRow++;
        }
    }

    private void createSummarySheet(XSSFWorkbook workbook, MonthlyReportDTO report) {
        Sheet sheet = workbook.createSheet("TongKet");
        
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 14);
        headerStyle.setFont(headerFont);
        
        CellStyle labelStyle = workbook.createCellStyle();
        Font labelFont = workbook.createFont();
        labelFont.setBold(true);
        labelStyle.setFont(labelFont);
        
        // Title
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("TỔNG KẾT THÁNG " + report.getMonthName() + " " + report.getYear());
        titleCell.setCellStyle(headerStyle);
        
        // Monthly summary
        MonthlySummaryDTO summary = report.getMonthlySummary();
        int row = 2;
        if (summary != null) {
            
            Row row1 = sheet.createRow(row++);
            row1.createCell(0).setCellValue("Tổng số học viên:");
            row1.createCell(1).setCellValue(summary.getTotalStudents());
            
            Row row2 = sheet.createRow(row++);
            row2.createCell(0).setCellValue("Tổng buổi học:");
            row2.createCell(1).setCellValue(summary.getTotalSessions());
            
            Row row3 = sheet.createRow(row++);
            row3.createCell(0).setCellValue("Tỷ lệ đi học trung bình:");
            row3.createCell(1).setCellValue(summary.getAvgAttendanceRate() + "%");
            
            Row row4 = sheet.createRow(row++);
            row4.createCell(0).setCellValue("Học viên tốt nhất:");
            row4.createCell(1).setCellValue(summary.getBestStudent());
            
            Row row5 = sheet.createRow(row++);
            row5.createCell(0).setCellValue("Học viên kém nhất:");
            row5.createCell(1).setCellValue(summary.getWorstStudent());
        }
        
        // Weekly summaries
        row = summary != null ? 8 : 2;
        Row weeklyHeader = sheet.createRow(row++);
        weeklyHeader.createCell(0).setCellValue("Tổng kết các tuần:");
        weeklyHeader.getCell(0).setCellStyle(labelStyle);
        
        String[] weekHeaders = {"Tuần", "Từ ngày", "Đến ngày", "TB Có mặt", "TB Vắng", "TB Muộn", "Số HV"};
        Row headerRow = sheet.createRow(row++);
        for (int i = 0; i < weekHeaders.length; i++) {
            headerRow.createCell(i).setCellValue(weekHeaders[i]);
        }
        
        for (WeeklySummaryDTO weekSummary : report.getWeeklySummaries()) {
            Row dataRow = sheet.createRow(row++);
            dataRow.createCell(0).setCellValue(weekSummary.getWeekNumber());
            dataRow.createCell(1).setCellValue(weekSummary.getStartDate());
            dataRow.createCell(2).setCellValue(weekSummary.getEndDate());
            dataRow.createCell(3).setCellValue(weekSummary.getAvgPresent());
            dataRow.createCell(4).setCellValue(weekSummary.getAvgAbsent());
            dataRow.createCell(5).setCellValue(weekSummary.getAvgLate());
            dataRow.createCell(6).setCellValue(weekSummary.getTotalStudents());
        }
        
        sheet.autoSizeColumn(0);
    }

    @Override
    public ResponseEntity<byte[]> exportMonthlyReportToPdf(YearMonth yearMonth, Long classId) {
        try {
            ResponseEntity<ApiResponse<MonthlyReportDTO>> response = generateMonthlyReport(yearMonth, classId);
            if (response.getBody() == null || response.getBody().getData() == null) {
                return ResponseEntity.internalServerError().build();
            }
            MonthlyReportDTO report = response.getBody().getData();
            
            com.lowagie.text.Document document = new com.lowagie.text.Document();
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            
            com.lowagie.text.pdf.PdfWriter writer = com.lowagie.text.pdf.PdfWriter.getInstance(document, outputStream);
            document.open();
            
            // Add title
            com.lowagie.text.Font titleFont = new com.lowagie.text.Font(
                    com.lowagie.text.Font.HELVETICA, 18, com.lowagie.text.Font.BOLD);
            com.lowagie.text.Paragraph title = new com.lowagie.text.Paragraph(
                    "BÁO CÁO ĐIỂM DANH THÁNG " + report.getMonthName() + " " + report.getYear(), titleFont);
            title.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            title.setSpacingAfter(20f);
            document.add(title);
            
            // Add weekly reports
            List<List<WeeklyStudentReportDTO>> weeks = Arrays.asList(
                    report.getWeek1(), report.getWeek2(), report.getWeek3(), 
                    report.getWeek4(), report.getWeek5()
            ).stream().filter(Objects::nonNull).collect(Collectors.toList());
            
            for (int i = 0; i < weeks.size(); i++) {
                List<WeeklyStudentReportDTO> weekData = weeks.get(i);
                if (weekData == null || weekData.isEmpty()) continue;
                
                WeeklySummaryDTO summary = report.getWeeklySummaries().get(i);
                
                // Week title
                com.lowagie.text.Font weekFont = new com.lowagie.text.Font(
                        com.lowagie.text.Font.HELVETICA, 14, com.lowagie.text.Font.BOLD);
                com.lowagie.text.Paragraph weekTitle = new com.lowagie.text.Paragraph(
                        "TUẦN " + (i + 1) + " (" + summary.getStartDate() + ")", weekFont);
                weekTitle.setSpacingAfter(10f);
                document.add(weekTitle);
                
                // Create table
                com.lowagie.text.Table table = new com.lowagie.text.Table(9);
                table.setWidth(100);
                table.setPadding(3);
                
                // Add headers
                String[] headers = {"STT", "Mã HV", "Tên Thánh", "Họ tên", "Tổng buổi", "Có mặt", "Vắng", "Muộn", "Tỷ lệ (%)"};
                com.lowagie.text.Font headerFont = new com.lowagie.text.Font(
                        com.lowagie.text.Font.HELVETICA, 10, com.lowagie.text.Font.BOLD);
                for (String header : headers) {
                    com.lowagie.text.Cell cell = new com.lowagie.text.Cell(new com.lowagie.text.Phrase(header, headerFont));
                    cell.setHeader(true);
                    cell.setBackgroundColor(new Color(200, 200, 200));
                    table.addCell(cell);
                }
                table.endHeaders();
                
                // Add data
                com.lowagie.text.Font dataFont = new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 9);
                for (WeeklyStudentReportDTO dto : weekData) {
                    table.addCell(new com.lowagie.text.Cell(String.valueOf(dto.getStt())));
                    table.addCell(new com.lowagie.text.Cell(dto.getStudentCode()));
                    table.addCell(new com.lowagie.text.Cell(dto.getChristianName()));
                    table.addCell(new com.lowagie.text.Cell(dto.getFullName()));
                    table.addCell(new com.lowagie.text.Cell(String.valueOf(dto.getTotalSessions())));
                    table.addCell(new com.lowagie.text.Cell(String.valueOf(dto.getPresent())));
                    table.addCell(new com.lowagie.text.Cell(String.valueOf(dto.getAbsent())));
                    table.addCell(new com.lowagie.text.Cell(String.valueOf(dto.getLate())));
                    table.addCell(new com.lowagie.text.Cell(String.valueOf(dto.getAttendanceRate())));
                }
                
                document.add(table);
                
                // Add weekly summary
                com.lowagie.text.Paragraph summaryPara = new com.lowagie.text.Paragraph(
                        "\nTổng kết tuần: TB Có mặt: " + summary.getAvgPresent() + 
                        ", TB Vắng: " + summary.getAvgAbsent() + 
                        ", TB Muộn: " + summary.getAvgLate(), dataFont);
                summaryPara.setSpacingAfter(20f);
                document.add(summaryPara);
            }
            
            // Add monthly summary page
            document.newPage();
            
            com.lowagie.text.Font summaryFont = new com.lowagie.text.Font(
                    com.lowagie.text.Font.HELVETICA, 14, com.lowagie.text.Font.BOLD);
            com.lowagie.text.Paragraph summaryTitle = new com.lowagie.text.Paragraph("TỔNG KẾT THÁNG", summaryFont);
            summaryTitle.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            summaryTitle.setSpacingAfter(20f);
            document.add(summaryTitle);
            
            MonthlySummaryDTO monthlySummary = report.getMonthlySummary();
            if (monthlySummary != null) {
                com.lowagie.text.Font dataFont = new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 11);
                
                com.lowagie.text.Paragraph p1 = new com.lowagie.text.Paragraph(
                        "Tổng số học viên: " + monthlySummary.getTotalStudents(), dataFont);
                p1.setSpacingAfter(5f);
                document.add(p1);
                
                com.lowagie.text.Paragraph p2 = new com.lowagie.text.Paragraph(
                        "Tổng buổi học: " + monthlySummary.getTotalSessions(), dataFont);
                p2.setSpacingAfter(5f);
                document.add(p2);
                
                com.lowagie.text.Paragraph p3 = new com.lowagie.text.Paragraph(
                        "Tỷ lệ đi học trung bình: " + monthlySummary.getAvgAttendanceRate() + "%", dataFont);
                p3.setSpacingAfter(5f);
                document.add(p3);
                
                com.lowagie.text.Paragraph p4 = new com.lowagie.text.Paragraph(
                        "Học viên tốt nhất: " + monthlySummary.getBestStudent(), dataFont);
                p4.setSpacingAfter(5f);
                document.add(p4);
                
                com.lowagie.text.Paragraph p5 = new com.lowagie.text.Paragraph(
                        "Học viên kém nhất: " + monthlySummary.getWorstStudent(), dataFont);
                p5.setSpacingAfter(20f);
                document.add(p5);
            }
            
            document.close();
            
            String filename = String.format("BaoCaoDiemDanh_%s_%s.pdf", 
                    report.getMonthName(), report.getYear());
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(outputStream.toByteArray());
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<StudentRankingDTO>>> getTopAttendanceStudents(
            LocalDate startDate, LocalDate endDate, String academicYear, Long classId, int limit) {
        try {
            // Org policy: rank by fewest effective absences first (0-absence students fill
            // the list before any 1-absence student is considered), tie-broken by most
            // sessions attended. A student with a single absence out of a single session
            // can no longer outrank a genuinely regular attendee just by hitting 100%.
            List<StudentRankingDTO> topStudents = buildRankingData(academicYear, classId).stream()
                    .sorted(Comparator.comparing(StudentRankingDTO::getAbsentCount)
                            .thenComparing(Comparator.comparing(StudentRankingDTO::getAttendedSessions).reversed()))
                    .limit(limit)
                    .collect(Collectors.toList());

            for (int i = 0; i < topStudents.size(); i++) {
                topStudents.get(i).setRank(i + 1);
            }

            return ResponseEntity.ok(ApiResponse.success(topStudents));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("ERROR", "Failed to get top attendance students: " + e.getMessage()));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<StudentRankingDTO>>> getLowAttendanceStudents(
            LocalDate startDate, LocalDate endDate, String academicYear, Long classId) {
        try {
            // Org policy: max 3 absences allowed per school year (2 excused absences count
            // as 1), so a single effective absence already warrants a warning — independent
            // of whatever also appears in the top-attendance list. Every qualifying student
            // is returned (no limit) since this is a compliance list, not a top-N ranking —
            // capping it could hide an at-risk student behind others with more absences.
            List<StudentRankingDTO> lowStudents = buildRankingData(academicYear, classId).stream()
                    .filter(s -> s.getAbsentCount() >= 1)
                    .sorted(Comparator.comparing(StudentRankingDTO::getAbsentCount).reversed()
                            .thenComparing(StudentRankingDTO::getAttendedSessions))
                    .collect(Collectors.toList());

            for (int i = 0; i < lowStudents.size(); i++) {
                lowStudents.get(i).setRank(i + 1);
            }

            return ResponseEntity.ok(ApiResponse.success(lowStudents));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("ERROR", "Failed to get low attendance students: " + e.getMessage()));
        }
    }

    /**
     * Builds per-student attendance stats for the top/needs-improvement lists. Always spans
     * the full school year (Aug 1 – Jul 31), regardless of any date range the caller uses for
     * other reports, because the org's absence cap is a school-year policy, not a per-range one.
     */
    private List<StudentRankingDTO> buildRankingData(String academicYear, Long classId) {
        LocalDate[] yearRange = academicYearRange(academicYear);
        LocalDate yearStart = yearRange[0];
        LocalDate yearEnd = yearRange[1];

        List<Enrollment> enrollments = classId != null
                ? enrollmentRepository.findByClassEntityIdAndAcademicYear(classId, academicYear)
                : enrollmentRepository.findByAcademicYear(academicYear);

        List<StudentRankingDTO> result = new ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            Student student = enrollment.getStudent();
            List<Attendance> attendances = attendanceRepository
                    .findByStudentIdAndAttendanceDateBetween(student.getId(), yearStart, yearEnd);

            long present = attendances.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count();
            long late = attendances.stream().filter(a -> a.getStatus() == AttendanceStatus.LATE).count();
            long absent = attendances.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count();
            long excused = attendances.stream().filter(a -> a.getStatus() == AttendanceStatus.EXCUSED).count();
            long total = attendances.size();
            long attended = present + late;

            // 2 excused absences = 1 effective absence; 3 late = 1 effective absence
            long lateConverted = late / 3;
            long excusedConverted = excused / 2;
            long convertedAbsence = excusedConverted + lateConverted;
            long effectiveAbsence = absent + convertedAbsence;
            double rate = total > 0 ? ((attended - lateConverted) * 100.0) / total : 0.0;

            result.add(StudentRankingDTO.builder()
                    .studentId(student.getId())
                    .studentCode(student.getStudentCode())
                    .fullName(student.getFullName())
                    .className(enrollment.getClassEntity() != null ? enrollment.getClassEntity().getClassName() : null)
                    .academicYear(academicYear)
                    .attendanceRate(Math.round(rate * 10.0) / 10.0)
                    .attendedSessions(attended)
                    .totalSessions(total)
                    .absentCount(effectiveAbsence)
                    .convertedAbsentCount(convertedAbsence)
                    .build());
        }
        return result;
    }

    private LocalDate[] academicYearRange(String academicYear) {
        int startYear;
        try {
            startYear = Integer.parseInt(academicYear.split("-")[0].trim());
        } catch (Exception e) {
            // Malformed academicYear string — fall back to whichever school year contains today
            LocalDate now = LocalDate.now();
            startYear = now.getMonthValue() >= 8 ? now.getYear() : now.getYear() - 1;
        }
        return new LocalDate[]{LocalDate.of(startYear, 8, 1), LocalDate.of(startYear + 1, 7, 31)};
    }
}
