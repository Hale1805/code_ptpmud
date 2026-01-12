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
import qlsv.model.KhoaHoc;

/**
 *
 * @author MSI.PC
 */
public class KhoaHocDAOImpl implements KhoaHocDAO{

    @Override
    public List<KhoaHoc> getList() {
        Connection cons = DBConnect.getConnection();
        
        String sql = "SELECT * FROM khoa_hoc";
        List<KhoaHoc> list = new ArrayList<>();
        try {
            PreparedStatement ps = cons.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                KhoaHoc khoaHoc = new KhoaHoc();
                khoaHoc.setMa_khoa_hoc(rs.getInt("ma_khoa_hoc"));
                khoaHoc.setTen_khoa_hoc(rs.getString("ten_khoa_hoc"));
                khoaHoc.setMo_ta(rs.getString("mo_ta"));
                khoaHoc.setTinh_trang(rs.getBoolean("tinh_trang"));
                
                list.add(khoaHoc);
            }
            ps.close();
            cons.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }

    @Override
    public int createOrUpdate(KhoaHoc khoaHoc) {
        try {
            Connection cons = DBConnect.getConnection();
            String sql = "INSERT INTO khoa_hoc(ma_khoa_hoc, ten_khoa_hoc, mo_ta, tinh_trang) "
                    + "VALUES(?,?,?,?) "
                    + "ON DUPLICATE KEY UPDATE ten_khoa_hoc = VALUES(ten_khoa_hoc), mo_ta = VALUES(mo_ta), "
                    + "tinh_trang = VALUES(tinh_trang);";
            PreparedStatement ps = cons.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            
            ps.setInt(1, khoaHoc.getMa_khoa_hoc());
            ps.setString(2, khoaHoc.getTen_khoa_hoc());
            ps.setString(3, khoaHoc.getMo_ta());
            
            ps.setBoolean(4, khoaHoc.isTinh_trang());
            
            ps.execute();
            
            //Lấy ID mới sinh ra (nếu là trường hợp thêm mới)
            ResultSet rs = ps.getGeneratedKeys();
            int generatedKey = 0;
            if (rs.next()){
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
    public int delete(int maKhoaHoc) {
        try {
            Connection cons = DBConnect.getConnection();
            String sql = "DELETE FROM khoa_hoc WHERE ma_khoa_hoc = ?";
            PreparedStatement ps = cons.prepareStatement(sql);
            
            ps.setInt(1, maKhoaHoc);
            
            // executeUpdate trả về số dòng bị ảnh hưởng (1 là xóa thành công, 0 là thất bại)
            int result = ps.executeUpdate();
            
            ps.close();
            cons.close();
            return result;
        } catch (SQLException e) {
        }
        return 0;
    }
}
