package com.example.jsontoexcel.controller;

import com.example.jsontoexcel.service.JsonToExcelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class JsonToExcelController {

    private final JsonToExcelService jsonToExcelService;

    @Autowired
    public JsonToExcelController(JsonToExcelService jsonToExcelService) {
        this.jsonToExcelService = jsonToExcelService;
    }

    /**
     * POST endpoint to convert JSON string to Excel
     * Accepts JSON in the request body
     */
    @PostMapping(value = "/convert", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<byte[]> convertJsonToExcel(@RequestBody String jsonString) {
        try {
            byte[] excelBytes = jsonToExcelService.convertJsonToExcel(jsonString).toByteArray();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "converted_data.xlsx");
            headers.setContentLength(excelBytes.length);
            
            return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    /**
     * POST endpoint to convert JSON file to Excel
     * Accepts JSON file as multipart/form-data
     */
    @PostMapping(value = "/convert/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> convertJsonFileToExcel(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            String jsonString = new String(file.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            byte[] excelBytes = jsonToExcelService.convertJsonToExcel(jsonString).toByteArray();
            
            String originalFilename = file.getOriginalFilename();
            String excelFilename = (originalFilename != null && originalFilename.endsWith(".json")) 
                ? originalFilename.replace(".json", ".xlsx") 
                : "converted_data.xlsx";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", excelFilename);
            headers.setContentLength(excelBytes.length);
            
            return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    /**
     * GET endpoint for health check
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("JSON to Excel Converter is running!");
    }
}

