/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package qlsv.service;

import qlsv.model.TaiKhoan;

/**
 *
 * @author MSI.PC
 */
public interface TaiKhoanService {
    public TaiKhoan login(String tenDangNhap, String matKhau);
    public int create(TaiKhoan taiKhoan);
    public int changePassword(int maTaiKhoan, String newPassword);
}
