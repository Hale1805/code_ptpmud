package qlsv.controller;

import com.toedter.calendar.JDateChooser;
import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Date;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import qlsv.model.HocVien;
import qlsv.service.HocVienService;
import qlsv.service.HocVienServiceImpl;
import qlsv.model.TaiKhoan;
import qlsv.service.TaiKhoanService;
import qlsv.service.TaiKhoanServiceImpl;

/**
 *
 * @author MSI.PC
 */
public class HocVienController {
    private JButton btnSubmit;
    private JTextField jtfMaHocVien;
    private JTextField jtfHoTen;
    private JDateChooser jdcNgaySinh;
    private JRadioButton jrdNam;
    private JRadioButton jrdNu;
    private JTextField jtfSoDienThoai;
    private JTextArea jtaDiaChi;
    private JCheckBox jcbTinhTrang;
    private JLabel jlbMsg;
    private HocVien hocVien = null;
    private HocVienService hocVienService = null;
    private TaiKhoanService taiKhoanService = new TaiKhoanServiceImpl();

    public HocVienController(JButton btnSubmit, JTextField jtfMaHocVien, JTextField jtfHoTen, JDateChooser jdcNgaySinh, JRadioButton jrdNam, JRadioButton jrdNu, JTextField jtfSoDienThoai, JTextArea jtaDiaChi, JCheckBox jcbTinhTrang, JLabel jlbMsg) {
        this.btnSubmit = btnSubmit;
        this.jtfMaHocVien = jtfMaHocVien;
        this.jtfHoTen = jtfHoTen;
        this.jdcNgaySinh = jdcNgaySinh;
        this.jrdNam = jrdNam;
        this.jrdNu = jrdNu;
        this.jtfSoDienThoai = jtfSoDienThoai;
        this.jtaDiaChi = jtaDiaChi;
        this.jcbTinhTrang = jcbTinhTrang;
        this.jlbMsg = jlbMsg;
        this.hocVienService = new HocVienServiceImpl();
    }

    
    //Get dữ liệu từ bên xử lý sự kiện chuột, rồi format lại (set lại) để hiển thị trên JFrame, nếu không có hàm này thì các ô hiển thị trong JFrame sẽ trống không
    public void setView(HocVien hocVien){
        this.hocVien = hocVien;
        if (hocVien.getMa_hoc_vien() != 0){
            jtfMaHocVien.setText("#" + hocVien.getMa_hoc_vien());
        }else {
            jtfMaHocVien.setText("");
        }
        
        jtfHoTen.setText(hocVien.getHo_ten());
        jdcNgaySinh.setDate(hocVien.getNgay_sinh());
        if (hocVien.isGioi_tinh()){
            jrdNam.setSelected(true);
        }else{
            jrdNu.setSelected(true);
        }
        jtfSoDienThoai.setText(hocVien.getSo_dien_thoai());
        jtaDiaChi.setText(hocVien.getDia_chi());
        jcbTinhTrang.setSelected(hocVien.isTinh_trang());
        
        jtfMaHocVien.setEditable(false);
        //Set Event
        setEvent();
    }
    
    public void setEvent(){
        btnSubmit.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    if (!checkNotNull() || jdcNgaySinh.getDate() == null){
                    jlbMsg.setText("Vui lòng nhập dữ liệu bắt buộc!");
                }else {
                    hocVien.setHo_ten(jtfHoTen.getText().trim());
                    hocVien.setNgay_sinh(jdcNgaySinh.getDate());
                    hocVien.setGioi_tinh(jrdNam.isSelected());
                    hocVien.setSo_dien_thoai(jtfSoDienThoai.getText());
                    hocVien.setDia_chi(jtaDiaChi.getText());
                    hocVien.setTinh_trang(jcbTinhTrang.isSelected());
                    
                    if (showDialog()) {
                        //Kiểm tra xem đây là thêm mới hay cập nhật
                        //Nếu jtfMaHocVien đang trống hoặc ID = 0 thì là thêm mới
                        boolean isNew = jtfMaHocVien.getText().isEmpty() || hocVien.getMa_hoc_vien() == 0;
                        
                        int lastId = hocVienService.createOrUpdate(hocVien);
                        if (lastId != 0) {
                            hocVien.setMa_hoc_vien(lastId);
                            jtfMaHocVien.setText("#" + hocVien.getMa_hoc_vien());
                            jlbMsg.setText("Xử lý cập nhật dữ liệu thành công!");
                            
                            //logic tự tạo tài khoản (chỉ chạy khi thêm mới)
                            if (isNew) {
                                TaiKhoan tk = new TaiKhoan();
                                tk.setTen_dang_nhap("sv" + lastId);
                                tk.setMat_khau("123456");  //pass mặc định
                                tk.setTinh_trang(true);
                                tk.setVai_tro("HocVien");
                                tk.setMa_hoc_vien(lastId);  //Liên kết với học viên vừa tạo
                                
                                taiKhoanService.create(tk);
                                
                                JOptionPane.showMessageDialog(null, "Đã thêm học viên & Tự động cấp tài khoản: \n" + "User: sv" + lastId + "\n" + "Pass: 123456");
                            }
                        }else {
                            jlbMsg.setText("Có lỗi xảy ra, vui lòng thử lại!");
                        }
                    }
                }
                } catch (Exception ex) {
                    jlbMsg.setText(ex.toString());
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                btnSubmit.setBackground(new Color(0,200,83));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnSubmit.setBackground(new Color(153,255,0));
            }
            
        });
    }
    
    private boolean checkNotNull() {
        return jtfHoTen.getText().trim().length() != 0 && !jtfHoTen.getText().equalsIgnoreCase("");
    }
    private boolean showDialog() {
        int dialogResult = JOptionPane.showConfirmDialog(null, "Bạn muốn cập nhật dữ liệu hay không?", "Thông báo", JOptionPane.YES_NO_OPTION);
        return dialogResult == JOptionPane.YES_OPTION;
    }
}
