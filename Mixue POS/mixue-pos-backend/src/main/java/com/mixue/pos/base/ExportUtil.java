package com.mixue.pos.base;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 导出工具类
 */
@Slf4j
public class ExportUtil {
    
    /**
     * 执行导出
     */
    public static void export(HttpServletResponse response, 
                             ExportConfig config,
                             List<Map<String, Object>> dataList) throws IOException {
        
        String fileName = config.getFileName() + "_" + LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
        );
        
        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String encodedFileName = URLEncoder.encode(fileName, "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");
        
        List<String> fields = config.getFields();
        Map<String, String> fieldHeaderMap = config.getFieldHeaderMap();
        
        if (fields == null || fields.isEmpty()) {
            fields = new ArrayList<>(fieldHeaderMap.keySet());
        }
        
        // 创建动态表头
        List<List<String>> head = new ArrayList<>();
        for (String field : fields) {
            List<String> headItem = new ArrayList<>();
            String header = fieldHeaderMap.getOrDefault(field, field);
            headItem.add(header);
            head.add(headItem);
        }
        
        // 转换数据
        List<List<Object>> data = new ArrayList<>();
        for (Map<String, Object> rowData : dataList) {
            List<Object> row = new ArrayList<>();
            for (String field : fields) {
                String header = fieldHeaderMap.getOrDefault(field, field);
                row.add(rowData.get(header));
            }
            data.add(row);
        }
        
        EasyExcel.write(response.getOutputStream())
            .head(head)
            .sheet(config.getSheetName())
            .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
            .doWrite(data);
        
        log.info("导出成功，文件名: {}, 数据条数: {}", fileName, dataList.size());
    }
    
    /**
     * 快速构建字段映射
     */
    public static Map<String, String> buildFieldHeaderMap(Object[][] pairs) {
        Map<String, String> map = new LinkedHashMap<>();
        for (Object[] pair : pairs) {
            if (pair.length == 2) {
                map.put(pair[0].toString(), pair[1].toString());
            }
        }
        return map;
    }
    
    @Data
    public static class ExportConfig {
        private String fileName;
        private String sheetName;
        private List<String> fields;
        private Map<String, String> fieldHeaderMap;
        
        public ExportConfig(String fileName, String sheetName, List<String> fields, Map<String, String> fieldHeaderMap) {
            this.fileName = fileName;
            this.sheetName = sheetName;
            this.fields = fields;
            this.fieldHeaderMap = fieldHeaderMap;
        }
    }
}
