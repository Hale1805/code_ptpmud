package qlsv.controller;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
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
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import qlsv.model.KhoaHoc;
import qlsv.service.KhoaHocService;
import qlsv.service.KhoaHocServiceImpl;
import qlsv.utility.ClassTableModel;
import qlsv.utility.DataExport;
import qlsv.view.KhoaHocJFrame;
import qlsv.utility.SessionUtil;

/**
 *
 * @author MSI.PC
 */
public class QuanLyKhoaHocController {
    private JPanel jpnView;
    private JButton btnAdd;
    private JTextField jtfSearch;
    private JButton btnDelete;
    private JButton btnExport;
    
    private KhoaHocService khoaHocService = null;
    private ClassTableModel classTableModel = null;
    
    private final String[] listColumn = {"Mã khóa học", "STT", "Tên khóa học", "Mô tả", "Trạng thái"};
    
    private TableRowSorter<TableModel> rowSorter = null;
    private JTable table;

    public QuanLyKhoaHocController(JPanel jpnView, JButton btnAdd, JTextField jtfSearch, JButton btnDelete, JButton btnExport) {
        this.jpnView = jpnView;
        this.btnAdd = btnAdd;
        this.jtfSearch = jtfSearch;
        this.btnDelete = btnDelete;
        this.btnExport = btnExport;
        this.classTableModel = new ClassTableModel();
        this.khoaHocService = new KhoaHocServiceImpl();
        
        if (!SessionUtil.isAdmin()){
            this.btnDelete.setVisible(false);
        }
        if (!SessionUtil.isAdmin() && !SessionUtil.isGiaoVien()) {
            this.btnAdd.setVisible(false);
        }
    }
    
    public void setDataToTable(){
        List<KhoaHoc> listItem = khoaHocService.getList();
        
        //Gọi setTableKhoaHoc bên ClassTableModel
        DefaultTableModel model = classTableModel.setTableKhoaHoc(listItem, listColumn);
        table = new JTable(model);
        
        rowSorter = new TableRowSorter<>(table.getModel());
        table.setRowSorter(rowSorter);
        
        //Xử lý tìm kiếm
        jtfSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                String text = jtfSearch.getText();
                if (text.trim().length() == 0){
                    rowSorter.setRowFilter(null);
                }else{
                    rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
            
            //Khi người dùng xóa bớt chữ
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
        
        //Định dạng bảng
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setPreferredSize(new Dimension(100, 50));
        table.setRowHeight(50);
        //table.validate();
        //table.repaint();
        
        //Ẩn cột Mã khóa học (cột 0)
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
        
        
        //Xử lý cick đúp chuột vào bảng để sửa
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if(e.getClickCount() ==2 && table.getSelectedRow() != -1){
                    DefaultTableModel model = (DefaultTableModel) table.getModel();
                    int selectedRowIndex = table.getSelectedRow();
                    selectedRowIndex = table.convertRowIndexToModel(selectedRowIndex);
                    
                    //Lấy dữ liệu từ bảng đắp vào đối tượng KhoaHoc
                    KhoaHoc khoaHoc = new KhoaHoc();
                    khoaHoc.setMa_khoa_hoc((int) model.getValueAt(selectedRowIndex, 0));
                    khoaHoc.setTen_khoa_hoc(model.getValueAt(selectedRowIndex, 2).toString());
                    
                    //Cột mô tả có thể null, cần check
                    khoaHoc.setMo_ta(model.getValueAt(selectedRowIndex, 3) != null ? model.getValueAt(selectedRowIndex, 3).toString() : "");
                    
                    khoaHoc.setTinh_trang((boolean) model.getValueAt(selectedRowIndex, 4));
                    
                    //Mở JFrame sửa
                    KhoaHocJFrame frame = new KhoaHocJFrame(khoaHoc);
                    
                    if (!SessionUtil.isAdmin() && !SessionUtil.isGiaoVien()) {
                        frame.setViewMode(); // Chuyển sang chế độ xem
                    }
                    
                    frame.setTitle("Thông tin khóa học");
                    frame.setResizable(false);
                    frame.setLocationRelativeTo(null);
                    
                    //auto refresh khi đóng
                    frame.addWindowListener(new java.awt.event.WindowAdapter() {
                        @Override
                        public void windowClosed(WindowEvent e) {
                            setDataToTable();
                        }
                    });
                    frame.setVisible(true);
                }
            }
            
        });
        
        //Add bảng vào panel
        JScrollPane scrollPane = new JScrollPane();
        scrollPane.getViewport().add(table);
        scrollPane.setPreferredSize(new Dimension(1300, 400));
        
        //Thêm Renderer căn giữa cho cột STT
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
    
    public void setEvent() {
        btnAdd.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                KhoaHocJFrame frame = new KhoaHocJFrame(new KhoaHoc());
                frame.setTitle("Thông tin khóa học");
                frame.setLocationRelativeTo(null);
                frame.setResizable(false);
                
                // Auto-refresh khi đóng
                frame.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                        setDataToTable();
                    }
                });
                
                frame.setVisible(true);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                btnAdd.setBackground(new Color(0, 200, 83));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnAdd.setBackground(new Color(153, 255, 0));
            }
        });
        
        //Code nút xóa
        btnDelete.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRowIndex = table.getSelectedRow();
                if (selectedRowIndex == -1) {
                    JOptionPane.showMessageDialog(null, "Vui lòng chọn khóa học cần xóa!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                //Convert index để lấy đúng ID kể cả khi đang lọc/search
                selectedRowIndex = table.convertRowIndexToModel(selectedRowIndex);
                int maKhoaHoc = (int) table.getModel().getValueAt(selectedRowIndex, 0);
                String tenKhoaHoc = table.getModel().getValueAt(selectedRowIndex, 2).toString();
                
                int confirm = JOptionPane.showConfirmDialog(null, 
                        "Bạn có chắc chắn muốn xóa khóa học: " + tenKhoaHoc + " không?",
                        "Cảnh báo", JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    int result = khoaHocService.delete(maKhoaHoc);
                    if (result > 0) {
                        JOptionPane.showMessageDialog(null, "Đã xóa thành công!");
                        setDataToTable(); // Load lại bảng
                    } else {
                        JOptionPane.showMessageDialog(null, "Xóa thất bại, vui lòng thử lại.");
                    }
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                btnDelete.setBackground(new Color(255, 0, 0));
                btnDelete.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnDelete.setBackground(new Color(153, 255, 0));
                btnDelete.setForeground(Color.BLACK);
            }      
        });
        
        btnExport.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                //Tạo tên tiêu đề file dựa trên từ khóa tìm kiếm
                String textSearch = jtfSearch.getText();
                String title = "Danh sách khóa học";
                if (textSearch != null && !textSearch.trim().isEmpty()){
                    title += " (Kết quả lọc: " + textSearch + ")";
                }
                //gọi hàm xuất Excel
                //Tham số: (Bảng dữ liệu, Tên Sheet, Tiêu đề to trong file)
                DataExport.exportToExcel(table, "KhoaHoc", title);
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
