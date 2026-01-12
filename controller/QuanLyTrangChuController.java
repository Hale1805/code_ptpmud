package qlsv.controller;

import java.util.List;
import javax.swing.JLabel;
import qlsv.model.HocVien;
import qlsv.model.KhoaHoc;
import qlsv.model.LopHoc;
import qlsv.service.HocVienService;
import qlsv.service.HocVienServiceImpl;
import qlsv.service.KhoaHocService;
import qlsv.service.KhoaHocServiceImpl;
import qlsv.service.LopHocService;
import qlsv.service.LopHocServiceImpl;

/**
 *
 * @author MSI.PC
 */
public class QuanLyTrangChuController {
    //Lấy ra chiều dài ( .size() ) trong db của các đối tượng, rồi cho TrangChuJPanel gọi để hiển thị lên Label
    
    private JLabel jlbHocVienNum;
    private JLabel jlbKhoaHocNum;
    private JLabel jlbLopHocNum;
    
    private HocVienService hocVienService = null;
    private KhoaHocService khoaHocService = null;
    private LopHocService lopHocService = null;

    public QuanLyTrangChuController(JLabel jlbHocVienNum, JLabel jlbKhoaHocNum, JLabel jlbLopHocNum) {
        this.jlbHocVienNum = jlbHocVienNum;
        this.jlbKhoaHocNum = jlbKhoaHocNum;
        this.jlbLopHocNum = jlbLopHocNum;
        
        this.hocVienService = new HocVienServiceImpl();
        this.khoaHocService = new KhoaHocServiceImpl();
        this.lopHocService = new LopHocServiceImpl();
    }
    
    public void setData() {
        //1. Đếm số lượng học viên
        List<HocVien> listHocVien = hocVienService.getList();
        if (listHocVien != null){
            jlbHocVienNum.setText(String.valueOf(listHocVien.size()));
        }else {
            jlbHocVienNum.setText("0");
        }
        
        //2. Đếm số lượng khóa học
        List<KhoaHoc> listKhoaHoc = khoaHocService.getList();
        if (listKhoaHoc != null){
            jlbKhoaHocNum.setText(String.valueOf(listKhoaHoc.size()));
        }else {
            jlbKhoaHocNum.setText("0");
        }
        
        //3. Đếm số lượng lớp học
        List<LopHoc> listLopHoc = lopHocService.getList();
        if (listLopHoc != null){
            jlbLopHocNum.setText(String.valueOf(listLopHoc.size()));
        }else {
            jlbLopHocNum.setText("0");
        }
    }
}
