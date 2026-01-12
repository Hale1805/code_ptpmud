package qlsv.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import qlsv.bean.KhoaHocBean;


/**
 *
 * @author MSI.PC
 */
public class ThongKeDAOImpl implements ThongKeDAO{
    
    @Override
    public List<KhoaHocBean> getListByKhoaHoc() {
        Connection cons = DBConnect.getConnection();
        String sql = "SELECT kh.ten_khoa_hoc, COUNT(hvlh.ma_hoc_vien) as so_luong " +
                 "FROM khoa_hoc kh " +
                 "LEFT JOIN lop_hoc lh ON kh.ma_khoa_hoc = lh.ma_khoa_hoc " +
                 "LEFT JOIN hoc_vien_lop_hoc hvlh ON lh.ma_lop_hoc = hvlh.ma_lop_hoc " +
                 "WHERE kh.tinh_trang = 1 " +    //chỉ những khóa học có tình trạng = 1 thì mới hiển thị lên chart
                 "GROUP BY kh.ma_khoa_hoc, kh.ten_khoa_hoc;";
        List<KhoaHocBean> list = new ArrayList<>();
        try {
            PreparedStatement ps = cons.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                KhoaHocBean khoaHocBean = new KhoaHocBean();
                khoaHocBean.setTen_khoa_hoc(rs.getString("ten_khoa_hoc"));
                khoaHocBean.setSo_luong_hoc_vien(rs.getInt("so_luong"));
                list.add(khoaHocBean);
            }
            ps.close();
            cons.close();
            return list;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }
    
}
