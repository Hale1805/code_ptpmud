/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package qlsv.service;

import java.util.List;
import qlsv.model.LopHoc;

/**
 *
 * @author MSI.PC
 */
public interface LopHocService {
    public List<LopHoc> getList();
    
    public int createOrUpdate(LopHoc lopHoc);
    
    public int delete(int maLopHoc);
}
