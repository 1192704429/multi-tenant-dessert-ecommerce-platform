package com.dessert.mall.file_conversion.core;

import com.dessert.mall.file_conversion.FileConversionService;
import com.dessert.mall.file_conversion.api.ConvertedPage;
import com.dessert.mall.file_conversion.api.FileType;
import com.dessert.mall.file_conversion.api.TextChunk;
import com.dessert.mall.file_conversion.common.FileConversionBizException;
import com.dessert.mall.file_conversion.event.FileConversionCompletedEvent;
import com.dessert.mall.file_conversion.event.FileConversionFailedEvent;
import com.dessert.mall.file_conversion.event.FileConversionRequestedEvent;
import com.dessert.mall.file_conversion.ocr.OcrProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.File;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

/**
 * 文件转换门面实现：转图 → OCR → 切片 → 发布事件。
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FileConversionServiceImpl implements FileConversionService {

    private final DocumentImageConverter documentImageConverter;
    private final OcrProvider ocrProvider;
    private final TextChunker textChunker;
    private final FileStoragePathResolver pathResolver;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public String convertDocument(String documentUrl) {
        if (!StringUtils.hasText(documentUrl)) {
            throw new FileConversionBizException("documentUrl 不能为空");
        }
        String documentId = UUID.randomUUID().toString();
        String resolvedUrl = pathResolver.resolveDocumentUrl(documentUrl.trim());
        eventPublisher.publishEvent(new FileConversionRequestedEvent(this, documentId, resolvedUrl));
        return documentId;
    }

    /**
     * 异步执行转换（由 {@link FileConversionRequestListener} 调用）。
     */
    void runConversion(String documentId, String documentUrl) {
        try {
            String originalFileName = fileNameFromUrl(documentUrl);
            FileType fileType = FileType.fromFileName(originalFileName);
            if (fileType == FileType.UNSUPPORTED) {
                throw new FileConversionBizException("不支持的文件格式: " + originalFileName);
            }

            Path outputDir = pathResolver.conversionOutputDir(documentId);
            log.info("[文件转换] 开始 documentId={} type={} url={}", documentId, fileType, documentUrl);

            List<File> imageFiles = documentImageConverter.convertFromUrl(documentUrl, outputDir, fileType);
            List<ConvertedPage> pages = new ArrayList<>(imageFiles.size());
            StringBuilder fullTextBuilder = new StringBuilder();

            for (int i = 0; i < imageFiles.size(); i++) {
                File imageFile = imageFiles.get(i);
                String ocrText = ocrProvider.recognizeText(imageFile.getAbsolutePath());
                if (i > 0 && !ocrText.isEmpty()) {
                    fullTextBuilder.append("\n\n");
                }
                fullTextBuilder.append(ocrText);

                pages.add(ConvertedPage.builder()
                        .pageIndex(i + 1)
                        .fileName(imageFile.getName())
                        .absolutePath(imageFile.getAbsolutePath())
                        .accessUrl(pathResolver.toAccessUrl(documentId, imageFile.getName()))
                        .ocrText(ocrText)
                        .build());
            }

            String fullText = fullTextBuilder.toString().trim();
            List<String> chunkTexts = textChunker.chunk(fullText);
            List<TextChunk> textChunks = IntStream.range(0, chunkTexts.size())
                    .mapToObj(i -> TextChunk.builder()
                            .chunkIndex(i)
                            .text(chunkTexts.get(i))
                            .build())
                    .toList();

            log.info("[文件转换] 完成 documentId={} 页数={} 切片数={}", documentId, pages.size(), textChunks.size());

            eventPublisher.publishEvent(new FileConversionCompletedEvent(
                    this,
                    documentId,
                    originalFileName,
                    fileType,
                    documentUrl,
                    outputDir.toString(),
                    pages,
                    fullText,
                    textChunks
            ));
        } catch (Exception ex) {
            String message = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
            log.error("[文件转换] 失败 documentId={} url={}", documentId, documentUrl, ex);
            eventPublisher.publishEvent(new FileConversionFailedEvent(
                    this,
                    documentId,
                    documentUrl,
                    message
            ));
        }
    }

    private static String fileNameFromUrl(String documentUrl) {
        try {
            String path = new URL(documentUrl).getPath();
            int slash = path.lastIndexOf('/');
            if (slash >= 0 && slash < path.length() - 1) {
                return path.substring(slash + 1);
            }
        } catch (Exception ignored) {
            // fall through
        }
        int slash = documentUrl.lastIndexOf('/');
        return slash >= 0 ? documentUrl.substring(slash + 1) : documentUrl;
    }
}
