package com.interviewflow.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.interviewflow.dto.PdfParseResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class PdfParseService {

    private static final int TEXT_THRESHOLD = 100;

    private final AiClientService aiClientService;
    private final PromptTemplateService promptTemplateService;

    public PdfParseService(AiClientService aiClientService, PromptTemplateService promptTemplateService) {
        this.aiClientService = aiClientService;
        this.promptTemplateService = promptTemplateService;
    }

    public PdfParseResult parsePdf(MultipartFile file) {
        log.info("PDF解析开始: 文件名={}, 大小={}KB", file.getOriginalFilename(), file.getSize() / 1024);
        String extractedText;
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            extractedText = stripper.getText(document);
            log.info("PDF文本提取完成: 提取字符数={}", extractedText != null ? extractedText.length() : 0);
        } catch (IOException e) {
            log.error("PDF解析失败: 文件名={}", file.getOriginalFilename(), e);
            PdfParseResult result = new PdfParseResult();
            result.setParseMode(PdfParseResult.MODE_FAILED);
            result.setTitle("PDF解析失败");
            result.setContent("");
            return result;
        }

        if (extractedText != null && extractedText.trim().length() >= TEXT_THRESHOLD) {
            log.info("PDF文本充足, 进入AI结构化解析");
            return parseWithAi(extractedText, PdfParseResult.MODE_TEXT_EXTRACT);
        }

        log.warn("PDF文本不足(阈值={}字符), 疑似扫描件", TEXT_THRESHOLD);
        PdfParseResult result = new PdfParseResult();
        result.setParseMode(PdfParseResult.MODE_FAILED);
        result.setTitle("PDF解析失败");
        result.setContent("该PDF为扫描件或图片型文档，文本提取内容过少，建议手动粘贴简历内容或切换至支持视觉的模型");
        return result;
    }

    private PdfParseResult parseWithAi(String rawText, String mode) {
        String prompt = promptTemplateService.buildPdfParsePrompt(rawText);
        try {
            String aiResponse = aiClientService.chat(List.of(
                    Map.of("role", "user", "content", prompt)
            ));
            String jsonStr = AiClientService.extractJsonFromAiResponse(aiResponse);
            JSONObject parsed = JSON.parseObject(jsonStr);
            PdfParseResult result = new PdfParseResult();
            result.setTitle(parsed.getString("title"));
            result.setContent(parsed.getString("content"));
            result.setParseMode(mode);
            log.info("PDF AI结构化解析成功: title={}, content长度={}", result.getTitle(), result.getContent().length());
            return result;
        } catch (Exception e) {
            log.error("PDF AI结构化解析失败", e);
            PdfParseResult result = new PdfParseResult();
            result.setParseMode(PdfParseResult.MODE_FAILED);
            result.setTitle("AI解析失败");
            result.setContent(rawText);
            return result;
        }
    }
}
