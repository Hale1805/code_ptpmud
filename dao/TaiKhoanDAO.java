/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package qlsv.dao;

import qlsv.model.TaiKhoan;

/**
 *
 * @author MSI.PC
 */
public interface TaiKhoanDAO {
    public TaiKhoan login(String tenDangNhap, String matKhau);
    public int create(TaiKhoan taiKhoan);   //tạo tài khoản mới
    public int changePassword(int maTaiKhoan, String newPassword);
    
    //xóa luôn tài khoản khi xóa học viên
    public void deleteByMaHocVien(int maHocVien);
}
