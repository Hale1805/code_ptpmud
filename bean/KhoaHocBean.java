package qlsv.bean;

import java.util.Date;

/**
 *
 * @author MSI.PC
 */
public class KhoaHocBean {
    private String ten_khoa_hoc;
    private int so_luong_hoc_vien;

    public KhoaHocBean() {
    }

    public KhoaHocBean(String ten_khoa_hoc, int so_luong_hoc_vien) {
        this.ten_khoa_hoc = ten_khoa_hoc;
        this.so_luong_hoc_vien = so_luong_hoc_vien;
    }

    public String getTen_khoa_hoc() {
        return ten_khoa_hoc;
    }

    public void setTen_khoa_hoc(String ten_khoa_hoc) {
        this.ten_khoa_hoc = ten_khoa_hoc;
    }

    public int getSo_luong_hoc_vien() {
        return so_luong_hoc_vien;
    }

    public void setSo_luong_hoc_vien(int so_luong_hoc_vien) {
        this.so_luong_hoc_vien = so_luong_hoc_vien;
    }
    
    
}
