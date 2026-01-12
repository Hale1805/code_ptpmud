/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package qlsv.service;

import java.util.List;
import qlsv.dao.KhoaHocDAO;
import qlsv.dao.KhoaHocDAOImpl;
import qlsv.model.KhoaHoc;

/**
 *
 * @author MSI.PC
 */
public class KhoaHocServiceImpl implements KhoaHocService{
    private KhoaHocDAO khoaHocDAO = null;

    public KhoaHocServiceImpl() {
        this.khoaHocDAO = new KhoaHocDAOImpl();
    }
    
    

    @Override
    public List<KhoaHoc> getList() {
        return khoaHocDAO.getList();
    }

    @Override
    public int createOrUpdate(KhoaHoc khoaHoc) {
        return khoaHocDAO.createOrUpdate(khoaHoc);
    }

    @Override
    public int delete(int maKhoaHoc) {
        return khoaHocDAO.delete(maKhoaHoc);
    }
    
    
}
