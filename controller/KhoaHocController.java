package qlsv.controller;

import com.toedter.calendar.JDateChooser;
import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import qlsv.model.KhoaHoc;
import qlsv.service.KhoaHocService;
import qlsv.service.KhoaHocServiceImpl;
import java.util.Date;

/**
 *
 * @author MSI.PC
 */
public class KhoaHocController {
    private JButton btnSubmit;
    private JTextField jtfMaKhoaHoc;
    private JTextField jtfTenKhoaHoc;
    private JTextArea jtaMoTa;
    private JCheckBox jcbTinhTrang;
    private JLabel jlbMsg;
    
    private KhoaHoc khoaHoc = null;
    private KhoaHocService khoaHocService = null;

    public KhoaHocController(JButton btnSubmit, JTextField jtfMaKhoaHoc, JTextField jtfTenKhoaHoc, JTextArea jtaMoTa, JCheckBox jcbTinhTrang, JLabel jlbMsg) {
        this.btnSubmit = btnSubmit;
        this.jtfMaKhoaHoc = jtfMaKhoaHoc;
        this.jtfTenKhoaHoc = jtfTenKhoaHoc;
        this.jtaMoTa = jtaMoTa;
        this.jcbTinhTrang = jcbTinhTrang;
        this.jlbMsg = jlbMsg;
        
        this.khoaHocService = new KhoaHocServiceImpl();
    }
    
    public void setView(KhoaHoc khoaHoc) {
        this.khoaHoc = khoaHoc;
        
        // Hiển thị dữ liệu lên form
        // Nếu là thêm mới (ID=0) thì hiển thị trống hoặc mặc định
        if(khoaHoc.getMa_khoa_hoc() != 0) {
             jtfMaKhoaHoc.setText("#" + khoaHoc.getMa_khoa_hoc());
             jtfTenKhoaHoc.setText(khoaHoc.getTen_khoa_hoc());
             jtaMoTa.setText(khoaHoc.getMo_ta());
             jcbTinhTrang.setSelected(khoaHoc.isTinh_trang());
        } else {
             jtfMaKhoaHoc.setText("");
             jtfTenKhoaHoc.setText("");
             jtaMoTa.setText("");
        }
       
        
        // Khóa ô mã khóa học để người dùng không sửa lung tung
        jtfMaKhoaHoc.setEditable(false);
        
        setEvent();
    }
    
    public void setEvent() {
        btnSubmit.addMouseListener(new MouseAdapter(){
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    // 1. Kiểm tra dữ liệu đầu vào
                    if (jtfTenKhoaHoc.getText().trim().length() == 0) {
                        jlbMsg.setText("Vui lòng nhập tên khóa học!");
                        return;
                    }
                    
                    // 2. Set dữ liệu vào đối tượng model
                    khoaHoc.setTen_khoa_hoc(jtfTenKhoaHoc.getText().trim());
                    khoaHoc.setMo_ta(jtaMoTa.getText());
                    khoaHoc.setTinh_trang(jcbTinhTrang.isSelected());
                    
                    // 4. Lưu dữ liệu
                    if (showDialog()) {
                        int lastId = khoaHocService.createOrUpdate(khoaHoc);
                        if (lastId != 0) {
                            khoaHoc.setMa_khoa_hoc(lastId);
                            jtfMaKhoaHoc.setText("#" + khoaHoc.getMa_khoa_hoc());
                            jlbMsg.setText("Xử lý cập nhật dữ liệu thành công!");
                        } else {
                            // Trường hợp Update trả về 0 vẫn có thể là thành công (nếu data không đổi)
                            // Nhưng nếu Insert trả về 0 là lỗi
                            jlbMsg.setText("Dữ liệu đã được ghi nhận!"); 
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
    }
    
    private boolean showDialog() {
        int dialogResult = JOptionPane.showConfirmDialog(null, 
                "Bạn muốn cập nhật dữ liệu hay không?", 
                "Thông báo", 
                JOptionPane.YES_NO_OPTION);
        return dialogResult == JOptionPane.YES_OPTION;
    }
}
