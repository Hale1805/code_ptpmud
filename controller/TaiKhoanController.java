package qlsv.controller;

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import qlsv.model.TaiKhoan;
import qlsv.service.TaiKhoanService;
import qlsv.service.TaiKhoanServiceImpl;
import qlsv.view.MainJFrame;
import qlsv.utility.SessionUtil;

/**
 *
 * @author MSI.PC
 */
public class TaiKhoanController {
    
    private JDialog dialog;
    private JButton btnSubmit;
    private JTextField jtfTenDangNhap;
    private JPasswordField jtfMatKhau;
    private JLabel jlbMsg;
    
     private TaiKhoanService taiKhoanService = null;

    public TaiKhoanController(JDialog dialog, JButton btnSubmit, JTextField jtfTenDangNhap, JPasswordField jtfMatKhau, JLabel jlbMsg) {
        this.dialog = dialog;
        this.btnSubmit = btnSubmit;
        this.jtfTenDangNhap = jtfTenDangNhap;
        this.jtfMatKhau = jtfMatKhau;
        this.jlbMsg = jlbMsg;
        
        taiKhoanService = new TaiKhoanServiceImpl();
    }
     
     public void setEvent(){
         btnSubmit.addMouseListener(new MouseAdapter() {
             @Override
             public void mouseClicked(MouseEvent e) {
                 try {
                     if (!checkNotNull() || jtfMatKhau.getText().length() == 0){
                         jlbMsg.setText("Vui lòng nhập dữ liệu bắt buộc!");
                     }else{
                         TaiKhoan taiKhoan = taiKhoanService.login(jtfTenDangNhap.getText(), jtfMatKhau.getText());
                         if (taiKhoan == null){
                             jlbMsg.setText("Tên đăng nhập hoặc mật khẩu không đúng!");
                         }else{
                             if (!taiKhoan.isTinh_trang()){
                                 jlbMsg.setText("Tài khoản của bạn đang bị tạm khóa!");
                             }else{
                                 SessionUtil.setTaiKhoanHienTai(taiKhoan);
                                 dialog.dispose();
                                 MainJFrame frame = new MainJFrame();
                                 frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
                                 frame.setVisible(true);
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
                 btnSubmit.setBackground(new Color(76, 175, 80));
             }
         });
     }
     
     private boolean checkNotNull() {
        return jtfTenDangNhap.getText().trim().length() != 0 && !jtfTenDangNhap.getText().equalsIgnoreCase("");
    }
}
