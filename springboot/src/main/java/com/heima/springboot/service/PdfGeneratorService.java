package com.heima.springboot.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PdfGeneratorService {
    private static final String FONT_PATH = "/fonts/simhei.ttf";

    public byte[] generatePdfFromAiContent(String aiContent) throws IOException {
        try {
            String html = createValidHtml(aiContent);
            log.debug("Generated HTML: {}", html);
            return convertHtmlToPdf(html);
        } catch (Exception e) {
            log.error("生成PDF失败: {}", e.getMessage(), e);
            throw new IOException("生成PDF失败", e);
        }
    }

    private byte[] convertHtmlToPdf(String html) throws IOException {
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();

            try {
                InputStream fontStream = getClass().getResourceAsStream(FONT_PATH);
                if (fontStream != null) {
                    byte[] fontData = fontStream.readAllBytes();
                    builder.useFont(() -> new ByteArrayInputStream(fontData), "SimHei");
                    log.info("成功加载中文字体 SimHei");
                } else {
                    log.warn("未找到中文字体文件，使用默认字体");
                }
            } catch (Exception e) {
                log.error("加载字体失败: {}", e.getMessage());
            }

            builder.withHtmlContent(html, null);
            builder.toStream(os);
            builder.run();

            byte[] result = os.toByteArray();
            log.info("PDF生成成功，大小: {} 字节", result.length);
            return result;
        } catch (Exception e) {
            log.error("PDF转换失败: {}", e.getMessage(), e);
            throw new IOException("PDF转换失败: " + e.getMessage(), e);
        }
    }

    private String createValidHtml(String aiContent) {
        String contentHtml = convertMarkdownToHtml(aiContent);

        return "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\"/>\n" +
                "    <style>\n" +
                "        body { font-family: 'SimHei', sans-serif; font-size: 12pt; margin: 20px; color: #333; }\n" +
                "        .title { text-align: center; font-size: 18pt; font-weight: bold; margin-bottom: 20px; color: #1b5e20; }\n" +
                "        table { width: 100%; border-collapse: collapse; margin: 10px 0; font-size: 10pt; }\n" +
                "        th, td { border: 1px solid #999; padding: 6px 8px; text-align: center; }\n" +
                "        th { background-color: #e8f5e9; font-weight: bold; }\n" +
                "        td.rest { color: #e53935; font-weight: bold; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"title\">训练计划表</div>\n" +
                "    " + contentHtml + "\n" +
                "</body>\n" +
                "</html>";
    }

    private String convertMarkdownToHtml(String markdown) {
        if (markdown == null || markdown.trim().isEmpty()) {
            return "<p>无内容</p>";
        }

        String[] lines = markdown.split("\n");
        StringBuilder html = new StringBuilder();
        boolean inTable = false;
        boolean hasOpenedTbody = false;
        boolean isFirstRow = true;
        boolean skipNextLine = false;

        for (int i = 0; i < lines.length; i++) {
            if (skipNextLine) {
                skipNextLine = false;
                continue;
            }

            String line = lines[i].trim();
            if (line.isEmpty()) continue;

            if (line.startsWith("|") && !isSeparatorLine(line)) {
                if (!inTable) {
                    html.append("<table>\n");
                    inTable = true;
                    hasOpenedTbody = false;
                    isFirstRow = true;
                }

                if (isFirstRow) {
                    html.append("<thead>\n");
                    html.append(convertTableRowToHtml(line, true));
                    html.append("</thead>\n");
                    isFirstRow = false;

                    if (i + 1 < lines.length && isSeparatorLine(lines[i + 1].trim())) {
                        skipNextLine = true;
                        continue;
                    }
                    continue;
                }

                if (!hasOpenedTbody) {
                    html.append("<tbody>\n");
                    hasOpenedTbody = true;
                }

                html.append(convertTableRowToHtml(line, false));
            } else if (inTable) {
                closeTable(html, hasOpenedTbody);
                inTable = false;
                hasOpenedTbody = false;
            }
        }

        if (inTable) {
            closeTable(html, hasOpenedTbody);
        }

        return html.toString();
    }

    private String convertTableRowToHtml(String line, boolean isHeader) {
        String[] cells = line.split("\\|", -1);
        StringBuilder rowHtml = new StringBuilder("<tr>\n");
        String tag = isHeader ? "th" : "td";

        for (int i = 1; i < cells.length - 1; i++) {
            String cellContent = cells[i].trim();
            String cleaned = cellContent.replaceAll("\\*\\*([^*]+)\\*\\*", "$1")
                    .replaceAll("\\*([^*]+)\\*", "$1")
                    .replaceAll("`([^`]+)`", "$1")
                    .replaceAll("~~([^~]+)~~", "$1");

            String content = escapeHtml(cleaned);
            boolean isRestDay = cleaned.contains("休息");

            rowHtml.append("    <").append(tag);
            if (!isHeader && isRestDay) {
                rowHtml.append(" class=\"rest\"");
            }
            rowHtml.append(">").append(content).append("</").append(tag).append(">\n");
        }

        rowHtml.append("</tr>\n");
        return rowHtml.toString();
    }

    private void closeTable(StringBuilder html, boolean hasOpenedTbody) {
        if (hasOpenedTbody) {
            html.append("</tbody>\n");
        }
        html.append("</table>\n");
    }

    private boolean isSeparatorLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return false;
        }
        String pattern = "^\\|?\\s*(:?-{2,}:?\\s*\\|\\s*)*(:?-{2,}:?\\s*)\\|?\\s*$";
        return line.matches(pattern) || line.matches("^\\s*[-=]{3,}\\s*$") || line.matches("^\\+[-=+]+\\+$");
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}