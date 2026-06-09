package com.dessert.mall.file_conversion.core;

import com.dessert.mall.file_conversion.api.FileType;
import com.dessert.mall.file_conversion.common.FileConversionBizException;
import com.dessert.mall.file_conversion.config.FileConversionProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * 文档/图片 → 页图转换（LibreOffice + PDFBox）。
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class DocumentImageConverter {

    private final FileConversionProperties properties;

    /**
     * 将源文件转为页图列表，输出到独立任务目录。
     */
    public List<File> convert(Path sourceFile, Path outputDir, FileType fileType) {
        try {
            Files.createDirectories(outputDir);
            clearDir(outputDir.toFile());

            switch (fileType) {
                case IMAGE -> {
                    return List.of(copyImage(sourceFile, outputDir));
                }
                case PDF -> {
                    return pdfToImages(sourceFile.toFile(), outputDir.toFile(), sanitizeBaseName(sourceFile));
                }
                case OFFICE -> {
                    File pdfFile = convertToPdf(sourceFile.toFile(), outputDir.toFile());
                    List<File> images = pdfToImages(pdfFile, outputDir.toFile(), sanitizeBaseName(sourceFile));
                    if (properties.isDeleteIntermediatePdf() && pdfFile.exists()) {
                        pdfFile.delete();
                    }
                    return images;
                }
                default -> throw new FileConversionBizException("不支持的文件类型: " + sourceFile.getFileName());
            }
        } catch (FileConversionBizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new FileConversionBizException("文档转图片失败: " + ex.getMessage(), ex);
        }
    }

    /**
     * 从文档 URL 下载并转为页图列表，输出到独立任务目录。
     */
    public List<File> convertFromUrl(String documentUrl, Path outputDir, FileType fileType) {
        File tempFile = null;
        try {
            tempFile = downloadUrlToTempFile(documentUrl);
            Path sourcePath = tempFile.toPath();
            FileType detected = FileType.fromFileName(sourcePath.getFileName().toString());
            if (detected != FileType.UNSUPPORTED) {
                fileType = detected;
            }
            return convert(sourcePath, outputDir, fileType);
        } catch (FileConversionBizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new FileConversionBizException("文档转图片失败: " + ex.getMessage(), ex);
        } finally {
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    private File copyImage(Path sourceFile, Path outputDir) throws IOException {
        String baseName = sanitizeBaseName(sourceFile);
        String ext = extension(sourceFile.getFileName().toString());
        File target = outputDir.resolve(baseName + "_1" + ext).toFile();
        Files.copy(sourceFile, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return target;
    }

    private List<File> pdfToImages(File pdfFile, File outputDir, String baseName) throws IOException {
        List<File> imageFiles = new ArrayList<>();
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFRenderer renderer = new PDFRenderer(document);
            int pageCount = document.getNumberOfPages();
            int dpi = properties.getDpi();
            for (int i = 0; i < pageCount; i++) {
                BufferedImage image = renderer.renderImageWithDPI(i, dpi, ImageType.RGB);
                File imageFile = new File(outputDir, String.format("%s_%d.png", baseName, i + 1));
                ImageIO.write(image, "png", imageFile);
                imageFiles.add(imageFile);
            }
        }
        return imageFiles;
    }

    private File convertToPdf(File inputFile, File outputDir) throws IOException, InterruptedException {
        String sofficePath = properties.getSofficePath();
        ProcessBuilder builder = new ProcessBuilder(
                sofficePath,
                "--headless",
                "--invisible",
                "--nocrashreport",
                "--nodefault",
                "--nofirststartwizard",
                "--convert-to",
                "pdf",
                "--outdir",
                outputDir.getAbsolutePath(),
                inputFile.getAbsolutePath()
        );
        builder.redirectErrorStream(true);
        Process process = builder.start();
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new FileConversionBizException("LibreOffice 转 PDF 失败，exitCode=" + exitCode);
        }
        String pdfName = baseName(inputFile.getName()) + ".pdf";
        File pdfFile = new File(outputDir, pdfName);
        if (!pdfFile.exists()) {
            throw new FileConversionBizException("PDF 未生成: " + pdfFile.getAbsolutePath());
        }
        return pdfFile;
    }

    private static File downloadUrlToTempFile(String fileUrl) throws IOException {
        URL url = new URL(fileUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);

        String fileName = new File(url.getPath()).getName();
        if (fileName.isEmpty()) {
            fileName = "temp_file";
        }
        fileName = sanitizeFileName(fileName);
        String suffix = "";
        int idx = fileName.lastIndexOf('.');
        if (idx > 0) {
            suffix = fileName.substring(idx);
            fileName = fileName.substring(0, idx);
        }
        File tempFile = Files.createTempFile(fileName + "_", suffix).toFile();
        tempFile.deleteOnExit();
        try (InputStream in = conn.getInputStream();
             OutputStream out = new FileOutputStream(tempFile)) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
        }
        return tempFile;
    }

    private static void clearDir(File dir) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                f.delete();
            }
        }
    }

    private static String sanitizeBaseName(Path path) {
        return sanitizeFileName(baseName(path.getFileName().toString()));
    }

    private static String sanitizeFileName(String name) {
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    private static String baseName(String filename) {
        int idx = filename.lastIndexOf('.');
        return idx > 0 ? filename.substring(0, idx) : filename;
    }

    private static String extension(String filename) {
        int idx = filename.lastIndexOf('.');
        return idx > 0 ? filename.substring(idx) : ".png";
    }
}
