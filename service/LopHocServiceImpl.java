/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package qlsv.service;

import java.util.List;
import qlsv.dao.LopHocDAO;
import qlsv.dao.LopHocDAOImpl;
import qlsv.model.LopHoc;

/**
 *
 * @author MSI.PC
 */
public class LopHocServiceImpl implements LopHocService{
    
    private LopHocDAO lopHocDAO = null;

    public LopHocServiceImpl() {
        this.lopHocDAO = new LopHocDAOImpl();
    }
    
    
    
    @Override
    public List<LopHoc> getList() {
        return lopHocDAO.getList();
    }

    @Override
    public int createOrUpdate(LopHoc lopHoc) {
        return lopHocDAO.createOrUpdate(lopHoc);
    }

    @Override
    public int delete(int maLopHoc) {
        return lopHocDAO.delete(maLopHoc);
    }
    
}
