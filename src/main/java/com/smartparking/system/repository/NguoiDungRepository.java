/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */

package com.smartparking.system.repository;
import com.smartparking.system.model.NguoiDung;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository // Đánh dấu đây là một Repository
/**
 *
 * @author Admin
 */
public interface NguoiDungRepository extends JpaRepository<NguoiDung, Long>{
    // Spring Data JPA sẽ tự động hiểu phương thức này và tạo câu lệnh SQL
    // "SELECT * FROM nguoi_dung WHERE ten_dang_nhap = ?"
    // Điều này cực kỳ mạnh mẽ!
    Optional<NguoiDung> findByTenDangNhap(String tenDangNhap);
}
