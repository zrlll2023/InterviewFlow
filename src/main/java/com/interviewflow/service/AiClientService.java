package com.interviewflow.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.interviewflow.common.BusinessException;
import com.interviewflow.config.AiConfigHolder;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Slf4j
@Service
public class AiClientService {

    private static final MediaType JSON_MEDIA_TYPE = MediaType.get("application/json; charset=utf-8");

    private OkHttpClient chatClient;
    private OkHttpClient streamClient;
    private OkHttpClient testClient;

    @PostConstruct
    public void init() {
        chatClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        streamClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        testClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build();

        log.info("AiClientService 初始化完成: chat/stream/test 客户端已就绪");
    }

    private String normalizeUrl(String baseUrl) {
        if (baseUrl == null) return null;
        String clean = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        return clean + "/chat/completions";
    }

    public String chat(List<Map<String, String>> messages, int maxTokens) {
        String apiKey = AiConfigHolder.getApiKey();
        String baseUrl = AiConfigHolder.getBaseUrl();
        String model = AiConfigHolder.getModel();

        if (apiKey == null || baseUrl == null) {
            log.warn("AI配置缺失: apiKey={}, baseUrl={}", apiKey != null ? "***" : "null", baseUrl);
            throw new BusinessException("请先配置AI服务");
        }

        String useModel = model != null ? model : "deepseek-v4-flash";
        String url = normalizeUrl(baseUrl);
        log.info("AI同步调用: url={}, model={}, 消息数={}, maxTokens={}", url, useModel, messages.size(), maxTokens);
        log.info("AI请求消息内容: {}", JSON.toJSONString(messages));

        JSONObject body = new JSONObject();
        body.put("model", useModel);
        body.put("messages", messages);
        body.put("stream", false);
        body.put("max_tokens", maxTokens);

        log.info("AI请求体: {}", body.toJSONString());

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(body.toJSONString(), JSON_MEDIA_TYPE))
                .build();

        try (Response response = chatClient.newCall(request).execute()) {
            String responseStr = response.body() != null ? response.body().string() : "无响应体";
            if (!response.isSuccessful()) {
                log.error("AI同步调用失败: HTTP {}, model={}, 响应={}", response.code(), useModel, responseStr);
                throw new BusinessException("AI服务调用失败: HTTP " + response.code() + " - " + responseStr);
            }
            log.info("AI响应原始内容: {}", responseStr);
            JSONObject json = JSON.parseObject(responseStr);
            JSONArray choices = json.getJSONArray("choices");
            if (choices != null && !choices.isEmpty()) {
                String content = choices.getJSONObject(0).getJSONObject("message").getString("content");
                log.info("AI同步调用成功: 响应长度={}", content != null ? content.length() : 0);
                return content;
            }
            log.error("AI同步调用返回异常: choices为空, 完整响应={}", responseStr);
            throw new BusinessException("AI服务返回异常: " + responseStr);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("AI同步调用异常: url={}, model={}", baseUrl, useModel, e);
            throw new BusinessException("AI服务调用异常: " + e.getMessage());
        }
    }

    public String chat(List<Map<String, String>> messages) {
        return chat(messages, 2048);
    }

    public void chatStream(List<Map<String, String>> messages, SseEmitter emitter, Consumer<String> onComplete) {
        String apiKey = AiConfigHolder.getApiKey();
        String baseUrl = AiConfigHolder.getBaseUrl();
        String model = AiConfigHolder.getModel();

        if (apiKey == null || baseUrl == null) {
            log.warn("AI流式调用配置缺失: apiKey={}, baseUrl={}", apiKey != null ? "***" : "null", baseUrl);
            try {
                emitter.send(SseEmitter.event().data("[ERROR] 请先配置AI服务"));
                emitter.complete();
            } catch (Exception ignored) {}
            return;
        }

        String useModel = model != null ? model : "deepseek-chat";
        String url = normalizeUrl(baseUrl);
        log.info("AI流式调用: url={}, model={}, 消息数={}", url, useModel, messages.size());

        JSONObject body = new JSONObject();
        body.put("model", useModel);
        body.put("messages", messages);
        body.put("stream", true);

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(body.toJSONString(), JSON_MEDIA_TYPE))
                .build();

        StringBuilder fullContent = new StringBuilder();
        streamClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, java.io.IOException e) {
                log.error("AI流式调用网络失败: url={}, model={}", baseUrl, useModel, e);
                try {
                    emitter.send(SseEmitter.event().data("[ERROR] AI服务调用失败: " + e.getMessage()));
                    emitter.complete();
                } catch (Exception ignored) {}
            }

            @Override
            public void onResponse(Call call, Response response) {
                try (ResponseBody responseBody = response.body()) {
                    if (!response.isSuccessful() || responseBody == null) {
                        log.error("AI流式调用返回异常: HTTP {}", response.code());
                        emitter.send(SseEmitter.event().data("[ERROR] AI服务返回异常: " + response.code()));
                        emitter.complete();
                        return;
                    }
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(responseBody.byteStream(), StandardCharsets.UTF_8));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.startsWith("data: ")) {
                            String data = line.substring(6).trim();
                            if ("[DONE]".equals(data)) {
                                break;
                            }
                            try {
                                JSONObject chunk = JSON.parseObject(data);
                                JSONArray choices = chunk.getJSONArray("choices");
                                if (choices != null && !choices.isEmpty()) {
                                    JSONObject delta = choices.getJSONObject(0).getJSONObject("delta");
                                    if (delta != null && delta.containsKey("content")) {
                                        String content = delta.getString("content");
                                        if (content != null) {
                                            fullContent.append(content);
                                            emitter.send(SseEmitter.event().data(content));
                                        }
                                    }
                                }
                            } catch (Exception ignored) {}
                        }
                    }
                    log.info("AI流式调用完成: 响应长度={}", fullContent.length());
                    emitter.send(SseEmitter.event().name("full").data(fullContent.toString()));
                    emitter.complete();
                    if (onComplete != null) {
                        onComplete.accept(fullContent.toString());
                    }
                } catch (Exception e) {
                    log.error("AI流式调用处理异常", e);
                    try {
                        emitter.completeWithError(e);
                    } catch (Exception ignored) {}
                }
            }
        });
    }

    public boolean testConnection(String baseUrl, String apiKey, String model) {
        if (apiKey == null || baseUrl == null) {
            log.warn("AI连接测试配置缺失: apiKey={}, baseUrl={}", apiKey != null ? "***" : "null", baseUrl);
            return false;
        }

        String useModel = model != null ? model : "deepseek-chat";
        String url = normalizeUrl(baseUrl);
        log.info("AI连接测试: url={}, model={}", url, useModel);

        JSONObject body = new JSONObject();
        body.put("model", useModel);
        JSONArray messages = new JSONArray();
        JSONObject msg = new JSONObject();
        msg.put("role", "user");
        msg.put("content", "hi");
        messages.add(msg);
        body.put("messages", messages);
        body.put("max_tokens", 5);

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(body.toJSONString(), JSON_MEDIA_TYPE))
                .build();

        try (Response response = testClient.newCall(request).execute()) {
            boolean success = response.isSuccessful();
            log.info("AI连接测试结果: success={}, HTTP={}", success, response.code());
            return success;
        } catch (Exception e) {
            log.warn("AI连接测试失败: url={}, 原因={}", baseUrl, e.getMessage());
            return false;
        }
    }

    public static String extractJsonFromAiResponse(String aiResponse) {
        if (aiResponse == null) {
            return null;
        }
        String jsonStr = aiResponse.trim();
        if (jsonStr.startsWith("{") && jsonStr.endsWith("}")) {
            return jsonStr;
        }
        if (jsonStr.contains("```json")) {
            int start = jsonStr.indexOf("{");
            int end = jsonStr.lastIndexOf("}");
            if (start != -1 && end > start) {
                return jsonStr.substring(start, end + 1);
            }
        }
        if (jsonStr.contains("```")) {
            int start = jsonStr.indexOf("{");
            int end = jsonStr.lastIndexOf("}");
            if (start != -1 && end > start) {
                return jsonStr.substring(start, end + 1);
            }
        }
        return jsonStr;
    }
}
