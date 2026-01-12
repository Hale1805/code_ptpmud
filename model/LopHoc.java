package qlsv.model;

import java.util.Date;

/**
 *
 * @author MSI.PC
 */
public class LopHoc {
    
    private int ma_lop_hoc;
    private KhoaHoc khoaHoc;
    private String ten_lop;
    private Date ngay_bat_dau;
    private Date ngay_ket_thuc;
    private boolean tinh_trang;

    public LopHoc() {
    }

    public LopHoc(int ma_lop_hoc, KhoaHoc khoaHoc, String ten_lop, Date ngay_bat_dau, Date ngay_ket_thuc, boolean tinh_trang) {
        this.ma_lop_hoc = ma_lop_hoc;
        this.khoaHoc = khoaHoc;
        this.ten_lop = ten_lop;
        this.ngay_bat_dau = ngay_bat_dau;
        this.ngay_ket_thuc = ngay_ket_thuc;
        this.tinh_trang = tinh_trang;
    } 

    public int getMa_lop_hoc() {
        return ma_lop_hoc;
    }

    public void setMa_lop_hoc(int ma_lop_hoc) {
        this.ma_lop_hoc = ma_lop_hoc;
    }

    public KhoaHoc getKhoaHoc() {
        return khoaHoc;
    }

    public void setKhoaHoc(KhoaHoc khoaHoc) {
        this.khoaHoc = khoaHoc;
    }

    public String getTen_lop() {
        return ten_lop;
    }

    public void setTen_lop(String ten_lop) {
        this.ten_lop = ten_lop;
    }

    public Date getNgay_bat_dau() {
        return ngay_bat_dau;
    }

    public void setNgay_bat_dau(Date ngay_bat_dau) {
        this.ngay_bat_dau = ngay_bat_dau;
    }

    public Date getNgay_ket_thuc() {
        return ngay_ket_thuc;
    }

    public void setNgay_ket_thuc(Date ngay_ket_thuc) {
        this.ngay_ket_thuc = ngay_ket_thuc;
    }

    public boolean isTinh_trang() {
        return tinh_trang;
    }

    public void setTinh_trang(boolean tinh_trang) {
        this.tinh_trang = tinh_trang;
    }

    @Override
    public String toString() {
        return ten_lop;
    }
    
}
