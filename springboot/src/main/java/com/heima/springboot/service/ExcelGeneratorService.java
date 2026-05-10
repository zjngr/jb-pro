package com.heima.springboot.service; // 定义包路径，表示这个类位于service层

import org.apache.poi.ss.usermodel.*; // 导入Apache POI电子表格模型类
import org.apache.poi.xssf.usermodel.XSSFWorkbook; // 导入XSSF工作簿类
import org.springframework.stereotype.Service; // 导入Spring服务注解
import java.io.ByteArrayOutputStream; // 导入字节数组输出流类
import java.io.IOException; // 导入IO异常类
import java.util.ArrayList; // 导入ArrayList类
import java.util.Arrays; // 导入Arrays工具类
import java.util.List; // 导入List接口
import java.util.stream.Collectors; // 导入流收集器类

@Service // 声明这是一个Spring服务组件
public class ExcelGeneratorService { // 定义Excel生成服务类
    public byte[] generateExcelFromAiContent(String aiContent) throws IOException { // 从AI内容生成Excel的主要方法
        try (Workbook workbook = new XSSFWorkbook()) { // 创建XSSF工作簿（自动关闭）
            Sheet sheet = workbook.createSheet("表格数据");  // 创建工作表并命名为"表格数据"

            List<List<String>> tableData = parseTableFromContent(aiContent); // 从内容中解析表格数据
            if (tableData.isEmpty()) { // 如果表格数据为空
                Row row = sheet.createRow(0); // 创建第一行
                row.createCell(0).setCellValue("无表格数据可导出"); // 设置单元格值为提示信息
                return workbookToBytes(workbook); // 返回工作簿字节数组
            }

            CellStyle headerStyle = createHeaderStyle(workbook); // 创建表头样式
            CellStyle dataStyle = createDataStyle(workbook); // 创建数据样式

            for (int i = 0; i < tableData.size(); i++) { // 遍历表格数据行
                Row row = sheet.createRow(i); // 创建工作表行
                List<String> rowData = tableData.get(i); // 获取行数据

                for (int j = 0; j < rowData.size(); j++) { // 遍历行数据列
                    Cell cell = row.createCell(j); // 创建单元格
                    String cellValue = rowData.get(j); // 获取单元格值
                    cell.setCellValue(cellValue); // 设置单元格值
                    cell.setCellStyle(i == 0 ? headerStyle : dataStyle); // 设置单元格样式（第一行为表头样式）
                }
            }

            // 自动调整列宽
            int maxColumns = tableData.stream() // 获取最大列数
                    .mapToInt(List::size) // 映射每行的列数
                    .max().orElse(0); // 取最大值，如果没有则为0

            for (int i = 0; i < maxColumns; i++) { // 遍历每一列
                sheet.autoSizeColumn(i); // 自动调整列宽
                if (sheet.getColumnWidth(i) < 3000) { // 如果列宽小于3000
                    sheet.setColumnWidth(i, 3000); // 设置最小列宽为3000
                }
            }

            return workbookToBytes(workbook); // 返回工作簿字节数组
        }
    }

    private List<List<String>> parseTableFromContent(String content) { // 从内容中解析表格数据的方法
        List<List<String>> tableData = new ArrayList<>(); // 创建表格数据列表
        String[] lines = content.split("\n"); // 按行分割内容
        boolean inTable = false; // 是否在表格中的标志

        for (String line : lines) { // 遍历每一行
            line = line.trim(); // 修剪行内容
            if (shouldSkipLine(line)) continue; // 如果应该跳过该行则继续下一循环

            if (line.startsWith("|") && !isSeparatorLine(line)) { // 如果是表格行且不是分隔线
                inTable = true; // 设置表格标志
                String[] cells = line.split("\\|", -1); // 按|分割单元格

                // 计算有效列数（去掉最右侧的空列）
                int validColumns = cells.length - 1; // 初始有效列数
                while (validColumns > 0 && cells[validColumns].trim().isEmpty()) { // 从右向左找到第一个非空列
                    validColumns--; // 减少有效列数
                }

                List<String> row = Arrays.stream(cells) // 创建单元格流
                        .skip(1) // 跳过第一个空元素（分割产生的）
                        .limit(validColumns) // 只取有效列
                        .map(this::cleanCellContent) // 清理每个单元格内容
                        .collect(Collectors.toList()); // 收集为列表

                if (!isAllEmpty(row)) { // 如果行不全为空
                    tableData.add(row); // 添加到表格数据
                }
            } else if (inTable && !line.startsWith("|")) { // 如果在表格中但当前行不是表格行
                inTable = false; // 退出表格模式
            }
        }

        return tableData; // 返回表格数据
    }

    private CellStyle createDataStyle(Workbook workbook) { // 创建数据单元格样式的方法
        CellStyle style = workbook.createCellStyle(); // 创建工作簿单元格样式
        style.setBorderBottom(BorderStyle.THIN); // 设置底部边框为细线
        style.setBorderTop(BorderStyle.THIN); // 设置顶部边框为细线
        style.setBorderRight(BorderStyle.THIN); // 设置右边边框为细线
        style.setBorderLeft(BorderStyle.THIN); // 设置左边边框为细线
        style.setAlignment(HorizontalAlignment.LEFT); // 设置水平对齐为左对齐
        style.setVerticalAlignment(VerticalAlignment.TOP); // 设置垂直对齐为顶部对齐
        style.setWrapText(true); // 设置文本自动换行

        Font font = workbook.createFont(); // 创建工作簿字体
        font.setFontName("SimHei"); // 设置字体名称为SimHei
        font.setFontHeightInPoints((short) 11); // 设置字体大小为11磅
        style.setFont(font); // 将字体应用到样式

        return style; // 返回样式
    }

    private CellStyle createHeaderStyle(Workbook workbook) { // 创建表头单元格样式的方法
        CellStyle style = workbook.createCellStyle(); // 创建工作簿单元格样式
        Font font = workbook.createFont(); // 创建工作簿字体
        font.setBold(true); // 设置字体为粗体
        font.setFontHeightInPoints((short) 12); // 设置字体大小为12磅
        font.setFontName("SimHei"); // 设置字体名称为SimHei
        style.setFont(font); // 将字体应用到样式
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex()); // 设置填充前景色为25%灰色
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND); // 设置填充模式为实心前景
        style.setBorderBottom(BorderStyle.THIN); // 设置底部边框为细线
        style.setBorderTop(BorderStyle.THIN); // 设置顶部边框为细线
        style.setBorderRight(BorderStyle.THIN); // 设置右边边框为细线
        style.setBorderLeft(BorderStyle.THIN); // 设置左边边框为细线
        style.setAlignment(HorizontalAlignment.CENTER); // 设置水平对齐为居中对齐
        style.setVerticalAlignment(VerticalAlignment.CENTER); // 设置垂直对齐为居中对齐
        return style; // 返回样式
    }

    private byte[] workbookToBytes(Workbook workbook) throws IOException { // 将工作簿转换为字节数组的方法
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) { // 创建字节数组输出流（自动关闭）
            workbook.write(bos); // 将工作簿写入输出流
            return bos.toByteArray(); // 返回字节数组
        }
    }

    private boolean isAllEmpty(List<String> row) { // 检查行是否全部为空的方法
        return row.stream().allMatch(cell -> cell == null || cell.trim().isEmpty()); // 使用流检查所有单元格是否为空
    }

    private boolean isSeparatorLine(String line) { // 检查是否为分隔线的方法
        if (line == null || line.trim().isEmpty()) { // 如果行为空
            return false; // 返回false
        }
        return line.matches("\\|?\\s*(-{2,}:?\\s*\\|?\\s*)+(-{2,}:?\\s*)?") || // 匹配表格分隔线模式
                line.matches("^\\s*[-=]{3,}\\s*$") || // 匹配纯分隔线模式
                line.matches("^\\+[-=+]+\\+$"); // 匹配加号分隔线模式
    }

    private boolean isSeparatorCell(String cell) { // 检查是否为分隔单元格的方法
        if (cell == null) return false; // 如果单元格为空返回false
        return cell.matches(":?-{2,}:?") || // 匹配分隔单元格模式
                cell.matches("^-+$"); // 匹配纯横线模式
    }

    private String cleanCellContent(String cell) {// 清理单元格特殊符号的方法
        if (cell == null) return "";

        String trimmed = cell.trim();  // 修剪单元格内容
        if (isSeparatorCell(trimmed)) return "";  // 如果是分隔单元格返回空字符串

        // 特殊处理时长列（包含数字和小时的单元格）
        if (trimmed.matches(".*\\d+\\s*小时.*") || trimmed.matches("\\d+\\.?\\d*\\s*小时?")) {
            return trimmed.replaceAll("\\*\\*([^*]+)\\*\\*", "$1")  // 移除加粗标记
                    .replaceAll("\\*([^*]+)\\*", "$1")  // 移除斜体标记
                    .trim();
        }

        // 常规清理 - 不再移除数字
        return trimmed.replaceAll("^[#*\\-\\s]+", "")  // 只移除开头的特殊符号，保留数字
                .replaceAll("[*_`~]", "")  // 移除内联格式符号
                .replaceAll("<br>", "")  // 移除HTML换行标签
                .trim();  //去空格
    }

    private boolean shouldSkipLine(String line) { // 判断是否应该跳过该行的方法
        if (line == null || line.trim().isEmpty()) return true; // 如果行为空返回true
        return isSeparatorLine(line) || line.matches("^[\\|:\\-=\\s]+$"); // 如果是分隔线或只包含特殊字符返回true
    }
    //临界点
}
