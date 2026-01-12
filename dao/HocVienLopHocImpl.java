package qlsv.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import qlsv.model.HocVien;
import qlsv.model.HocVienLopHoc;
import qlsv.model.LopHoc;

/**
 *
 * @author MSI.PC
 */
public class HocVienLopHocImpl implements HocVienLopHocDAO{

    @Override
    public List<HocVienLopHoc> getListByClass(int maLopHoc) {
        Connection cons = DBConnect.getConnection();
        //Lấy thông tin sinh viên + điểm số của lớp học đó
        String sql = "SELECT hv.ma_hoc_vien, hv.ho_ten, hv.so_dien_thoai, "
                + "hvlh.ngay_dang_ky, hvlh.diem_so, hvlh.tinh_trang "
                + "FROM hoc_vien_lop_hoc hvlh "
                + "INNER JOIN hoc_vien hv ON hvlh.ma_hoc_vien = hv.ma_hoc_vien "
                + "WHERE hvlh.ma_lop_hoc = ?";
        List<HocVienLopHoc> list = new ArrayList<>();
        try {
            PreparedStatement ps = cons.prepareStatement(sql);
            ps.setInt(1, maLopHoc);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                HocVienLopHoc hvlh = new HocVienLopHoc();
                
                //set thông tin học viên
                HocVien hv = new HocVien();
                hv.setMa_hoc_vien(rs.getInt("ma_hoc_vien"));
                hv.setHo_ten(rs.getString("ho_ten"));
                hv.setSo_dien_thoai(rs.getString("so_dien_thoai"));
                hvlh.setHocVien(hv);
                
                //Set thông tin điểm và ngày đăng ký
                hvlh.setNgay_dang_ky(rs.getDate("ngay_dang_ky"));
                hvlh.setDiem_so(rs.getFloat("diem_so"));
                hvlh.setTinh_trang(rs.getBoolean("tinh_trang"));
                
                list.add(hvlh);
            }
            ps.close();
            cons.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean addOrUpdateStudent(HocVienLopHoc hvlh) {
        try {
            Connection cons = DBConnect.getConnection();
            String sql = "INSERT INTO hoc_vien_lop_hoc(ma_lop_hoc, ma_hoc_vien, ngay_dang_ky, diem_so, tinh_trang) "
                       + "VALUES(?, ?, ?, ?, ?) "
                       + "ON DUPLICATE KEY UPDATE diem_so = VALUES(diem_so), tinh_trang = VALUES(tinh_trang);";
            PreparedStatement ps = cons.prepareStatement(sql);
            ps.setInt(1, hvlh.getLopHoc().getMa_lop_hoc());
            ps.setInt(2, hvlh.getHocVien().getMa_hoc_vien());
            ps.setDate(3, hvlh.getNgay_dang_ky() != null ? new Date(hvlh.getNgay_dang_ky().getTime()) : null);
            ps.setDouble(4, hvlh.getDiem_so());
            ps.setBoolean(5, hvlh.isTinh_trang());
            
            int result = ps.executeUpdate();
            ps.close();
            cons.close();
            return result > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    @Override
    public int deleteStudentFromClass(int maLopHoc, int maHocVien) {
        try {
            Connection cons = DBConnect.getConnection();
            String sql = "DELETE FROM hoc_vien_lop_hoc WHERE ma_lop_hoc = ? AND ma_hoc_vien = ?";
            PreparedStatement ps = cons.prepareStatement(sql);
            ps.setInt(1, maLopHoc);
            ps.setInt(2, maHocVien);
            int result = ps.executeUpdate();
            ps.close();
            cons.close();
            return result;
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }

    @Override
    public boolean isStudentInClass(int maHocVien, int maLopHoc) {
        Connection cons = DBConnect.getConnection();
        String sql = "SELECT COUNT(*) FROM hoc_vien_lop_hoc WHERE ma_hoc_vien = ? AND ma_lop_hoc = ?";
        try {
            PreparedStatement ps = cons.prepareStatement(sql);
            ps.setInt(1, maHocVien);
            ps.setInt(2, maLopHoc);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1);
                return count > 0;
            }
            ps.close();
            cons.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    
}
