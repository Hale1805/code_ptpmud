/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package qlsv.service;

import java.util.List;
import qlsv.model.KhoaHoc;

/**
 *
 * @author MSI.PC
 */
public interface KhoaHocService {
    public List<KhoaHoc> getList();
    public int createOrUpdate(KhoaHoc khoaHoc);
    public int delete(int maKhoaHoc);
}
