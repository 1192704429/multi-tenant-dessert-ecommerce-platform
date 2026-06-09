package com.dessert.mall.file_conversion.ocr;

import com.baidu.aip.ocr.AipOcr;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;

/**
 * 百度 OCR 实现。
 */
@Component
@Slf4j
public class BaiduOcrProvider implements OcrProvider {

    @Value("${baidu.ocr.app-id:}")
    private String appId;

    @Value("${baidu.ocr.api-key:}")
    private String apiKey;

    @Value("${baidu.ocr.secret-key:}")
    private String secretKey;

    private AipOcr client;

    @PostConstruct
    private void init() {
        client = new AipOcr(appId, apiKey, secretKey);
        client.setConnectionTimeoutInMillis(2000);
        client.setSocketTimeoutInMillis(60000);
        log.info("[文件转换] 百度 OCR 客户端初始化完成");
    }

    @Override
    public String recognizeText(String imagePath) {
        log.info("[文件转换] OCR 开始识别: {}", imagePath);
        JSONObject res;
        try {
            res = client.basicGeneral(imagePath, new HashMap<>());
        } catch (Exception e) {
            log.warn("[文件转换] OCR 请求失败: {}", e.getMessage());
            return "";
        }
        if (res == null) {
            log.warn("[文件转换] OCR 返回为空");
            return "";
        }
        StringBuilder sb = new StringBuilder();
        if (res.has("words_result")) {
            JSONArray wordsArray = res.getJSONArray("words_result");
            for (int i = 0; i < wordsArray.length(); i++) {
                JSONObject obj = wordsArray.getJSONObject(i);
                String words = obj.optString("words", "");
                if (!words.isEmpty()) {
                    sb.append(words).append(" ");
                }
            }
        }
        String resultText = sb.toString().trim();
        log.info("[文件转换] OCR 完成，文本长度: {}", resultText.length());
        return resultText;
    }
}
