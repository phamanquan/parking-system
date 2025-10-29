package com.smartparking.system.service;

import net.sourceforge.tess4j.ITessAPI;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import nu.pattern.OpenCV;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class AnprService {

    private final Tesseract tesseract;

    static {
        OpenCV.loadShared();
    }

    public AnprService() {
        // Chỉ đường dẫn tuyệt đối đến thư mục 'tessdata'
        String rootPath = Paths.get("").toAbsolutePath().toString();
        String tessDataPath = rootPath + File.separator + "tessdata";
        
        this.tesseract = new Tesseract();
        this.tesseract.setDatapath(tessDataPath);
        this.tesseract.setLanguage("vie");
        // Thêm dấu "." vào danh sách ký tự cho phép
        this.tesseract.setTessVariable("tessedit_char_whitelist", "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789-.");
        // Yêu cầu Tesseract coi biển số là MỘT KHỐI VĂN BẢN (để đọc cả 2 dòng)
        this.tesseract.setPageSegMode(ITessAPI.TessPageSegMode.PSM_SINGLE_BLOCK);
    }

    public String recognizeLicensePlate(MultipartFile imageFile) {
        File tempFile = null;
        File croppedPlateFile = null;
        try {
            tempFile = convertMultipartFileToFile(imageFile);
            Mat image = Imgcodecs.imread(tempFile.getAbsolutePath());
            if (image.empty()) throw new IOException("Không thể đọc file ảnh.");

            // 1. Tiền xử lý
            Mat grayImage = new Mat();
            Imgproc.cvtColor(image, grayImage, Imgproc.COLOR_BGR2GRAY);
            Mat blurredImage = new Mat();
            Imgproc.GaussianBlur(grayImage, blurredImage, new Size(5, 5), 0);

            // 2. Lọc ngưỡng (Otsu) -> chữ trắng, nền đen
            Mat thresholdImage = new Mat();
            Imgproc.threshold(blurredImage, thresholdImage, 0, 255, Imgproc.THRESH_BINARY_INV + Imgproc.THRESH_OTSU);

            // 3. Phép toán hình thái (nối các khối chữ)
            Mat kernel = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, new Size(7, 7));
            Mat morphImage = new Mat();
            Imgproc.morphologyEx(thresholdImage, morphImage, Imgproc.MORPH_CLOSE, kernel);
            
            // (Debug) Lưu ảnh đã nối khối
            Imgcodecs.imwrite("debug_morph_image.png", morphImage);

            // 4. Tìm đường viền (chỉ tìm đường viền ngoài cùng)
            List<MatOfPoint> contours = new ArrayList<>();
            Mat hierarchy = new Mat();
            Imgproc.findContours(morphImage, contours, hierarchy, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE);

            MatOfPoint plateContour = findLargestRectangle(contours);
            if (plateContour == null) {
                return "BIEN_SO_KHONG_NHAN_DANG_DUOC";
            }

            // 5. CẮT ẢNH (Cắt từ ảnh thresholdImage sạch ở Bước 2)
            Rect boundingRect = Imgproc.boundingRect(plateContour);
            Mat finalPlateImage = new Mat(thresholdImage, boundingRect); 

            // 6. Đảo ngược màu (Tesseract đọc chữ đen trên nền trắng tốt nhất)
            Core.bitwise_not(finalPlateImage, finalPlateImage);

            // (Debug) LƯU ẢNH CUỐI CÙNG GỬI CHO TESSERACT
            Imgcodecs.imwrite("debug_cropped_plate.png", finalPlateImage);

            // 7. Nhận dạng
            croppedPlateFile = File.createTempFile("plate_", ".png");
            Imgcodecs.imwrite(croppedPlateFile.getAbsolutePath(), finalPlateImage);
            String ocrResult = tesseract.doOCR(croppedPlateFile);
            
            return cleanOcrResult(ocrResult);

        } catch (IOException | TesseractException e) {
            e.printStackTrace();
            return "LOI_XU_LY_ANH";
        } finally {
            if (tempFile != null) tempFile.delete();
            if (croppedPlateFile != null) croppedPlateFile.delete();
        }
    }

    private File convertMultipartFileToFile(MultipartFile file) throws IOException {
        File convFile = File.createTempFile(file.getOriginalFilename(), ".tmp");
        try (FileOutputStream fos = new FileOutputStream(convFile)) {
            fos.write(file.getBytes());
        }
        return convFile;
    }

    // Hàm tìm khối chữ với tham số đã nới lỏng
    private MatOfPoint findLargestRectangle(List<MatOfPoint> contours) {
        MatOfPoint largestContour = null;
        double maxArea = 0;

        for (MatOfPoint contour : contours) {
            Rect rect = Imgproc.boundingRect(contour);
            double aspectRatio = (double) rect.width / (double) rect.height;
            double area = rect.area();

            // Tham số nới lỏng: diện tích > 200, tỷ lệ rộng/cao từ 0.5 đến 4.0
            if (area > 200 && (aspectRatio > 0.5 && aspectRatio < 4.0)) {
                if (area > maxArea) {
                    maxArea = area;
                    largestContour = contour;
                }
            }
        }
        return largestContour;
    }

    private String cleanOcrResult(String text) {
        // Giữ lại cả dấu chấm "." vì biển số mới có
        return text.replaceAll("[^A-Z0-9-.]", "").toUpperCase();
    }
}