/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.smartparking.system.model;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "giao_dich") // Tên của bảng trong CSDL [cite: 705]
@Data
/**
 *
 * @author Admin
 */
public class GiaoDich {
@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maGD; // [cite: 720]

    @ManyToOne // Mối quan hệ nhiều-một: Nhiều giao dịch có thể thuộc về một xe
    @JoinColumn(name = "ma_xe", nullable = false) // Tên cột khóa ngoại
    private Xe xe;

    private LocalDateTime thoiGianVao; // [cite: 732]

    private LocalDateTime thoiGianRa; // [cite: 735]

    @Column(precision = 10, scale = 2) // Dùng cho số tiền
    private BigDecimal phiGuiXe; // [cite: 738]

    @Column(length = 20)
    private String trangThaiGD; // Ví dụ: "DANG_GUI", "DA_THANH_TOAN" [cite: 741]

    @Column(length = 20)
    private String hinhThucThanhToan; // [cite: 744]

    @ManyToOne // Nhiều giao dịch có thể được xử lý bởi một nhân viên
    @JoinColumn(name = "ma_nhan_vien")
    private NguoiDung nhanVienThucHien;
}
