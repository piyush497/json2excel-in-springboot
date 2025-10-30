package com.example.jsontoexcel.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;

@Service
public class JsonToExcelService {

    private final ObjectMapper objectMapper;

    public JsonToExcelService() {
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Converts JSON string to Excel file (XLSX format)
     * 
     * @param jsonString The JSON string to convert
     * @return ByteArrayOutputStream containing the Excel file
     * @throws IOException if JSON parsing or Excel generation fails
     */
    public ByteArrayOutputStream convertJsonToExcel(String jsonString) throws IOException {
        JsonNode rootNode = objectMapper.readTree(jsonString);
        
        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        
        // Create a style for header cells
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        
        // Create a style for regular cells
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setWrapText(true);
        
        if (rootNode.isArray()) {
            // Handle JSON array
            convertJsonArrayToSheet(workbook, headerStyle, cellStyle, rootNode, "Sheet1");
        } else if (rootNode.isObject()) {
            // Handle JSON object - check if it contains arrays
            Set<String> keys = new HashSet<>();
            Iterator<Map.Entry<String, JsonNode>> fields = rootNode.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                keys.add(field.getKey());
                if (field.getValue().isArray()) {
                    // Create a sheet for each array in the root object
                    convertJsonArrayToSheet(workbook, headerStyle, cellStyle, field.getValue(), field.getKey());
                }
            }
            
            // If no arrays found, create a single sheet with the object data
            if (keys.stream().noneMatch(key -> rootNode.get(key).isArray())) {
                Sheet sheet = workbook.createSheet("Data");
                List<Map<String, Object>> flattenedData = flattenJsonObject(rootNode);
                writeDataToSheet(sheet, headerStyle, cellStyle, flattenedData);
            }
        }
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        
        return outputStream;
    }

    /**
     * Converts a JSON array to an Excel sheet
     */
    private void convertJsonArrayToSheet(Workbook workbook, CellStyle headerStyle, 
                                        CellStyle cellStyle, JsonNode arrayNode, String sheetName) {
        Sheet sheet = workbook.createSheet(sheetName);
        List<Map<String, Object>> flattenedData = new ArrayList<>();
        
        for (JsonNode item : arrayNode) {
            if (item.isObject()) {
                flattenedData.add(flattenJsonObject(item));
            } else {
                Map<String, Object> map = new LinkedHashMap<>();
                map.put("Value", item.asText());
                flattenedData.add(map);
            }
        }
        
        writeDataToSheet(sheet, headerStyle, cellStyle, flattenedData);
    }

    /**
     * Flattens a multi-level JSON object into a single-level map
     */
    private Map<String, Object> flattenJsonObject(JsonNode node) {
        Map<String, Object> result = new LinkedHashMap<>();
        flattenJsonObject(node, result, "");
        return result;
    }

    /**
     * Recursively flattens JSON object using dot notation for nested keys
     */
    private void flattenJsonObject(JsonNode node, Map<String, Object> result, String prefix) {
        if (node.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                String key = prefix.isEmpty() ? field.getKey() : prefix + "." + field.getKey();
                
                if (field.getValue().isObject()) {
                    flattenJsonObject(field.getValue(), result, key);
                } else if (field.getValue().isArray()) {
                    // For arrays, convert to comma-separated string or JSON string
                    result.put(key, formatArrayValue(field.getValue()));
                } else {
                    result.put(key, getValueAsString(field.getValue()));
                }
            }
        } else if (node.isArray()) {
            result.put(prefix.isEmpty() ? "root" : prefix, formatArrayValue(node));
        } else {
            result.put(prefix.isEmpty() ? "value" : prefix, getValueAsString(node));
        }
    }

    /**
     * Formats array values as a readable string
     */
    private String formatArrayValue(JsonNode arrayNode) {
        List<String> values = new ArrayList<>();
        for (JsonNode item : arrayNode) {
            if (item.isObject() || item.isArray()) {
                values.add(item.toString());
            } else {
                values.add(item.asText());
            }
        }
        return String.join(", ", values);
    }

    /**
     * Gets the value as a string from a JsonNode
     */
    private String getValueAsString(JsonNode node) {
        if (node.isNull()) {
            return "";
        } else if (node.isTextual()) {
            return node.asText();
        } else if (node.isNumber()) {
            return node.asNumber().toString();
        } else if (node.isBoolean()) {
            return String.valueOf(node.asBoolean());
        } else {
            return node.toString();
        }
    }

    /**
     * Writes flattened data to an Excel sheet
     */
    private void writeDataToSheet(Sheet sheet, CellStyle headerStyle, 
                                  CellStyle cellStyle, List<Map<String, Object>> data) {
        if (data.isEmpty()) {
            return;
        }

        // Get all unique keys from all maps to create headers
        Set<String> allKeys = new LinkedHashSet<>();
        for (Map<String, Object> map : data) {
            allKeys.addAll(map.keySet());
        }

        List<String> headers = new ArrayList<>(allKeys);

        // Create header row
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.size(); i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers.get(i));
            cell.setCellStyle(headerStyle);
        }

        // Create data rows
        int rowNum = 1;
        for (Map<String, Object> map : data) {
            Row row = sheet.createRow(rowNum++);
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = row.createCell(i);
                Object value = map.get(headers.get(i));
                
                if (value == null) {
                    cell.setCellValue("");
                } else if (value instanceof Number) {
                    cell.setCellValue(((Number) value).doubleValue());
                } else if (value instanceof Boolean) {
                    cell.setCellValue((Boolean) value);
                } else {
                    cell.setCellValue(value.toString());
                }
                
                cell.setCellStyle(cellStyle);
            }
        }

        // Auto-size columns
        for (int i = 0; i < headers.size(); i++) {
            sheet.autoSizeColumn(i);
            // Set minimum column width
            sheet.setColumnWidth(i, Math.max(sheet.getColumnWidth(i), 3000));
        }
    }
}

