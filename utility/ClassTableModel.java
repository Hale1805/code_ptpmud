package qlsv.utility;

import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import qlsv.model.HocVien;
import qlsv.model.KhoaHoc;
import qlsv.model.LopHoc;

/**
 *
 * @author MSI.PC
 */
/*trình bày cách dữ liệu hiển thị*/
/*Tạo ra một DefaultTableModel để giúp cho Table (bên controller) có thể hiểu và hiển thị được dữ liệu*/
public class ClassTableModel {
    public DefaultTableModel setTableHocVien(List<HocVien> listItem, String[] listColumn){      //đầu vào là danh sách đối tượng HocVien cùng với tiêu đề cột (column)
        DefaultTableModel dtm = new DefaultTableModel(){
            @Override
            public boolean isCellEditable(int row, int column) {   //không cho người dùng sửa trực tiếp trên bảng (trả về false)
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                //Nếu bảng có dữ liệu, lấy kiểu dữ liệu thực tế của dòng đầu tiên
                if (getRowCount() > 0 && getValueAt(0, columnIndex) != null){
                    return getValueAt(0, columnIndex).getClass(); //getValueAt(row, column)
                }
                return super.getColumnClass(columnIndex);
            }   
        };
        
        dtm.setColumnIdentifiers(listColumn);   //dán nhãn cho các cột (tên column)
        int rows = listItem.size();             //đếm xem có bao nhiêu học viên trong danh sách (để còn lặp)
        int columns = listColumn.length;        //Đếm xem có bao nhiêu cột
        Object[] obj;
        HocVien hocVien = null;
        if (rows > 0){
            for (int i=0; i<rows; i++){
                hocVien = listItem.get(i);
                obj = new Object[columns];
                obj[0] = hocVien.getMa_hoc_vien();
                obj[1] = (i + 1);    //cột số thứ tự
                obj[2] = hocVien.getHo_ten();
                obj[3] = (hocVien.getNgay_sinh());
                obj[4] = hocVien.isGioi_tinh() == true ? "Nam" : "Nữ";
                obj[5] = hocVien.getSo_dien_thoai();
                obj[6] = hocVien.getDia_chi();
                obj[7] = hocVien.isTinh_trang();
                dtm.addRow(obj);
            }
        }
        
        return dtm;
    }
    
    public DefaultTableModel setTableKhoaHoc(List<KhoaHoc> listItem, String[] listColumn) {
        DefaultTableModel dtm = new DefaultTableModel(){
            @Override
            public boolean isCellEditable(int row, int column) {   //không cho người dùng sửa trực tiếp trên bảng (trả về false)
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                //Nếu bảng có dữ liệu, lấy kiểu dữ liệu thực tế của dòng đầu tiên
                if (getRowCount() > 0 && getValueAt(0, columnIndex) != null){
                    return getValueAt(0, columnIndex).getClass(); //getValueAt(row, column)
                }
                return super.getColumnClass(columnIndex);
            }   
        };
        
        dtm.setColumnIdentifiers(listColumn);
        int rows = listItem.size();
        if (rows > 0){
            for (int i = 0; i < rows; i++){
                KhoaHoc khoaHoc = listItem.get(i);
                Object[] obj = new Object[listColumn.length];
                obj[0] = khoaHoc.getMa_khoa_hoc();
                obj[1] = (i+1);
                obj[2] = khoaHoc.getTen_khoa_hoc();
                obj[3] = khoaHoc.getMo_ta();
                obj[4] = khoaHoc.isTinh_trang();
                dtm.addRow(obj);
            }
        }
        return dtm;
    }
    
    public DefaultTableModel setTableLopHoc(List<LopHoc> listItem, String[] listColumn) {
        DefaultTableModel dtm = new DefaultTableModel(){
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                //Nếu bảng có dữ liệu, lấy kiểu dữ liệu thực tế của dòng đầu tiên
                if (getRowCount() > 0 && getValueAt(0, columnIndex) != null){
                    return getValueAt(0, columnIndex).getClass(); //getValueAt(row, column)
                }
                return super.getColumnClass(columnIndex);   //nếu bảng trống hoặc null, trả vè mặc định là Object
            }
        };
        
        dtm.setColumnIdentifiers(listColumn);
        int rows = listItem.size();
        if (rows > 0) {
            for (int i = 0; i < rows; i++) {
            LopHoc lopHoc = listItem.get(i);
            Object[] obj = new Object[listColumn.length];
            
            // Cột 0: Mã lớp học (thường sẽ ẩn đi)
            obj[0] = lopHoc.getMa_lop_hoc();
            
            // Cột 1: STT
            obj[1] = (i + 1);
            
            // Cột 2: Tên lớp
            obj[2] = lopHoc.getTen_lop();

            // Cột 3: Tên Khóa Học (Lấy từ đối tượng KhoaHoc lồng bên trong)
            if (lopHoc.getKhoaHoc() != null) {
                obj[3] = lopHoc.getKhoaHoc().getTen_khoa_hoc();
            } else {
                obj[3] = "N/A";
            }
            
            // Cột 4: Ngày bắt đầu
            obj[4] = lopHoc.getNgay_bat_dau();
            
            // Cột 5: ngày kết thúc
            obj[5] = lopHoc.getNgay_ket_thuc();
            obj[6] = lopHoc.isTinh_trang();
            dtm.addRow(obj);
          }
       }
        return dtm;
    }
}
