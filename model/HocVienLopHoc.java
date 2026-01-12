package qlsv.model;

import java.util.Date;

/**
 *
 * @author MSI.PC
 */
public class HocVienLopHoc {
    private LopHoc lopHoc;      // Khóa ngoại 1
    private HocVien hocVien;    // Khóa ngoại 2
    private Date ngay_dang_ky;
    private double diem_so;     // Lưu điểm
    private boolean tinh_trang;

    public HocVienLopHoc() {
    }

    public LopHoc getLopHoc() {
        return lopHoc;
    }

    public void setLopHoc(LopHoc lopHoc) {
        this.lopHoc = lopHoc;
    }

    public HocVien getHocVien() {
        return hocVien;
    }

    public void setHocVien(HocVien hocVien) {
        this.hocVien = hocVien;
    }

    public Date getNgay_dang_ky() {
        return ngay_dang_ky;
    }

    public void setNgay_dang_ky(Date ngay_dang_ky) {
        this.ngay_dang_ky = ngay_dang_ky;
    }

    public double getDiem_so() {
        return diem_so;
    }

    public void setDiem_so(double diem_so) {
        this.diem_so = diem_so;
    }

    public boolean isTinh_trang() {
        return tinh_trang;
    }

    public void setTinh_trang(boolean tinh_trang) {
        this.tinh_trang = tinh_trang;
    }
    
    
}
