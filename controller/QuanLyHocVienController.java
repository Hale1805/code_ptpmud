package qlsv.controller;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;  //1
import java.util.Date;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;  //2
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import qlsv.model.HocVien;
import qlsv.service.HocVienService;
import qlsv.service.HocVienServiceImpl;
import qlsv.utility.ClassTableModel;
import qlsv.view.HocVienJFrame;
import qlsv.utility.DataExport;
import qlsv.utility.SessionUtil;

/**
 *
 * @author MSI.PC
 */
public class QuanLyHocVienController {
    private JPanel jpnView;
    private JButton btnAdd;
    private JTextField jtfSearch;
    private JButton btnDelete;
    private JButton btnExport;
    private JTable table;
    
    private HocVienService hocVienService = null;
    private ClassTableModel classTableModel = null;
    
    private final String[] listColumn = {"Mã học viên", "STT", "Tên học viên", "Ngày sinh", "Giới tính", "Số điện thoại", "Địa chỉ", "Trạng thái"};
    
    private TableRowSorter<TableModel> rowSorter = null;

    public QuanLyHocVienController(JPanel jpnView, JButton btnAdd, JTextField jtfSearch, JButton btnDelete, JButton btnExport) {
        this.jpnView = jpnView;
        this.btnAdd = btnAdd;
        this.jtfSearch = jtfSearch;
        this.btnDelete = btnDelete;
        this.btnExport = btnExport;
        this.classTableModel = new ClassTableModel();
        this.hocVienService = new HocVienServiceImpl();
        
        //thêm đoạn code phân quyền, kiểm tra nếu không phải admin
        if (!SessionUtil.isAdmin()){
            //ẩn nút xóa nếu như không phải admin
            this.btnDelete.setVisible(false);
        }
        if (!SessionUtil.isAdmin() && !SessionUtil.isGiaoVien()) {
            this.btnAdd.setVisible(false);
        }
    }
    
    public void setDataToTable(){
        List<HocVien> listItem = hocVienService.getList();
        
        DefaultTableModel model = classTableModel.setTableHocVien(listItem, listColumn);
        table = new JTable(model);      //Table này sử dụng DefaultTableModel để hiển thị, truyền tham số vào ClassTableModel là đã có được một DefaultTableModel
        
        rowSorter = new TableRowSorter<>(table.getModel());   //tạo 1 bộ lọc gắn vào table. (Dữ liệu nằm trong DefaultTableModel, vì thế cần getModel để biết được dữ liệu cần lấy đang ở đâu)
        table.setRowSorter(rowSorter);
        
        jtfSearch.getDocument().addDocumentListener(new DocumentListener() {   //Lắng nghe hành động gõ phím vào ô tìm kiếm (jtfSearch)
            @Override
            public void insertUpdate(DocumentEvent e) {
                String text = jtfSearch.getText();
                if (text.trim().length() == 0){
                    rowSorter.setRowFilter(null);    //setRowFilter là hành động áp dụng bộ lọc mà mình đưa vào (ở đây là null), nhưng ở dưới thì lại có 1 bộ lọc mình tạo ra
                }else{
                    rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));  /*RowFilter.regexFilter tạo ra 1 bộ lọc dựa trên biểu thức chính quy (biến mỗi dòng trong table thành String
                                                                                    sau đó soi xem dòng nào khớp với mẫu nhập vào thì giữ lại. ?i là không phân biệt hoa thường                                                                */  
                }
            }
            
            //Khi người dùng xóa bớt chữ (y hệt như trên)
            @Override
            public void removeUpdate(DocumentEvent e) {
                String text = jtfSearch.getText();
                if (text.trim().length() == 0){
                    rowSorter.setRowFilter(null);
                }else{
                    rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });
        
        //thiết kế
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));  //đặt font chữ cho tiêu đề cột
        table.getTableHeader().setPreferredSize(new Dimension(100, 50));  //chỉnh chiều cao của tiêu đề cột
        table.setRowHeight(50);                                           //chỉnh chiều cao của từng dòng dữ liệu
        table.validate();
        table.repaint();
        
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
        
        //Xử lý click chuột vào table
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() != -1){
                    DefaultTableModel model = (DefaultTableModel) table.getModel();
                    int selectedRowIndex = table.getSelectedRow();
                    selectedRowIndex = table.convertRowIndexToModel(selectedRowIndex);
                    
                    HocVien hocVien = new HocVien();
                    hocVien.setMa_hoc_vien((int)model.getValueAt(selectedRowIndex, 0));
                    hocVien.setHo_ten(model.getValueAt(selectedRowIndex, 2).toString());
                    hocVien.setNgay_sinh((Date) model.getValueAt(selectedRowIndex, 3));
                    hocVien.setGioi_tinh(model.getValueAt(selectedRowIndex, 4).toString().equalsIgnoreCase("Nam"));
                    hocVien.setSo_dien_thoai(model.getValueAt(selectedRowIndex, 5) != null ? model.getValueAt(selectedRowIndex, 5).toString() : null);
                    hocVien.setDia_chi(model.getValueAt(selectedRowIndex, 6) != null ? model.getValueAt(selectedRowIndex, 6).toString() : null);
                    hocVien.setTinh_trang((boolean)model.getValueAt(selectedRowIndex, 7));
                    
                    HocVienJFrame frame = new HocVienJFrame(hocVien);   //khi click chuột vào thì hiển thị HocVienJFrame
                    
                    //Thêm đoạn check quyền cho frame
                    if (!SessionUtil.isAdmin()){
                        //nếu là học viên, gọi hàm chuyển sang chế độ xem (view mode)
                        frame.setViewMode();
                    }
                    
                    frame.setLocationRelativeTo(null);
                    frame.setResizable(false);
                    frame.setTitle("Thông tin học viên");
                    frame.addWindowListener(new java.awt.event.WindowAdapter() {
                        @Override
                        public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                        // Đóng xong thì load lại dữ liệu cho bảng
                        setDataToTable();
                        }
                        });
                    frame.setVisible(true);
                }
            }
            
        });
        
        // Hàm giúp hiển thị Date đẹp hơn
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value instanceof Date) {
                    SimpleDateFormat sd = new SimpleDateFormat("dd/MM/yyyy");
                    value = sd.format(value);
        }
            super.setValue(value);
    }
        });
        
        JScrollPane scrollPane = new JScrollPane();                      //Nếu danh sách dài quâ thì sẽ có thanh cuộn dọc hiện ra
        scrollPane.getViewport().add(table);
        scrollPane.setPreferredSize(new Dimension(1300, 400));           //rộng 1300 cao 400
        
        //Thêm Renderer căn giữa cho các cột STT, điểm số
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(javax.swing.JLabel.CENTER);
        
        //Set cho cột STT
        if (table.getColumnCount() > 0){
            table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        }

        
        jpnView.removeAll();
        jpnView.setLayout(new CardLayout());
        jpnView.add(scrollPane);
        jpnView.validate();
        jpnView.repaint();
    }
    
    public void setEvent(){
        btnAdd.addMouseListener(new MouseAdapter() {     //khi bấm vào nút thêm
             @Override
            public void mouseClicked(MouseEvent e) {
                HocVienJFrame frame = new HocVienJFrame(new HocVien());
                frame.setTitle("Thông tin học viên");
                frame.setLocationRelativeTo(null);
                frame.setResizable(false);
                
                frame.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent e) {
                        setDataToTable();
                    }
                   
                });
                frame.setVisible(true);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                btnAdd.setBackground(new Color(0,200,83));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnAdd.setBackground(new Color(153,255,0));
            }
        });

        // Code nút Xóa
        btnDelete.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
            // 1. Kiểm tra xem có dòng nào được chọn không?
                int selectedRowIndex = table.getSelectedRow();
                if (selectedRowIndex == -1) {
                    JOptionPane.showMessageDialog(null, "Vui lòng chọn học viên cần xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                    return; // Dừng lại, không làm gì nữa
            }
        
            // 2. Lấy ID của học viên (Cần convertRowIndexToModel vì có thể đang lọc/sắp xếp)
                selectedRowIndex = table.convertRowIndexToModel(selectedRowIndex);
            // Cột 0 là cột chứa ID (đang bị ẩn)
                int maHocVien = (int) table.getModel().getValueAt(selectedRowIndex, 0);
                String tenHocVien = table.getModel().getValueAt(selectedRowIndex, 2).toString();

            // 3. Hỏi xác nhận (QUAN TRỌNG: Xóa là phải hỏi)
                int confirm = JOptionPane.showConfirmDialog(null, 
                    "Bạn có chắc chắn muốn xóa học viên: " + tenHocVien + " không?",
                    "Cảnh báo",
                    JOptionPane.YES_NO_OPTION);

            // 4. Nếu chọn YES thì xóa
                if (confirm == JOptionPane.YES_OPTION) {
                int result = hocVienService.delete(maHocVien);
                if (result > 0) {
                    JOptionPane.showMessageDialog(null, "Đã xóa thành công!");
                
            // 5. UPDATE TABLE
                setDataToTable(); 
                } else {
                    JOptionPane.showMessageDialog(null, "Xóa thất bại, vui lòng thử lại.");
            }
        }
    }
    
            // Thêm hiệu ứng đổi màu nút khi di chuột nếu thích
             @Override
                public void mouseEntered(MouseEvent e) {
                btnDelete.setBackground(new Color(255, 0, 0)); // Màu đỏ cảnh báo
                btnDelete.setForeground(Color.WHITE);
            }
            @Override
                public void mouseExited(MouseEvent e) {
                btnDelete.setBackground(new Color(153, 255, 0)); // Màu mặc định
                btnDelete.setForeground(Color.BLACK);
            }
        });
        
        btnExport.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                //Tạo tên tiêu đề file dựa trên từ khóa tìm kiếm
                String textSearch = jtfSearch.getText();
                String title = "Danh sách học viên";
                if (textSearch != null && !textSearch.trim().isEmpty()){
                    title += " (Kết quả lọc: " + textSearch + ")";
                }
                //gọi hàm xuất Excel
                //Tham số: (Bảng dữ liệu, Tên Sheet, Tiêu đề to trong file)
                DataExport.exportToExcel(table, "HocVien", title);
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                btnExport.setBackground(new Color(0,200,83));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnExport.setBackground(new Color(153,255,0));
            }
        });
    }
}
