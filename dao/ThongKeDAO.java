package qlsv.dao;

import java.util.List;
import qlsv.bean.KhoaHocBean;
import qlsv.bean.LopHocBean;

/**
 *
 * @author MSI.PC
 */
public interface ThongKeDAO {
    //public List<LopHocBean> getListByLopHoc();
    public List<KhoaHocBean> getListByKhoaHoc();
}
