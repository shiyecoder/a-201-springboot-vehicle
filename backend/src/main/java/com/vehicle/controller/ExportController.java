package com.vehicle.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vehicle.entity.VehicleApply;
import com.vehicle.entity.VehicleRepair;
import com.vehicle.entity.VehicleViolation;
import com.vehicle.mapper.VehicleApplyMapper;
import com.vehicle.mapper.VehicleRepairMapper;
import com.vehicle.mapper.VehicleViolationMapper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * 数据导出控制器 — 基于 Apache POI 导出 Excel
 */
@RestController
@RequestMapping("/export")
public class ExportController {

    @Autowired
    private VehicleApplyMapper applyMapper;

    @Autowired
    private VehicleRepairMapper repairMapper;

    @Autowired
    private VehicleViolationMapper violationMapper;

    /**
     * 导出用车记录
     */
    @GetMapping("/apply")
    public void exportApply(@RequestParam(required = false) String status, HttpServletResponse response) throws IOException {
        LambdaQueryWrapper<VehicleApply> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(VehicleApply::getStatus, status);
        }
        wrapper.orderByDesc(VehicleApply::getApplyTime);
        List<VehicleApply> list = applyMapper.selectList(wrapper);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("用车记录");

        CellStyle headerStyle = createHeaderStyle(workbook);
        String[] headers = {"申请人", "用车事由", "出发地", "目的地", "开始时间", "预计归还", "实际归还", "乘坐人数", "行驶里程(km)", "状态", "审批人", "申请时间"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        int rowNum = 1;
        for (VehicleApply a : list) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(a.getApplyUserName() != null ? a.getApplyUserName() : "");
            row.createCell(1).setCellValue(a.getReason() != null ? a.getReason() : "");
            row.createCell(2).setCellValue(a.getDeparture() != null ? a.getDeparture() : "");
            row.createCell(3).setCellValue(a.getDestination() != null ? a.getDestination() : "");
            row.createCell(4).setCellValue(a.getStartTime() != null ? sdf.format(a.getStartTime()) : "");
            row.createCell(5).setCellValue(a.getExpectedEndTime() != null ? sdf.format(a.getExpectedEndTime()) : "");
            row.createCell(6).setCellValue(a.getActualEndTime() != null ? sdf.format(a.getActualEndTime()) : "");
            row.createCell(7).setCellValue(a.getPassengerCount() != null ? a.getPassengerCount() : 0);
            row.createCell(8).setCellValue(a.getMileage() != null ? a.getMileage().doubleValue() : 0);
            row.createCell(9).setCellValue(a.getStatus() != null ? a.getStatus() : "");
            row.createCell(10).setCellValue(a.getApproveUserName() != null ? a.getApproveUserName() : "");
            row.createCell(11).setCellValue(a.getApplyTime() != null ? sdf.format(a.getApplyTime()) : "");
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        writeExcel(response, workbook, "用车记录");
    }

    /**
     * 导出维修记录
     */
    @GetMapping("/repair")
    public void exportRepair(HttpServletResponse response) throws IOException {
        List<VehicleRepair> list = repairMapper.selectList(
                new LambdaQueryWrapper<VehicleRepair>().orderByDesc(VehicleRepair::getRepairDate));

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("维修记录");

        CellStyle headerStyle = createHeaderStyle(workbook);
        String[] headers = {"车牌号", "维修类型", "故障描述", "维修厂家", "送修日期", "完成日期", "预估费用", "实际费用", "状态"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        int rowNum = 1;
        for (VehicleRepair r : list) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(r.getPlateNumber() != null ? r.getPlateNumber() : "");
            row.createCell(1).setCellValue(r.getRepairType() != null ? r.getRepairType() : "");
            row.createCell(2).setCellValue(r.getDescription() != null ? r.getDescription() : "");
            row.createCell(3).setCellValue(r.getRepairShop() != null ? r.getRepairShop() : "");
            row.createCell(4).setCellValue(r.getRepairDate() != null ? sdf.format(r.getRepairDate()) : "");
            row.createCell(5).setCellValue(r.getActualFinishDate() != null ? sdf.format(r.getActualFinishDate()) : "");
            row.createCell(6).setCellValue(r.getEstimatedCost() != null ? r.getEstimatedCost().doubleValue() : 0);
            row.createCell(7).setCellValue(r.getActualCost() != null ? r.getActualCost().doubleValue() : 0);
            row.createCell(8).setCellValue(r.getStatus() != null ? r.getStatus() : "");
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        writeExcel(response, workbook, "维修记录");
    }

    /**
     * 导出违章记录
     */
    @GetMapping("/violation")
    public void exportViolation(HttpServletResponse response) throws IOException {
        List<VehicleViolation> list = violationMapper.selectList(
                new LambdaQueryWrapper<VehicleViolation>().orderByDesc(VehicleViolation::getViolationTime));

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("违章记录");

        CellStyle headerStyle = createHeaderStyle(workbook);
        String[] headers = {"车牌号", "驾驶员", "违章类型", "违章时间", "违章地点", "罚款金额", "扣分", "处理状态"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        int rowNum = 1;
        for (VehicleViolation v : list) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(v.getPlateNumber() != null ? v.getPlateNumber() : "");
            row.createCell(1).setCellValue(v.getDriverName() != null ? v.getDriverName() : "");
            row.createCell(2).setCellValue(v.getViolationType() != null ? v.getViolationType() : "");
            row.createCell(3).setCellValue(v.getViolationTime() != null ? sdf.format(v.getViolationTime()) : "");
            row.createCell(4).setCellValue(v.getViolationPlace() != null ? v.getViolationPlace() : "");
            row.createCell(5).setCellValue(v.getFineAmount() != null ? v.getFineAmount().doubleValue() : 0);
            row.createCell(6).setCellValue(v.getDeductPoints() != null ? v.getDeductPoints() : 0);
            row.createCell(7).setCellValue(v.getStatus() != null ? v.getStatus() : "");
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        writeExcel(response, workbook, "违章记录");
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private void writeExcel(HttpServletResponse response, Workbook workbook, String fileName) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName + ".xlsx", "UTF-8"));
        workbook.write(response.getOutputStream());
        workbook.close();
    }
}
