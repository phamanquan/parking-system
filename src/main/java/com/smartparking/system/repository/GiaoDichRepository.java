/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */

package com.smartparking.system.repository;
import com.smartparking.system.model.GiaoDich;
import com.smartparking.system.model.Xe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
/**
 *
 * @author Admin
 */
public interface GiaoDichRepository extends JpaRepository<GiaoDich, Long> {

    // Tìm giao dịch "Đang gửi" dựa trên đối tượng Xe
    // Tự động tạo câu lệnh "SELECT * FROM giao_dich WHERE ma_xe = ? AND trang_thai_gd = ?"
    Optional<GiaoDich> findByXeAndTrangThaiGD(Xe xe, String trangThai);

}
