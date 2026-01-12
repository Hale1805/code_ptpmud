package qlsv.dao;

import java.util.List;
import qlsv.model.HocVienLopHoc;

/**
 *
 * @author MSI.PC
 */
public interface HocVienLopHocDAO {
    //Quản lý sinh viên trong lớp
    
    // Lấy danh sách sinh viên của 1 lớp cụ thể
    public List<HocVienLopHoc> getListByClass(int maLopHoc);
    
    // Thêm hoặc Cập nhật điểm cho sinh viên
    public boolean addOrUpdateStudent(HocVienLopHoc hvLopHoc);
    
    // Xóa sinh viên khỏi lớp
    public int deleteStudentFromClass(int maLopHoc, int maHocVien);
    
    //Kiểm tra xem học viên đã có trong lớp này chưa
    public boolean isStudentInClass(int maHocVien, int maLopHoc);
}
