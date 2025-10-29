/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */

package com.smartparking.system.repository;
import com.smartparking.system.model.Xe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
/**
 *
 * @author Admin
 */
public interface XeRepository extends JpaRepository<Xe, Long>{
    // Tự động tạo câu lệnh "SELECT * FROM xe WHERE bien_so = ?"
    Optional<Xe> findByBienSo(String bienSo);
}
