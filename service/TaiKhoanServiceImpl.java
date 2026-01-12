package qlsv.service;

import qlsv.dao.TaiKhoanDAO;
import qlsv.dao.TaiKhoanDAOImpl;
import qlsv.model.TaiKhoan;

/**
 *
 * @author MSI.PC
 */
public class TaiKhoanServiceImpl implements TaiKhoanService{
    
    private TaiKhoanDAO taiKhoanDAO = null;

    public TaiKhoanServiceImpl() {
        taiKhoanDAO = new TaiKhoanDAOImpl();
    }

    @Override
    public TaiKhoan login(String tenDangNhap, String matKhau) {
        return taiKhoanDAO.login(tenDangNhap, matKhau);
    }

    @Override
    public int create(TaiKhoan taiKhoan) {
        return taiKhoanDAO.create(taiKhoan);
    }

    @Override
    public int changePassword(int maTaiKhoan, String newPassword) {
        return taiKhoanDAO.changePassword(maTaiKhoan, newPassword);
    }
    
    
}
