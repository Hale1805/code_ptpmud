/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package qlsv.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import qlsv.model.HocVien;
import qlsv.model.KhoaHoc;
import qlsv.model.LopHoc;

/**
 *
 * @author MSI.PC
 */
public class LopHocDAOImpl implements LopHocDAO{

    @Override
    public List<LopHoc> getList() {
        Connection cons = DBConnect.getConnection();
        
        // Chỉ lấy thông tin lớp và tên khóa học tương ứng
        String sql = "SELECT lh.*, kh.ten_khoa_hoc FROM lop_hoc lh "
                   + "INNER JOIN khoa_hoc kh ON lh.ma_khoa_hoc = kh.ma_khoa_hoc";
        List<LopHoc> list = new ArrayList<>();
       
        try {
            PreparedStatement ps = cons.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                LopHoc lopHoc = new LopHoc();
                lopHoc.setMa_lop_hoc(rs.getInt("ma_lop_hoc"));
                lopHoc.setTen_lop(rs.getString("ten_lop"));
                lopHoc.setNgay_bat_dau(rs.getDate("ngay_bat_dau"));
                lopHoc.setNgay_ket_thuc(rs.getDate("ngay_ket_thuc"));
                lopHoc.setTinh_trang(rs.getBoolean("tinh_trang"));
                
                // Tạo đối tượng KhoaHoc con để chứa thông tin
                KhoaHoc khoaHoc = new KhoaHoc();
                khoaHoc.setMa_khoa_hoc(rs.getInt("ma_khoa_hoc"));
                khoaHoc.setTen_khoa_hoc(rs.getString("ten_khoa_hoc"));
                lopHoc.setKhoaHoc(khoaHoc); // Nhét vào Lớp học
                
                list.add(lopHoc);
            }
            ps.close();
            cons.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }

    @Override
    public int createOrUpdate(LopHoc lopHoc) {
        try {
            Connection cons = DBConnect.getConnection();
            
            String sql = "INSERT INTO lop_hoc(ma_lop_hoc, ma_khoa_hoc, ten_lop, ngay_bat_dau, ngay_ket_thuc, tinh_trang) "
                    + "VALUES(?, ?, ?, ?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE ma_khoa_hoc = VALUES(ma_khoa_hoc), ten_lop = VALUES(ten_lop), "
                    + "ngay_bat_dau = VALUES(ngay_bat_dau), ngay_ket_thuc = VALUES(ngay_ket_thuc), tinh_trang = VALUES(tinh_trang);";
            
            PreparedStatement ps = cons.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            
            ps.setInt(1, lopHoc.getMa_lop_hoc());
            
            // Lấy ID từ đối tượng con để lưu vào DB
            ps.setInt(2, lopHoc.getKhoaHoc().getMa_khoa_hoc());
            ps.setString(3, lopHoc.getTen_lop());
            ps.setDate(4, lopHoc.getNgay_bat_dau() != null ? new Date(lopHoc.getNgay_bat_dau().getTime()) : null);
            
            ps.setDate(5, lopHoc.getNgay_ket_thuc() != null ? new Date(lopHoc.getNgay_ket_thuc().getTime()) : null);
            ps.setBoolean(6, lopHoc.isTinh_trang());
            
            ps.execute();
            
            ResultSet rs = ps.getGeneratedKeys();
            int generatedKey = 0;
            if (rs.next()) {
                generatedKey = rs.getInt(1);
            }
            
            ps.close();
            cons.close();
            return generatedKey;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(int maLopHoc) {
        try {
            Connection cons = DBConnect.getConnection();
            String sql = "DELETE FROM lop_hoc WHERE ma_lop_hoc = ?";
            PreparedStatement ps = cons.prepareStatement(sql);
            ps.setInt(1, maLopHoc);
            
            int result = ps.executeUpdate();
            
            ps.close();
            cons.close();
            return result;
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }
    
}
