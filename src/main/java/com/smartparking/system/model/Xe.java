/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.smartparking.system.model;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "xe") // Tên của bảng trong CSDL [cite: 578]
@Data
/**
 *
 * @author Admin
 */
public class Xe {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maXe;

    @Column(unique = true, nullable = false, length = 30)
    private String bienSo; // [cite: 596]

    @Column(length = 20)
    private String loaiXe; // Ví dụ: "O to", "Xe may" [cite: 599]

    @Column(length = 20)
    private String mauSac; // [cite: 613]
}
