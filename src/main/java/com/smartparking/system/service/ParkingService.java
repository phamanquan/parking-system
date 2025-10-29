/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartparking.system.service;

import com.smartparking.system.model.GiaoDich;
import com.smartparking.system.model.Xe;
import com.smartparking.system.repository.GiaoDichRepository;
import com.smartparking.system.repository.XeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class ParkingService {

    @Autowired
    private XeRepository xeRepository;

    @Autowired
    private GiaoDichRepository giaoDichRepository;

    /**
     * Xử lý check-in (ĐÃ NÂNG CẤP)
     * Nhận thêm 'loaiXe' và lưu lại khi tạo xe mới.
     */
    public GiaoDich checkIn(String bienSo, String loaiXe) { // <-- THAM SỐ MỚI
        // 1. Tìm hoặc tạo xe
        Xe xe = xeRepository.findByBienSo(bienSo)
                .orElseGet(() -> {
                    Xe newXe = new Xe();
                    newXe.setBienSo(bienSo);
                    newXe.setLoaiXe(loaiXe); // <-- THAY ĐỔI: Lưu loại xe do người dùng nhập
                    return xeRepository.save(newXe);
                });

        // 2. Tạo giao dịch mới
        GiaoDich newGiaoDich = new GiaoDich();
        newGiaoDich.setXe(xe);
        newGiaoDich.setThoiGianVao(LocalDateTime.now());
        newGiaoDich.setTrangThaiGD("DANG_GUI");

        return giaoDichRepository.save(newGiaoDich);
    }

    /**
     * Xử lý check-out (Không cần sửa signature)
     */
    public GiaoDich checkOut(String bienSo) {
        Xe xe = xeRepository.findByBienSo(bienSo)
                .orElseThrow(() -> new RuntimeException("Lỗi Check-out: Không tìm thấy xe với biển số: " + bienSo));

        GiaoDich giaoDich = giaoDichRepository.findByXeAndTrangThaiGD(xe, "DANG_GUI")
                .orElseThrow(() -> new RuntimeException("Lỗi Check-out: Không tìm thấy giao dịch 'DANG_GUI' của xe: " + bienSo));

        // 3. Cập nhật thông tin check-out
        giaoDich.setThoiGianRa(LocalDateTime.now());
        // Hàm calculateFee giờ đã thông minh hơn
        BigDecimal fee = calculateFee(giaoDich); 
        giaoDich.setPhiGuiXe(fee);
        giaoDich.setTrangThaiGD("DA_THANH_TOAN"); 

        return giaoDichRepository.save(giaoDich);
    }
    
    /**
     * Thuật toán tính phí gửi xe (ĐÃ NÂNG CẤP)
     * Đọc 'loaiXe' từ GiaoDich để áp dụng đơn giá.
     */
    private BigDecimal calculateFee(GiaoDich giaoDich) {
        // --- BƯỚC 1: TÍNH SỐ GIỜ (Giữ nguyên) ---
        Duration duration = Duration.between(giaoDich.getThoiGianVao(), giaoDich.getThoiGianRa());
        long hours = duration.toHours(); 

        if (duration.toMinutes() % 60 > 0) {
            hours++; 
        }
        if (hours == 0) {
            hours = 1;
        }

        // --- BƯỚC 2: XÁC ĐỊNH ĐƠN GIÁ (Nâng cấp) ---
        BigDecimal donGia;
        String loaiXe = giaoDich.getXe().getLoaiXe(); // Lấy loại xe đã lưu

        // So sánh (không phân biệt hoa thường)
        if ("O TO".equalsIgnoreCase(loaiXe) || "OTO".equalsIgnoreCase(loaiXe)) {
            // Đơn giá cho Ô tô (ví dụ: 15.000đ)
            donGia = new BigDecimal("15000"); 
        } else {
            // Mặc định là đơn giá Xe máy (5.000đ)
            donGia = new BigDecimal("5000"); 
        }
        
        // --- BƯỚC 3: TÍNH TỔNG PHÍ (Giữ nguyên) ---
        return donGia.multiply(new BigDecimal(hours));
    }
}