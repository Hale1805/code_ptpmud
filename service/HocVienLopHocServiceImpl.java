package qlsv.service;

import java.util.List;
import qlsv.dao.HocVienLopHocDAO;
import qlsv.dao.HocVienLopHocImpl;
import qlsv.model.HocVienLopHoc;

/**
 *
 * @author MSI.PC
 */
public class HocVienLopHocServiceImpl implements HocVienLopHocService{
    
    private HocVienLopHocDAO dao = new HocVienLopHocImpl();

    @Override
    public List<HocVienLopHoc> getListByClass(int maLopHoc) {
        return dao.getListByClass(maLopHoc);
    }

    @Override
    public boolean addOrUpdateStudent(HocVienLopHoc hvlh) {
        return dao.addOrUpdateStudent(hvlh);
    }

    @Override
    public int deleteStudentFromClass(int maLopHoc, int maHocVien) {
        return dao.deleteStudentFromClass(maLopHoc, maHocVien);
    }

    @Override
    public boolean isStudentInClass(int maHocVien, int maLopHoc) {
        return dao.isStudentInClass(maHocVien, maLopHoc);
    }
    
}
