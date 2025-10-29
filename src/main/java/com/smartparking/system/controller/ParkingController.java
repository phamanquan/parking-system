/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.smartparking.system.controller;

import com.smartparking.system.model.GiaoDich;
import com.smartparking.system.service.AnprService;
import com.smartparking.system.service.ParkingService;
import io.swagger.v3.oas.annotations.media.Schema; // <-- Dòng import đã được thêm
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/parking")
public class ParkingController {

    @Autowired
    private ParkingService parkingService;

    @Autowired
    private AnprService anprService;

    /**
     * Chức năng Check-in ĐÃ NÂNG CẤP:
     * 1. @RequestParam(value = "image", required = false) -> File ảnh để quét ANPR.
     * 2. @RequestParam(value = "bienSo", required = false) -> Chuỗi biển số nhập tay.
     * 3. @RequestParam(value = "loaiXe") -> Có COMBO BOX lựa chọn "Xe may" hoặc "O to".
     */
    @PostMapping(value = "/check-in", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public GiaoDich handleCheckIn(
            @RequestParam(value = "image", required = false) MultipartFile imageFile,
            @RequestParam(value = "bienSo", required = false) String bienSo,
            @RequestParam(value = "loaiXe") @Schema(allowableValues = {"Xe may", "O to"}) String loaiXe) { // <-- SỬA Ở ĐÂY
        
        String finalBienSo;

        if (bienSo != null && !bienSo.trim().isEmpty()) {
            finalBienSo = bienSo.trim().toUpperCase();
        } else if (imageFile != null && !imageFile.isEmpty()) {
            finalBienSo = anprService.recognizeLicensePlate(imageFile);
        } else {
            throw new IllegalArgumentException("Lỗi: Cần cung cấp 'image' (file ảnh) hoặc 'bienSo' (chuỗi biển số).");
        }

        if (loaiXe == null || loaiXe.trim().isEmpty()) {
             throw new IllegalArgumentException("Lỗi: Cần cung cấp 'loaiXe' (loại xe).");
        }

        // Gọi service check-in với cả biển số VÀ loại xe
        return parkingService.checkIn(finalBienSo, loaiXe.trim());
    }

    /**
     * Chức năng Check-out:
     */
    @PostMapping("/check-out")
    public GiaoDich handleCheckOut(@RequestParam("bienSo") String bienSo) {
        if (bienSo == null || bienSo.trim().isEmpty()) {
            throw new IllegalArgumentException("Lỗi: Cần cung cấp 'bienSo' (chuỗi biển số).");
        }
        return parkingService.checkOut(bienSo.trim().toUpperCase());
    }
}