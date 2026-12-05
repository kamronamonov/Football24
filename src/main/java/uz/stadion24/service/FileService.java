package uz.stadion24.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.UUID;

@Service
public class FileService {

    private final Path rootDir;

    public FileService(@Value("${app.upload.dir:./uploads}") String uploadDir) throws IOException {
        this.rootDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.rootDir);
    }

    public String save(MultipartFile file) {
        return save(file, "general", 1280);
    }

    public String save(MultipartFile file, String folder, int maxWidth) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Faqat rasm fayllariga ruxsat beriladi");
        }

        try {
            BufferedImage src = ImageIO.read(file.getInputStream());
            if (src == null) {
                throw new IllegalArgumentException("Rasm o'qib bo'lmadi");
            }

            BufferedImage resized = resizeIfNeeded(src, maxWidth);
            BufferedImage rgbImage = toRgb(resized);

            String safeFolder = folder.replaceAll("[^a-zA-Z0-9_-]", "");
            Path targetFolder = rootDir.resolve(safeFolder);
            Files.createDirectories(targetFolder);

            String filename = UUID.randomUUID() + ".jpg";
            Path targetFile = targetFolder.resolve(filename);

            writeCompressedJpeg(rgbImage, targetFile, 0.8f);

            return "/uploads/" + safeFolder + "/" + filename;
        } catch (IOException e) {
            throw new IllegalStateException("Rasmni saqlashda xatolik yuz berdi", e);
        }
    }

    private BufferedImage resizeIfNeeded(BufferedImage img, int maxWidth) {
        int w = img.getWidth();
        int h = img.getHeight();
        if (w <= maxWidth) {
            return img;
        }
        int newW = maxWidth;
        int newH = Math.max(1, (int) Math.round((double) h * newW / w));

        BufferedImage out = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(img, 0, 0, newW, newH, null);
        g.dispose();
        return out;
    }

    private BufferedImage toRgb(BufferedImage img) {
        if (img.getType() == BufferedImage.TYPE_INT_RGB) {
            return img;
        }
        BufferedImage rgb = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgb.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        g.drawImage(img, 0, 0, null);
        g.dispose();
        return rgb;
    }

    private void writeCompressedJpeg(BufferedImage image, Path target, float quality) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        if (!writers.hasNext()) {
            throw new IllegalStateException("JPEG writer topilmadi");
        }
        ImageWriter writer = writers.next();
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(target.toFile())) {
            writer.setOutput(ios);
            ImageWriteParam param = writer.getDefaultWriteParam();
            if (param.canWriteCompressed()) {
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(quality);
            }
            writer.write(null, new IIOImage(image, null, null), param);
        } finally {
            writer.dispose();
        }
    }
}