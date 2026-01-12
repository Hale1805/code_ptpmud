package qlsv.controller;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Date;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import qlsv.model.HocVien;
import qlsv.model.HocVienLopHoc;
import qlsv.model.LopHoc;
import qlsv.service.HocVienLopHocService;
import qlsv.service.HocVienLopHocServiceImpl;
import qlsv.service.HocVienService;
import qlsv.service.HocVienServiceImpl;
import java.text.DecimalFormat;
import java.util.concurrent.TimeUnit;
import qlsv.utility.DataExport;

/**
 *
 * @author MSI.PC
 */
public class ChiTietLopHocController {
    private JPanel jpnView;
    private JComboBox<HocVien> jcbHocVien;
    private JButton btnAdd;
    private JTextField jtfDiem;
    private JButton btnDelete;
    private JButton btnUpdate;
    private JButton btnModify;
    private JButton btnExport;
    private JLabel jlbMsg;
    
    private LopHoc lopHocSelected; //lớp đang được chọn để quản lý
    private HocVienLopHocService hvlhService;
    private HocVienService hocVienService;
    private JTable table;
    
    //Cột hiển thị: mã sv, tên, ngày vào lớp, điểm
    private final String[] COLUMNS = {"Mã SV", "Họ Tên", "Ngày Đăng Ký", "Điểm Số", "Tình Trạng"};

    public ChiTietLopHocController(JPanel jpnView, JComboBox<HocVien> jcbHocVien, JButton btnAdd, JTextField jtfDiem, JButton btnUpdate, JButton btnDelete, JButton btnModify, JButton btnExport, JLabel jlbMsg) {
        this.jpnView = jpnView;
        this.jcbHocVien = jcbHocVien;
        this.btnAdd = btnAdd;
        this.jtfDiem = jtfDiem;
        this.btnUpdate = btnUpdate;
        this.btnDelete = btnDelete;
        this.btnModify = btnModify;
        this.btnExport = btnExport;
        this.jlbMsg = jlbMsg;
 
        this.hvlhService = new HocVienLopHocServiceImpl();
        this.hocVienService = new HocVienServiceImpl();
        this.table = table;
    }
    
    public void setView(LopHoc lopHoc) {
        this.lopHocSelected = lopHoc;
        
        // 1. Load danh sách tất cả học viên vào ComboBox (để chọn thêm)
        jcbHocVien.removeAllItems();
        List<HocVien> listAllSv = hocVienService.getList();
        for (HocVien hv : listAllSv) {
            if (hv.isTinh_trang()) {
                jcbHocVien.addItem(hv);
            }
        }
        
        // 2. Load danh sách học viên ĐANG CÓ trong lớp ra bảng
        setDataToTable();
        
        //Logic check tình trạng lớp
        if (!lopHocSelected.isTinh_trang()) {
            btnAdd.setEnabled(false);
            btnAdd.setBackground(Color.GRAY);
            jcbHocVien.setEnabled(false);
            
            jlbMsg.setText("Chỉ được phép chỉnh sửa dữ liệu cũ!");
            jlbMsg.setForeground(Color.RED);
        } else {
            //Nếu lớp đang mở (tình trạng = 1) thì đảm bảo nút vẫn sáng
            btnAdd.setEnabled(true);
            btnAdd.setBackground(new Color(153, 255, 51));
            jcbHocVien.setEnabled(true);
        }
        
        // 3. Kích hoạt sự kiện các nút
        setEvent();
    }
    
    private void setDataToTable() {
        List<HocVienLopHoc> listItem = hvlhService.getListByClass(lopHocSelected.getMa_lop_hoc());
        
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        model.setColumnIdentifiers(COLUMNS);
        
        DecimalFormat df = new DecimalFormat("#.##");
        
        for (HocVienLopHoc item : listItem) {
            Object[] row = new Object[5];
            row[0] = item.getHocVien().getMa_hoc_vien();
            row[1] = item.getHocVien().getHo_ten();
            row[2] = item.getNgay_dang_ky();
            row[3] = df.format(item.getDiem_so());
            row[4] = item.isTinh_trang() ? "Đang học" : "Nghỉ";
            model.addRow(row);
        }
        
        table = new JTable(model);
        // Style bảng một chút cho đẹp
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.setRowHeight(30);
        
        // Sự kiện click vào dòng trong bảng -> Đổ điểm lên ô nhập
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (table.getSelectedRow() != -1) {
                    int row = table.getSelectedRow();
                    String diem = table.getValueAt(row, 3).toString();
                    jtfDiem.setText(diem);
                }
            }
        });

        JScrollPane scroll = new JScrollPane();
        scroll.getViewport().add(table);
        scroll.setPreferredSize(new Dimension(1300, 400));
        
        jpnView.removeAll();
        jpnView.setLayout(new BorderLayout());
        jpnView.add(scroll);
        jpnView.validate();
        jpnView.repaint();
    }
    
    private void setEvent() {
        //Nút thêm sinh viên
        btnAdd.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!btnAdd.isEnabled()) {    //kiểm tra nếu nút đang bị disable thì không làm gì cả
                    return;
                }
                
                //Chặn nếu lớp đã kết thúc
                if (!lopHocSelected.isTinh_trang()) {
                    JOptionPane.showMessageDialog(null, "Lớp học đã kết thúc, không thể thêm mới học viên");
                    return;
                }
                
                try {
                    HocVien svSelected = (HocVien) jcbHocVien.getSelectedItem();
                    Date ngayHienTai = new Date();
                    Date ngayBatDauLop = lopHocSelected.getNgay_bat_dau();
                    
                    //Kiểm tra đã tồn tại trong lớp chưa (chặn việc thêm người đã tồn tại trong danh sách)
                    //Duyệt qua từng dòng trong bảng đang hiển thị
                    for (int i = 0; i < table.getRowCount(); i++) {
                        //Lấy mã sv ở cột 0
                        int maSvTrongBang = (int) table.getValueAt(i, 0);
                        //so sánh với mã sv đang chọn
                        if (maSvTrongBang == svSelected.getMa_hoc_vien()) {
                            jlbMsg.setText("Sinh viên " + svSelected.getHo_ten() + " đã có trong lớp này!");
                            jlbMsg.setForeground(Color.RED);
                            return;
                        }
                    }
                    
                    if (ngayBatDauLop != null) {
                        //tính khoảng cách thời gian theo mili giây
                        long diffInMillies = ngayHienTai.getTime() - ngayBatDauLop.getTime();
                        //đổi sang ngày
                        long diffInDays = TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS);
                        
                        //nếu ngày hiện tại trễ hơn ngày bắt đầu quá 10 ngày
                        if (diffInDays >= 10) {
                            jlbMsg.setText("Đã quá hạn đăng ký " + diffInDays + " ngày!");
                            jlbMsg.setForeground(Color.RED);
                            return;
                        }
                    }
                    
                    HocVienLopHoc hvlh = new HocVienLopHoc();
                    hvlh.setLopHoc(lopHocSelected);
                    hvlh.setHocVien(svSelected);
                    hvlh.setNgay_dang_ky(new Date()); // Lấy ngày hiện tại
                    hvlh.setDiem_so(0); // Mặc định 0 điểm
                    hvlh.setTinh_trang(true);
                    
                    if (hvlhService.addOrUpdateStudent(hvlh)) {
                        jlbMsg.setText("Thêm thành công: " + svSelected.getHo_ten());
                        jlbMsg.setForeground(Color.BLUE);
                        setDataToTable(); // Load lại bảng
                    } else {
                        jlbMsg.setText("Thất bại! Có thể SV này đã có trong lớp.");
                        jlbMsg.setForeground(Color.RED);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btnAdd.isEnabled()) { // Chỉ đổi màu khi nút đang hoạt động
                    btnAdd.setBackground(new Color(0, 200, 83));
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (btnAdd.isEnabled()) {
                    btnAdd.setBackground(new Color(153, 255, 51));
                }
            }
        });
        
        //Nút cập nhật điểm
        btnUpdate.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row == -1) {
                    jlbMsg.setText("Vui lòng chọn sinh viên trong bảng để chấm điểm!");
                    return;
                }
                
                try {
                    int maSv = (int) table.getValueAt(row, 0);
                    float diem = Float.parseFloat(jtfDiem.getText());
                    if (diem < 0 || diem > 10) {
                        jlbMsg.setText("Điểm phải từ 0 - 10");
                        return;
                    }
                    
                    // Tạo đối tượng để update
                    HocVienLopHoc hvlh = new HocVienLopHoc();
                    LopHoc lh = new LopHoc();
                    lh.setMa_lop_hoc(lopHocSelected.getMa_lop_hoc());
                    hvlh.setLopHoc(lh);
                    
                    HocVien hv = new HocVien();
                    hv.setMa_hoc_vien(maSv);
                    hvlh.setHocVien(hv);
                    
                    hvlh.setDiem_so(diem);
                    hvlh.setTinh_trang(true); // Mặc định vẫn đang học
                    hvlh.setNgay_dang_ky(new Date()); // Giữ nguyên ngày cũng đc, hoặc update
                    
                    if (hvlhService.addOrUpdateStudent(hvlh)) {
                        jlbMsg.setText("Đã cập nhật điểm!");
                        jlbMsg.setForeground(Color.BLUE);
                        setDataToTable();
                    }
                } catch (NumberFormatException ex) {
                    jlbMsg.setText("Điểm số không hợp lệ!");
                }
            }
        });
        
        //Nút xóa khỏi lớp
        btnDelete.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row == -1) {
                    jlbMsg.setText("Chọn sinh viên cần xóa!");
                    return;
                }
                
                int confirm = JOptionPane.showConfirmDialog(null, "Chắc chắn muốn xóa SV này khỏi lớp?", "Cảnh báo", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    int maSv = (int) table.getValueAt(row, 0);
                    int result = hvlhService.deleteStudentFromClass(lopHocSelected.getMa_lop_hoc(), maSv);
                    if (result > 0) {
                        jlbMsg.setText("Đã xóa sinh viên khỏi lớp.");
                        setDataToTable();
                    }
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                btnDelete.setBackground(new Color(255, 0, 51));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnDelete.setBackground(new Color(153, 255, 51));
            }
            
            
        });
        
        btnModify.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row == -1) {
                    jlbMsg.setText("Vui lòng chọn học viên");
                    jlbMsg.setForeground(Color.RED);
                    return;
                }
                
                try {
                    //1. Lấy thông tin hiện tại từ bảng để không bị mất dữ liệu cũ
                    int maSv = (int) table.getValueAt(row, 0);
                    String hoTen = table.getValueAt(row, 1).toString();
                    Date ngayDangKy = (Date) table.getValueAt(row, 2);
                    
                    //Lấy điểm
                    String diemStr = table.getValueAt(row, 3).toString().replace(",", ".");
                    float diem = Float.parseFloat(diemStr);
                    
                    //2. Xác định trạng thái mới (đảo ngược trạng thái cũ)
                    String statusStr = table.getValueAt(row, 4).toString();
                    boolean currentStatus = statusStr.equalsIgnoreCase("Đang học");
                    boolean newStatus = !currentStatus;
                    
                    //3. Hỏi xác nhận
                    String msgStatus = newStatus ? "ĐANG HỌC" : "NGHỈ";
                    int confirm = JOptionPane.showConfirmDialog(null, "Bạn muốn đổi trạng thái của " + hoTen + " thành: " +msgStatus + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
                    
                    if (confirm == JOptionPane.YES_OPTION) {
                        //4. Tạo đối tượng update
                        HocVienLopHoc hvlh = new HocVienLopHoc();
                        hvlh.setLopHoc(lopHocSelected);
                        
                        HocVien hv = new HocVien();
                        hv.setMa_hoc_vien(maSv);
                        hvlh.setHocVien(hv);
                        
                        hvlh.setNgay_dang_ky(ngayDangKy);
                        hvlh.setDiem_so(diem);
                        hvlh.setTinh_trang(newStatus);   //Cập nhật trạng thái mới
                        
                        if (hvlhService.addOrUpdateStudent(hvlh)) {
                            jlbMsg.setText("Cập nhật trạng thái thành công!");
                            jlbMsg.setForeground(Color.BLUE);
                            setDataToTable(); // Load lại bảng
                        } else {
                            jlbMsg.setText("Có lỗi xảy ra!");
                        }
                } 
            } catch (Exception ex) {
                ex.printStackTrace();
                jlbMsg.setText("Lỗi dữ liệu: " + ex.toString());
            }
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                btnModify.setBackground(new Color(255, 193, 7)); // Màu vàng cảnh báo
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnModify.setBackground(new Color(153, 255, 51));
            }
        });
        
        btnExport.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    //Tạo tên File/Sheet động theo tên lớp
                    String tenLop = lopHocSelected.getTen_lop();
                    //Loại bỏ các ký tự đặc biệt để làm tên Sheet cho an toàn
                    String sheetName = "Lop_" + lopHocSelected.getMa_lop_hoc();
                    
                    //Tạo tiêu đề to ở dòng đầu tiên
                    String title = "DANH SACH HỌC VIÊN - " + tenLop.toUpperCase();
                    
                    //Gọi hàm xuất excel có sẵn
                    DataExport.exportToExcel(table, sheetName, title);
                    
                } catch (Exception ex) {
                    ex.printStackTrace();
                    jlbMsg.setText("Lỗi xuất file: " + ex.getMessage());
                }
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                btnExport.setBackground(new Color(0, 200, 83));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnExport.setBackground(new Color(153, 255, 51));
            }
        });
    }
}
