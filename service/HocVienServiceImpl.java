/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package qlsv.service;

import java.util.List;
import qlsv.dao.HocVienDAO;
import qlsv.dao.HocVienDAOImpl;
import qlsv.dao.TaiKhoanDAO;
import qlsv.dao.TaiKhoanDAOImpl;
import qlsv.model.HocVien;

/**
 *
 * @author MSI.PC
 */
public class HocVienServiceImpl implements HocVienService{
    
    private HocVienDAO hocVienDAO = null;
    private TaiKhoanDAO taiKhoanDAO = null;

    public HocVienServiceImpl() {
        this.hocVienDAO = new HocVienDAOImpl();
        this.taiKhoanDAO = new TaiKhoanDAOImpl();
    }
    
    
    @Override
    public List<HocVien> getList() {
        return hocVienDAO.getList();
    }
    
     @Override
    public int createOrUpdate(HocVien hocVien) {
        return hocVienDAO.createOrUpdate(hocVien);
    }
    
    @Override
    public int delete(int maHocVien) {
        //Xóa tài khoản trước
        taiKhoanDAO.deleteByMaHocVien(maHocVien);
        
        //Sau đó mới xóa học viên như bình thường
        return hocVienDAO.delete(maHocVien);
}

    @Override
    public HocVien getHocVienById(int maHocVien) {
        return hocVienDAO.getHocVienById(maHocVien);
    }
    
}
/*Thêm service để lấy danh sách, thay vì dùng luôn HocVienDAOImpl để get danh sách thì ta lại tạo thêm cái class service này để lấy danh sách
mục đích là trong trường hợp nếu có thêm yêu cầu khác với dữ liệu thì ta có thể xử lý nó trong service. Chứ nếu chỉ lấy data không thôi thì service sẽ hơi thừa thãi
*/