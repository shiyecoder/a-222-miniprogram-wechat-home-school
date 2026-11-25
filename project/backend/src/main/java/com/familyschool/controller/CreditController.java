package com.familyschool.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.familyschool.common.PageResult;
import com.familyschool.common.Result;
import com.familyschool.entity.CreditHours;
import com.familyschool.entity.SysUser;
import com.familyschool.mapper.CreditHoursMapper;
import com.familyschool.mapper.SysUserMapper;
import com.familyschool.security.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 学时管理Controller
 */
@Api(tags = "学时管理")
@RestController
@RequestMapping("/credit")
public class CreditController {
    
    @Autowired
    private CreditHoursMapper creditHoursMapper;
    
    @Autowired
    private SysUserMapper sysUserMapper;
    
    @ApiOperation("我的学时统计")
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary() {
        Long studentId = SecurityUtils.getUserId();
        if (studentId == null) {
            return Result.unauthorized();
        }
        
        Map<String, Object> summary = new HashMap<>();
        
        BigDecimal totalHours = BigDecimal.ZERO;
        BigDecimal schoolHours = BigDecimal.ZERO;
        BigDecimal collegeHours = BigDecimal.ZERO;
        BigDecimal volunteerHours = BigDecimal.ZERO;
        
        LambdaQueryWrapper<CreditHours> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CreditHours::getStudentId, studentId);
        wrapper.select(CreditHours::getSourceType, CreditHours::getCreditHours);
        
        java.util.List<CreditHours> list = creditHoursMapper.selectList(wrapper);
        for (CreditHours ch : list) {
            BigDecimal hours = ch.getCreditHours();
            if (hours == null) continue;
            totalHours = totalHours.add(hours);
            if (ch.getSourceType() == 1) {
                schoolHours = schoolHours.add(hours);
            } else if (ch.getSourceType() == 2) {
                collegeHours = collegeHours.add(hours);
            } else if (ch.getSourceType() == 3) {
                volunteerHours = volunteerHours.add(hours);
            }
        }
        
        summary.put("totalHours", totalHours);
        summary.put("schoolHours", schoolHours);
        summary.put("collegeHours", collegeHours);
        summary.put("volunteerHours", volunteerHours);
        
        return Result.success(summary);
    }
    
    @ApiOperation("我的学时记录")
    @GetMapping("/records")
    public Result<PageResult<CreditHours>> records(
            @RequestParam(defaultValue = "1") Long pageNum,
            @RequestParam(defaultValue = "10") Long pageSize) {
        Long studentId = SecurityUtils.getUserId();
        if (studentId == null) {
            return Result.unauthorized();
        }
        
        Page<CreditHours> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CreditHours> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CreditHours::getStudentId, studentId);
        wrapper.orderByDesc(CreditHours::getGrantTime);
        
        Page<CreditHours> result = creditHoursMapper.selectPage(page, wrapper);
        PageResult<CreditHours> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }

    @ApiOperation("管理端-学时分页查询")
    @GetMapping("/admin/page")
    public Result<Map<String, Object>> adminPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) Integer sourceType) {

        Page<CreditHours> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CreditHours> wrapper = new LambdaQueryWrapper<>();

        if (sourceType != null) {
            wrapper.eq(CreditHours::getSourceType, sourceType);
        }

        if (studentName != null && !studentName.trim().isEmpty()) {
            LambdaQueryWrapper<SysUser> uw = new LambdaQueryWrapper<>();
            uw.like(SysUser::getRealName, studentName.trim());
            uw.eq(SysUser::getDeleted, 0);
            uw.select(SysUser::getId);
            List<SysUser> matchedUsers = sysUserMapper.selectList(uw);
            if (matchedUsers.isEmpty()) {
                Map<String, Object> emptyResult = new HashMap<>();
                emptyResult.put("records", Collections.emptyList());
                emptyResult.put("total", 0);
                emptyResult.put("stats", buildStats(Collections.emptyList()));
                return Result.success(emptyResult);
            }
            List<Long> userIds = new ArrayList<>();
            for (SysUser u : matchedUsers) {
                userIds.add(u.getId());
            }
            wrapper.in(CreditHours::getStudentId, userIds);
        }

        wrapper.orderByDesc(CreditHours::getGrantTime);
        Page<CreditHours> pageResult = creditHoursMapper.selectPage(page, wrapper);

        Set<Long> studentIds = new HashSet<>();
        Set<Long> operatorIds = new HashSet<>();
        for (CreditHours ch : pageResult.getRecords()) {
            if (ch.getStudentId() != null) studentIds.add(ch.getStudentId());
            if (ch.getOperatorId() != null) operatorIds.add(ch.getOperatorId());
        }

        Map<Long, String> nameMap = new HashMap<>();
        Set<Long> allIds = new HashSet<>();
        allIds.addAll(studentIds);
        allIds.addAll(operatorIds);
        if (!allIds.isEmpty()) {
            List<SysUser> users = sysUserMapper.selectBatchIds(allIds);
            for (SysUser u : users) {
                nameMap.put(u.getId(), u.getRealName());
            }
        }

        for (CreditHours ch : pageResult.getRecords()) {
            ch.setStudentName(nameMap.getOrDefault(ch.getStudentId(), ""));
            ch.setOperatorName(nameMap.getOrDefault(ch.getOperatorId(), ""));
        }

        LambdaQueryWrapper<CreditHours> allWrapper = new LambdaQueryWrapper<>();
        List<CreditHours> allRecords = creditHoursMapper.selectList(allWrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("records", pageResult.getRecords());
        data.put("total", pageResult.getTotal());
        data.put("stats", buildStats(allRecords));

        return Result.success(data);
    }

    private Map<String, Object> buildStats(List<CreditHours> records) {
        int totalCount = records.size();
        BigDecimal schoolHours = BigDecimal.ZERO;
        BigDecimal collegeHours = BigDecimal.ZERO;
        BigDecimal volunteerHours = BigDecimal.ZERO;
        for (CreditHours ch : records) {
            BigDecimal h = ch.getCreditHours();
            if (h == null) continue;
            if (ch.getSourceType() != null) {
                switch (ch.getSourceType()) {
                    case 1: schoolHours = schoolHours.add(h); break;
                    case 2: collegeHours = collegeHours.add(h); break;
                    case 3: volunteerHours = volunteerHours.add(h); break;
                }
            }
        }
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", totalCount);
        stats.put("schoolHours", schoolHours);
        stats.put("collegeHours", collegeHours);
        stats.put("volunteerHours", volunteerHours);
        return stats;
    }

    @ApiOperation("下载导入模板")
    @GetMapping("/admin/template")
    public void downloadTemplate(HttpServletResponse response) throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("学时导入");

        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        String[] headers = {"学号*", "学生姓名*", "来源类型*(1-校级/2-院级/3-志愿)", "来源名称*", "学时数*", "备注"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 20 * 256);
        }

        Object[][] testData = {
                {"2021001", "张三", 1, "校园文化艺术节", 2.0, "积极参与"},
                {"2021002", "李四", 2, "学院学术报告会", 1.5, ""},
                {"2021003", "王五", 1, "校运动会志愿服务", 3.0, "志愿者"},
                {"2021004", "赵六", 3, "社区敬老院慰问", 2.5, "优秀志愿者"},
                {"2021005", "孙七", 2, "专业技能竞赛", 1.0, ""}
        };
        for (int i = 0; i < testData.length; i++) {
            Row row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(testData[i][0].toString());
            row.createCell(1).setCellValue(testData[i][1].toString());
            row.createCell(2).setCellValue(((Number) testData[i][2]).doubleValue());
            row.createCell(3).setCellValue(testData[i][3].toString());
            row.createCell(4).setCellValue(((Number) testData[i][4]).doubleValue());
            row.createCell(5).setCellValue(testData[i][5].toString());
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition",
                "attachment;filename=" + URLEncoder.encode("学时导入模板.xlsx", "UTF-8"));
        OutputStream os = response.getOutputStream();
        workbook.write(os);
        os.flush();
        workbook.close();
    }

    @ApiOperation("导入学时")
    @PostMapping("/admin/import")
    public Result<Map<String, Object>> importCredit(@RequestParam("file") MultipartFile file) {
        Long operatorId = SecurityUtils.getUserId();
        if (operatorId == null) {
            return Result.unauthorized();
        }

        if (file.isEmpty()) {
            return Result.error("请选择要导入的文件");
        }

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                return Result.error("Excel文件内容为空");
            }

            int totalRows = 0;
            int successCount = 0;
            List<String> errors = new ArrayList<>();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String studentNo = getCellStringValue(row.getCell(0));
                if (studentNo == null || studentNo.trim().isEmpty()) continue;

                totalRows++;
                int rowNum = i + 1;

                String studentNameInFile = getCellStringValue(row.getCell(1));
                String sourceTypeStr = getCellStringValue(row.getCell(2));
                String sourceName = getCellStringValue(row.getCell(3));
                String creditHoursStr = getCellStringValue(row.getCell(4));
                String remark = getCellStringValue(row.getCell(5));

                if (studentNameInFile == null || studentNameInFile.trim().isEmpty()) {
                    errors.add("第" + rowNum + "行: 学生姓名不能为空");
                    continue;
                }
                if (sourceTypeStr == null || sourceTypeStr.trim().isEmpty()) {
                    errors.add("第" + rowNum + "行: 来源类型不能为空");
                    continue;
                }
                if (sourceName == null || sourceName.trim().isEmpty()) {
                    errors.add("第" + rowNum + "行: 来源名称不能为空");
                    continue;
                }
                if (creditHoursStr == null || creditHoursStr.trim().isEmpty()) {
                    errors.add("第" + rowNum + "行: 学时数不能为空");
                    continue;
                }

                Integer sourceType;
                try {
                    sourceType = (int) Double.parseDouble(sourceTypeStr.trim());
                    if (sourceType < 1 || sourceType > 3) {
                        errors.add("第" + rowNum + "行: 来源类型只能是1、2或3");
                        continue;
                    }
                } catch (NumberFormatException e) {
                    errors.add("第" + rowNum + "行: 来源类型格式不正确");
                    continue;
                }

                BigDecimal creditHoursVal;
                try {
                    creditHoursVal = new BigDecimal(creditHoursStr.trim());
                    if (creditHoursVal.compareTo(BigDecimal.ZERO) <= 0) {
                        errors.add("第" + rowNum + "行: 学时数必须大于0");
                        continue;
                    }
                } catch (NumberFormatException e) {
                    errors.add("第" + rowNum + "行: 学时数格式不正确");
                    continue;
                }

                SysUser student = sysUserMapper.selectByUsername(studentNo.trim());
                if (student == null) {
                    errors.add("第" + rowNum + "行: 学号 " + studentNo.trim() + " 不存在");
                    continue;
                }
                if (student.getUserType() == null || student.getUserType() != 1) {
                    errors.add("第" + rowNum + "行: 学号 " + studentNo.trim() + " 不是学生用户");
                    continue;
                }

                CreditHours ch = new CreditHours();
                ch.setStudentId(student.getId());
                ch.setSourceType(sourceType);
                ch.setSourceId(0L);
                ch.setSourceName(sourceName.trim());
                ch.setCreditHours(creditHoursVal);
                ch.setGrantTime(LocalDateTime.now());
                ch.setOperatorId(operatorId);
                ch.setRemark(remark != null ? remark.trim() : "Excel导入");
                creditHoursMapper.insert(ch);
                successCount++;
            }

            Map<String, Object> result = new HashMap<>();
            result.put("totalRows", totalRows);
            result.put("successCount", successCount);
            result.put("failCount", totalRows - successCount);
            result.put("errors", errors);

            return Result.success("导入完成：成功 " + successCount + " 条，失败 " + (totalRows - successCount) + " 条", result);
        } catch (Exception e) {
            return Result.error("文件解析失败: " + e.getMessage());
        }
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                double val = cell.getNumericCellValue();
                if (val == Math.floor(val) && !Double.isInfinite(val)) {
                    return String.valueOf((long) val);
                }
                return String.valueOf(val);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return String.valueOf(cell.getNumericCellValue());
                } catch (Exception e) {
                    return cell.getStringCellValue();
                }
            default:
                return null;
        }
    }
}








