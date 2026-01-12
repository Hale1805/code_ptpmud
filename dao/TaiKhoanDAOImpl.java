package qlsv.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import qlsv.model.TaiKhoan;

/**
 *
 * @author MSI.PC
 */
public class TaiKhoanDAOImpl implements TaiKhoanDAO{

    @Override
    public TaiKhoan login(String tenDangNhap, String matKhau) {
        Connection cons = DBConnect.getConnection();
        String sql = "SELECT * FROM tai_khoan WHERE ten_dang_nhap = ? AND mat_khau = ?;";
        TaiKhoan taiKhoan = null;
        try {
            PreparedStatement ps = cons.prepareStatement(sql);
            ps.setString(1, tenDangNhap);
            ps.setString(2, matKhau);
            ResultSet rs = ps.executeQuery();
            if (rs.next()){
                taiKhoan = new TaiKhoan();
                taiKhoan.setMa_tai_khoan(rs.getInt("ma_tai_khoan"));
                taiKhoan.setTen_dang_nhap(rs.getString("ten_dang_nhap"));
                taiKhoan.setMat_khau(rs.getString("mat_khau"));
                taiKhoan.setTinh_trang(rs.getBoolean("tinh_trang"));
                taiKhoan.setVai_tro(rs.getString("vai_tro"));
                taiKhoan.setMa_hoc_vien(rs.getInt("ma_hoc_vien"));
            }
            ps.close();
            cons.close();
            return taiKhoan;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return taiKhoan;
    }

    @Override
    public int create(TaiKhoan taiKhoan) {
        try {
            Connection cons = DBConnect.getConnection();
            String sql = "INSERT INTO tai_khoan(ten_dang_nhap, mat_khau, tinh_trang, vai_tro, ma_hoc_vien) VALUES(?, ? , ?, ?, ?)";
            PreparedStatement ps = cons.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            
            ps.setString(1, taiKhoan.getTen_dang_nhap());
            ps.setString(2, taiKhoan.getMat_khau());
            ps.setBoolean(3, taiKhoan.isTinh_trang());
            ps.setString(4, taiKhoan.getVai_tro());
            
            //Xử lý ma_hoc_vien: nếu có ID thì lưu, không thì lưu Null
            if (taiKhoan.getMa_hoc_vien() > 0) {
                ps.setInt(5, taiKhoan.getMa_hoc_vien());
            } else {
                ps.setNull(5, java.sql.Types.INTEGER);
            }
            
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
    public int changePassword(int maTaiKhoan, String newPassword) {
        try {
        Connection cons = DBConnect.getConnection();
        String sql = "UPDATE tai_khoan SET mat_khau = ? WHERE ma_tai_khoan = ?";
        PreparedStatement ps = cons.prepareStatement(sql);
        ps.setString(1, newPassword);
        ps.setInt(2, maTaiKhoan);
        int rows = ps.executeUpdate();
        ps.close();
        cons.close();
        return rows;
    } catch (Exception e) {
        e.printStackTrace();
    }
    return 0;
    }

    @Override
    public void deleteByMaHocVien(int maHocVien) {
        Connection cons = DBConnect.getConnection();
        String sql = "DELETE FROM tai_khoan WHERE ma_hoc_vien = ?";
        try {
            PreparedStatement ps = cons.prepareStatement(sql);
            ps.setInt(1, maHocVien);
            ps.executeUpdate();
            
            ps.close();
            cons.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
}
