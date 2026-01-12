package qlsv.controller;

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import qlsv.model.TaiKhoan;
import qlsv.service.TaiKhoanService;
import qlsv.service.TaiKhoanServiceImpl;
import qlsv.utility.SessionUtil;

public class DoiMatKhauController {
    private JDialog dialog;
    private JPasswordField jtfOldPass;
    private JPasswordField jtfNewPass;
    private JPasswordField jtfConfirmPass;
    private JButton btnSubmit;
    private JButton btnCancel;
    private JLabel jlbMsg;
    
    private TaiKhoanService taiKhoanService = null;

    public DoiMatKhauController(JDialog dialog, JPasswordField jtfOldPass, JPasswordField jtfNewPass, 
                                JPasswordField jtfConfirmPass, JButton btnSubmit, JButton btnCancel, JLabel jlbMsg) {
        this.dialog = dialog;
        this.jtfOldPass = jtfOldPass;
        this.jtfNewPass = jtfNewPass;
        this.jtfConfirmPass = jtfConfirmPass;
        this.btnSubmit = btnSubmit;
        this.btnCancel = btnCancel;
        this.jlbMsg = jlbMsg;
        
        this.taiKhoanService = new TaiKhoanServiceImpl();
    }

    public void setEvent() {
        btnSubmit.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    String oldPass = new String(jtfOldPass.getPassword());
                    String newPass = new String(jtfNewPass.getPassword());
                    String confirmPass = new String(jtfConfirmPass.getPassword());
                    
                    // 1. Validate sơ bộ
                    if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                        jlbMsg.setText("Vui lòng nhập đầy đủ thông tin!");
                        jlbMsg.setForeground(Color.RED);
                        return;
                    }
                    
                    // 2. Lấy tài khoản đang đăng nhập
                    TaiKhoan tkHienTai = SessionUtil.getTaiKhoanHienTai();
                    if (tkHienTai == null) {
                        jlbMsg.setText("Phiên đăng nhập hết hạn!");
                        return;
                    }

                    // 3. Kiểm tra mật khẩu cũ
                    if (!oldPass.equals(tkHienTai.getMat_khau())) {
                        jlbMsg.setText("Mật khẩu cũ không chính xác!");
                        jlbMsg.setForeground(Color.RED);
                        return;
                    }
                    
                    // 4. Kiểm tra khớp mật khẩu mới
                    if (!newPass.equals(confirmPass)) {
                        jlbMsg.setText("Mật khẩu xác nhận không khớp!");
                        jlbMsg.setForeground(Color.RED);
                        return;
                    }
                    
                    // 5. Cập nhật
                    if (taiKhoanService.changePassword(tkHienTai.getMa_tai_khoan(), newPass) > 0) {
                        jlbMsg.setText("Đổi mật khẩu thành công!");
                        jlbMsg.setForeground(new Color(0, 200, 83));
                        // Cập nhật lại session
                        tkHienTai.setMat_khau(newPass);
                        // Tắt dialog sau 1s (tùy chọn)
                    } else {
                        jlbMsg.setText("Có lỗi xảy ra!");
                    }
                    
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                btnSubmit.setBackground(new Color(0, 200, 83));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnSubmit.setBackground(new Color(153, 255, 51));
            }
        });
        
        btnCancel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dialog.dispose();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                btnCancel.setBackground(new Color(255, 0, 0));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnCancel.setBackground(new Color(153, 255, 51));
            }      
        });
    }
}