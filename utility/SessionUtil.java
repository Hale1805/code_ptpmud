package qlsv.utility;

import qlsv.model.TaiKhoan;

/**
 *
 * @author MSI.PC
 */
public class SessionUtil {
    private static TaiKhoan taiKhoanHienTai;

    public static TaiKhoan getTaiKhoanHienTai() {
        return taiKhoanHienTai;
    }

    public static void setTaiKhoanHienTai(TaiKhoan taiKhoanHienTai) {
        SessionUtil.taiKhoanHienTai = taiKhoanHienTai;
    }
    
    //Hàm kiểm tra xem có phải Admin không
    public static boolean isAdmin() {
        return taiKhoanHienTai != null && "Admin".equalsIgnoreCase(taiKhoanHienTai.getVai_tro());
    }
    
    //Hàm kiểm tra xem có phải Giaos viên không
    public static boolean isGiaoVien() {
        return taiKhoanHienTai != null && "GiaoVien".equalsIgnoreCase(taiKhoanHienTai.getVai_tro());
    }
    
    //Hàm kiểm tra xem có phải học viên không
    public static boolean isHocVien() {
        return taiKhoanHienTai != null && "HocVien".equalsIgnoreCase(taiKhoanHienTai.getVai_tro());
    }
}
