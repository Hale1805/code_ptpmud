package qlsv.controller;

import com.toedter.calendar.JDateChooser;
import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import qlsv.model.HocVien;
import qlsv.model.TaiKhoan;
import qlsv.service.HocVienService;
import qlsv.service.HocVienServiceImpl;
import qlsv.utility.SessionUtil;

/**
 *
 * @author MSI.PC
 */
public class ThongTinCaNhanController {
    //Chỉ khai báo những gì có trên màn hình (thongtincanhan jdialog)
    private JDialog dialog;
    private JTextField jtfHoTen;
    private JTextField jtfSoDienThoai;
    private JDateChooser jdcNgaySinh;
    private JRadioButton jrdNam;
    private JRadioButton jrdNu;
    private JTextArea jtaDiaChi;
    private JButton btnSubmit;
    private JLabel jlbMsg;
    
    private HocVienService hocVienService = null;
    
    //biến quan trọng, nó lưu ID và Tình trạng ngầm bên dưới
    private HocVien hocVienHienTai = null;
    
    public ThongTinCaNhanController(JDialog dialog, JTextField jtfHoTen, JTextField jtfSoDienThoai, 
                                    JDateChooser jdcNgaySinh, JRadioButton jrdNam, JRadioButton jrdNu, 
                                    JTextArea jtaDiaChi, JButton btnSubmit, JLabel jlbMsg) {
        this.dialog = dialog;
        this.jtfHoTen = jtfHoTen;
        this.jtfSoDienThoai = jtfSoDienThoai;
        this.jdcNgaySinh = jdcNgaySinh;
        this.jrdNam = jrdNam;
        this.jrdNu = jrdNu;
        this.jtaDiaChi = jtaDiaChi;
        this.btnSubmit = btnSubmit;
        this.jlbMsg = jlbMsg;
        
        this.hocVienService = new HocVienServiceImpl();
    }
    
    public void setView() {
        TaiKhoan tk = SessionUtil.getTaiKhoanHienTai();
        int maSv = tk.getMa_hoc_vien();
        
        if (maSv == 0) {
            jlbMsg.setText("Tài khoản lỗi: Chưa liên kết hồ sơ học viên!");
            btnSubmit.setEnabled(false);
            return;
        }
        
        //Load từ DB lên bộ nhớ
        hocVienHienTai = hocVienService.getHocVienById(maSv);
        
        if (hocVienHienTai != null) {
            //Chỉ hiển thị những gì cho phép sửa
            jtfHoTen.setText(hocVienHienTai.getHo_ten());
            jtfSoDienThoai.setText(hocVienHienTai.getSo_dien_thoai());
            jdcNgaySinh.setDate(hocVienHienTai.getNgay_sinh());
            if (hocVienHienTai.isGioi_tinh()) {
                jrdNam.setSelected(true);
            } else {
                jrdNu.setSelected(true);
            }
            jtaDiaChi.setText(hocVienHienTai.getDia_chi());
        }
        
        setEvent();
    }
    
    public void setEvent() {
        btnSubmit.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    if (jtfHoTen.getText().trim().length() == 0 || jdcNgaySinh.getDate() == null) {
                        jlbMsg.setText("Vui lòng nhập dữ liệu bắt buộc!");
                        jlbMsg.setForeground(Color.RED);
                        return;
                    }
                    
                    //Cập nhật dữ liệu mới
                    //Lưu ý: mã sv và tình trạng vẫn nằm im trong biến hocVienHienTai, không bị mất di
                    hocVienHienTai.setHo_ten(jtfHoTen.getText());
                    hocVienHienTai.setSo_dien_thoai(jtfSoDienThoai.getText());
                    hocVienHienTai.setNgay_sinh(jdcNgaySinh.getDate());
                    hocVienHienTai.setGioi_tinh(jrdNam.isSelected());
                    hocVienHienTai.setDia_chi(jtaDiaChi.getText());
                    
                    //Gọi service update (sẽ update theo ID đang nằm trong hocVienHienTai
                    int result = hocVienService.createOrUpdate(hocVienHienTai);
                    
                    if (result != 0) {
                        JOptionPane.showMessageDialog(dialog, "Cập nhật hồ sơ thành công!");
                        dialog.dispose();
                    } else {
                        jlbMsg.setText("Có lỗi xảy ra!");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    jlbMsg.setText("Lỗi: " + ex.toString());
                }
            }
            
        });
    }
}
