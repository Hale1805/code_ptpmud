package qlsv.controller;

import com.toedter.calendar.JDateChooser;
import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import qlsv.model.HocVien;
import qlsv.model.KhoaHoc;
import qlsv.model.LopHoc;
import qlsv.service.HocVienServiceImpl;
import qlsv.service.KhoaHocService;
import qlsv.service.KhoaHocServiceImpl;
import qlsv.service.LopHocService;
import qlsv.service.LopHocServiceImpl;
import qlsv.utility.SessionUtil;
import qlsv.view.ChiTietLopHocJFrame;

public class LopHocController {
    
    private JButton btnSubmit;
    private JTextField jtfMaLopHoc;
    private JTextField jtfTenLop;
    private JComboBox<KhoaHoc> jcbKhoaHoc;
    private JDateChooser jdcNgayBatDau;
    private JDateChooser jdcNgayKetThuc;
    private JCheckBox jcbTinhTrang;
    private JLabel jlbMsg;
    private JButton btnViewStudent;
    
    private LopHoc lopHoc = null;
    
    private LopHocService lopHocService = null;
    private KhoaHocService khoaHocService = null;

    public LopHocController(JButton btnSubmit, JTextField jtfMaLopHoc, JTextField jtfTenLop, JComboBox<KhoaHoc> jcbKhoaHoc, JDateChooser jdcNgayBatDau, JDateChooser jdcNgayKetThuc, JCheckBox jcbTinhTrang, JLabel jlbMsg, JButton btnViewStudent) {
        this.btnSubmit = btnSubmit;
        this.jtfMaLopHoc = jtfMaLopHoc;
        this.jtfTenLop = jtfTenLop;
        this.jcbKhoaHoc = jcbKhoaHoc;
        this.jdcNgayBatDau = jdcNgayBatDau;
        this.jdcNgayKetThuc = jdcNgayKetThuc;
        this.jcbTinhTrang = jcbTinhTrang;
        this.jlbMsg = jlbMsg;
        this.btnViewStudent = btnViewStudent;
        
        this.lopHocService = new LopHocServiceImpl();
        this.khoaHocService = new KhoaHocServiceImpl();
    }
    
    public void setView(LopHoc lopHoc) {
        this.lopHoc = lopHoc;
                
        // 1. Load dữ liệu vào ComboBox Khóa Học
        jcbKhoaHoc.removeAllItems();
        
        List<KhoaHoc> listKhoaHoc = khoaHocService.getList();
        for (KhoaHoc kh : listKhoaHoc) {
            boolean isOpen = kh.isTinh_trang();
            boolean isSelectedCourse = (lopHoc.getKhoaHoc() != null && kh.getMa_khoa_hoc() == lopHoc.getKhoaHoc().getMa_khoa_hoc());
            
            if (isOpen || isSelectedCourse){
                jcbKhoaHoc.addItem(kh);
            }
        }
        
        // 2. Set dữ liệu lên form (nếu là Sửa)
        if (lopHoc.getMa_lop_hoc() != 0) {
            jtfMaLopHoc.setText("#" + lopHoc.getMa_lop_hoc());
            jtfTenLop.setText(lopHoc.getTen_lop());
            jdcNgayBatDau.setDate(lopHoc.getNgay_bat_dau());
            jdcNgayKetThuc.setDate(lopHoc.getNgay_ket_thuc());
            jcbTinhTrang.setSelected(lopHoc.isTinh_trang());
            
            // Chọn lại đúng item trong danh sách
            // (Cần override equals trong model để chạy chính xác tuyệt đối, nhưng cách này cũng ổn với list nhỏ)
            
            for(int i=0; i<jcbKhoaHoc.getItemCount(); i++){
                KhoaHoc kh = jcbKhoaHoc.getItemAt(i);
                if(kh.getMa_khoa_hoc() == lopHoc.getKhoaHoc().getMa_khoa_hoc()){
                    jcbKhoaHoc.setSelectedIndex(i);
                    break;
                }
            }
        } else {
             jtfMaLopHoc.setText("");
             jtfTenLop.setText("");
             //btnViewStudent.setEnabled(false);
        }
        jtfMaLopHoc.setEditable(false); // Mã lớp học tự sinh hoặc readonly
        
        setEvent();
    }
    
    public void setEvent() {
        btnSubmit.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    
                    if (jtfTenLop.getText().trim().length() == 0 || jdcNgayBatDau.getDate() == null) {
                        jlbMsg.setText("Vui lòng nhập tên lớp và ngày bắt đầu!");
                        return;
                    }
                    //Validate Ngày kết thúc phải sau Ngày bắt đầu
                    if (jdcNgayKetThuc.getDate() != null && jdcNgayKetThuc.getDate().before(jdcNgayBatDau.getDate())) {
                        jlbMsg.setText("Ngày kết thúc phải lớn hơn ngày bắt đầu!");
                        jlbMsg.setForeground(Color.RED);
                        return; 
                    }
                    // Lấy đối tượng được chọn từ ComboBox
                    
                    lopHoc.setTen_lop(jtfTenLop.getText().trim());
                    lopHoc.setKhoaHoc((KhoaHoc) jcbKhoaHoc.getSelectedItem());
                    lopHoc.setNgay_bat_dau(jdcNgayBatDau.getDate());
                    lopHoc.setNgay_ket_thuc(jdcNgayKetThuc.getDate());
                    lopHoc.setTinh_trang(jcbTinhTrang.isSelected());
                    
                    if (showDialog()) {
                        int lastId = lopHocService.createOrUpdate(lopHoc);
                        if (lastId != 0) {
                            lopHoc.setMa_lop_hoc(lastId);
                            jtfMaLopHoc.setText("#" + lastId);
                            jlbMsg.setText("Xử lý thành công!");
                            jlbMsg.setForeground(new Color(0, 200, 83));
                        } else {
                            jlbMsg.setText("Có lỗi hoặc dữ liệu không đổi!!");
                            jlbMsg.setForeground(Color.RED);
                        }
                    }
                } catch (Exception ex) {
                    jlbMsg.setText(ex.toString());
                    ex.printStackTrace();
                }
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                btnSubmit.setBackground(new Color(0, 200, 83));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btnSubmit.setBackground(new Color(153, 255, 0));
            }
        });
        
        //Sự kiện nút quản lý sinh viên
        btnViewStudent.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Kiểm tra: Phải lưu lớp học trước rồi mới thêm sinh viên được
                if (lopHoc.getMa_lop_hoc() == 0) {
                    JOptionPane.showMessageDialog(null, "Vui lòng Lưu lớp học trước khi thêm sinh viên!");
                    return;
                }
                
                // Mở màn hình Chi Tiết Lớp Học
                ChiTietLopHocJFrame frame = new ChiTietLopHocJFrame(lopHoc);
                
                if (!SessionUtil.isAdmin() && !SessionUtil.isGiaoVien()) {
                    frame.setViewMode();   //chỉ cho học viên xem danh sách học viên của lóp được chọn
                }
                
                frame.setTitle("Quản lý sinh viên - Lớp: " + lopHoc.getTen_lop());
                frame.setResizable(true);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                btnViewStudent.setBackground(new Color(0, 200, 83));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnViewStudent.setBackground(new Color(153, 255, 0));
            }     
        });
        
    }
    
    private boolean showDialog() {
        int dialogResult = JOptionPane.showConfirmDialog(null, "Bạn muốn cập nhật dữ liệu?", "Thông báo", JOptionPane.YES_NO_OPTION);
        return dialogResult == JOptionPane.YES_OPTION;
    }
}