package com.interviewflow.dto;

import lombok.Data;

@Data
public class PdfParseResult {
    private String title;
    private String content;
    private String parseMode;

    public static final String MODE_TEXT_EXTRACT = "TEXT_EXTRACT";
    public static final String MODE_VISION_OCR = "VISION_OCR";
    public static final String MODE_FAILED = "FAILED";
}
