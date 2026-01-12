/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package qlsv.service;

import java.util.List;
import qlsv.model.HocVien;

/**
 *
 * @author MSI.PC
 */
public interface HocVienService {
    public List<HocVien> getList();
    
    public int createOrUpdate(HocVien hocVien);
    public int delete(int maHocVien);
    public HocVien getHocVienById(int maHocVien);
}
