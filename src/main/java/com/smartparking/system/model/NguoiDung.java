/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.smartparking.system.model;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity // Đánh dấu đây là một Entity, tương ứng với một bảng trong CSDL
@Table(name = "nguoi_dung") // Tên của bảng trong CSDL [cite: 789]
@Data // Annotation của Lombok, tự động tạo getters, setters, toString...
/**
 *
 * @author Admin
 */
public class NguoiDung {
    @Id // Đánh dấu đây là khóa chính [cite: 805]
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Khóa chính tự động tăng
    private Long maNguoiDung;

    @Column(unique = true, nullable = false, length = 30) // Cột không được null, phải là duy nhất [cite: 807]
    private String tenDangNhap;

    @Column(nullable = false, length = 255) // Mật khẩu được mã hóa sẽ dài [cite: 812]
    private String matKhau;

    @Column(length = 50)
    private String hoTen;

    @Column(unique = true, length = 50)
    private String email;

    @Column(length = 20)
    private String quyenTruyCap; // Ví dụ: "ADMIN", "STAFF" [cite: 823]

    @Column(length = 15)
    private String trangThai; // Ví dụ: "Hoat Dong", "Khoa" [cite: 826]

    private LocalDateTime ngayTao;
    
    private LocalDateTime lanDangNhapCuoi;
}
