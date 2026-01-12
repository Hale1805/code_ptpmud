/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package qlsv.controller;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import qlsv.bean.DanhMucBean;
import qlsv.view.HocVienJPanel;
import qlsv.view.KhoaHocJPanel;
import qlsv.view.LopHocJPanel;
import qlsv.view.ThongKeJPanel;
import qlsv.view.TrangChuJPanel;

/**
 *
 * @author MSI.PC
 */
public class ChuyenManHinh {
    private JPanel root;
    private String kindSelected = "";
    
    private Color colorDefault = new Color(44, 62, 80);  // Màu nền chìm (Xanh đen)
    private Color colorSelected = new Color(41, 128, 185); // Màu khi chọn (Xanh dương sáng)
    
    List<DanhMucBean> listItem = null;
    public ChuyenManHinh(JPanel jpnRoot) {   //gán cho jpnView ở MainFrame thì root ở đây = jpnView
        this.root = jpnRoot;
    }
    
    public void setView(JPanel jpnItem, JLabel jlbItem){      //khởi động mặc định, mở lên là ngay từ đầu đã ở mục TrangChu
        kindSelected = "TrangChu";    /*giữ trạng thái ban đầu, báo cho hệ thống biết đang ở nút Trang Chủ, tránh bị lỗi khi mouseExited hoạt động. Không cần quan tâm TrangChu là gì
                                        nó chỉ có nhiệm vụ giữ chô "à, tôi đang ở 1 cái kind là TrangChu" */
        
        jpnItem.setBackground(colorSelected);         //tô màu cho cả jpanel và jlabel cho mục TrangChu
        jlbItem.setBackground(colorSelected);
        
        root.removeAll();                       //gỡ tất cả những gì đang có xuống
        root.setLayout(new BorderLayout());     //khi dán panel vào thì nó sẽ giãn 100% chiều ngang và chiều dọc
        root.add(new TrangChuJPanel());         //dán Panel Trang Chủ vào để hiển thị
        root.validate();                        //đo đạc lại kích thước của root, rồi ép node con có chiều dài rộng khí với root
        root.repaint();                         //giống như kiểu reload trang web, ép hiển thị luôn lên để xem
    }
    
    public void setEvent(List<DanhMucBean> listItem){
        this.listItem = listItem;
        for (DanhMucBean item : listItem) {
            item.getJlb().addMouseListener(new LabelEvent(item.getKind(), item.getJpn(), item.getJlb()));
        }
    }
    
    class LabelEvent implements MouseListener{         /*Thêm một inner class để "an chung" tài nguyên với class cha
                                                         biến root nó sử dụng thuộc về lớp cha và lại đang để private cùng với phương thức setBackground cũng thuộc về class cha
                                                         nên là nếu class LabelEvent nằm trong ChuyenManHinh thì nó có thể nhìn thấy và sử dụng trực tiếp chúng*/
        
        private JPanel node;
        private String kind;
        
        private JPanel jpnItem;
        private JLabel jlbItem;

        public LabelEvent(String kind, JPanel jpnItem, JLabel jlbItem) {
            this.kind = kind;
            this.jpnItem = jpnItem;
            this.jlbItem = jlbItem;
        }
        
        
        @Override
        public void mouseClicked(MouseEvent e) {     //một lần nhấp chuột hoàn thiện
            switch (kind) {
                case "TrangChu":
                    node = new TrangChuJPanel();
                    break;
                case "HocVien":
                    node = new HocVienJPanel();
                    break;
                case "KhoaHoc":
                    node = new KhoaHocJPanel();
                    break;
                case "LopHoc":
                    node = new LopHocJPanel();
                    break;
                case "ThongKe":
                    node = new ThongKeJPanel();
                    break;
                default:
                    node = new TrangChuJPanel();

            }
            
            root.removeAll();
            root.setLayout(new BorderLayout());
            root.add(node);   //nếu check đúng kind, thì add node (Jpanel) vào
            root.validate();
            root.repaint();
            setChangeBackground(kind);
        }

        @Override
        public void mousePressed(MouseEvent e) {   //Nhấn vào nhưng chưa thả ra (nhấn giữ)
            kindSelected = kind;
            jpnItem.setBackground(colorSelected);
            jlbItem.setBackground(colorSelected);
            
        }

        @Override
        public void mouseReleased(MouseEvent e) {
          
        }

        @Override
        public void mouseEntered(MouseEvent e) {   //Di chuột qua (không nhấn gì). Cho màu sáng hơn một chút
            jpnItem.setBackground(new Color(52, 73, 94));
            jlbItem.setBackground(new Color(52, 73, 94));
        }

        @Override
        public void mouseExited(MouseEvent e) {
            if (!kindSelected.equalsIgnoreCase(kind)){
                jpnItem.setBackground(colorDefault);
                jlbItem.setBackground(colorDefault);
            }else {
                jpnItem.setBackground(colorSelected);
            }
        }
        
    }
    
    private void setChangeBackground(String kind){
        for(DanhMucBean item : listItem){
            if(item.getKind().equalsIgnoreCase(kind)){
                item.getJpn().setBackground(colorSelected);
                item.getJlb().setBackground(colorSelected);
            }else{
                item.getJpn().setBackground(colorDefault);
                item.getJlb().setBackground(colorDefault);
            }
        }
    }
}
