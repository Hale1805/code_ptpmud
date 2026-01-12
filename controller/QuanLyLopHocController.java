package qlsv.controller;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
import qlsv.model.HocVien;
import qlsv.model.HocVienLopHoc;
import qlsv.model.LopHoc;
import qlsv.model.TaiKhoan;
import qlsv.service.HocVienLopHocService;
import qlsv.service.HocVienLopHocServiceImpl;
import qlsv.service.HocVienService;
import qlsv.service.HocVienServiceImpl;
import qlsv.service.LopHocService;
import qlsv.service.LopHocServiceImpl;
import qlsv.utility.ClassTableModel;
import qlsv.utility.DataExport;
import qlsv.utility.SessionUtil;
import qlsv.view.LopHocJFrame;

public class QuanLyLopHocController {

    private JPanel jpnView;
    private JButton btnAdd;
    private JTextField jtfSearch;
    private JButton btnDelete; // Nút xóa
    private JButton btnExport;
    private JButton btnRegister;
    
    private LopHocService lopHocService = null;
    private ClassTableModel classTableModel = null;
    private HocVienLopHocService hvlhService = new HocVienLopHocServiceImpl();
    private HocVienService hocVienService = new HocVienServiceImpl();
    
    private final String[] listColumn = {"Mã lớp", "STT", "Tên lớp", "Khóa học", "Ngày bắt đầu", "Ngày kết thúc", "Tình trạng"};
    private TableRowSorter<TableModel> rowSorter = null;
    private JTable table;

    public QuanLyLopHocController(JPanel jpnView, JButton btnAdd, JTextField jtfSearch, JButton btnDelete, JButton btnExport, JButton btnRegister) {
        this.jpnView = jpnView;
        this.btnAdd = btnAdd;
        this.jtfSearch = jtfSearch;
        this.btnDelete = btnDelete;
        this.btnExport = btnExport;
        this.btnRegister = btnRegister;
        
        this.classTableModel = new ClassTableModel();
        this.lopHocService = new LopHocServiceImpl();
        
        if (!SessionUtil.isAdmin()) {
            this.btnDelete.setVisible(false);
        }
        if (!SessionUtil.isAdmin() && !SessionUtil.isGiaoVien()) {
            this.btnAdd.setVisible(false);
        }
    }
    
    public void setDataToTable() {
        List<LopHoc> listItem = lopHocService.getList();
        DefaultTableModel model = classTableModel.setTableLopHoc(listItem, listColumn);
        table = new JTable(model);
        
        rowSorter = new TableRowSorter<>(table.getModel());
        table.setRowSorter(rowSorter);
        
        // --- Tìm kiếm ---
        jtfSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                String text = jtfSearch.getText();
                if (text.trim().length() == 0) {
                    rowSorter.setRowFilter(null);
                } else {
                    rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                String text = jtfSearch.getText();
                if (text.trim().length() == 0) {
                    rowSorter.setRowFilter(null);
                } else {
                    rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });
        
        // --- Style bảng ---
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setPreferredSize(new Dimension(100, 50));
        table.setRowHeight(50);
        
        // Ẩn cột Mã lớp (Cột 0)
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
        
        // Format ngày tháng (Cột 4 và Cột 5)
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value instanceof Date) {
                    SimpleDateFormat sd = new SimpleDateFormat("dd/MM/yyyy");
                    value = sd.format(value);
                }
                super.setValue(value);
            }
        });
        
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value instanceof Date) {
                    SimpleDateFormat sd = new SimpleDateFormat("dd/MM/yyyy");
                    value = sd.format(value);
                }
                super.setValue(value);
            }
        });
        
        // --- Sự kiện Click Đúp (Sửa) ---
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() != -1) {
                    int selectedRowIndex = table.getSelectedRow();
                    selectedRowIndex = table.convertRowIndexToModel(selectedRowIndex);
                    
                    // Lấy lại đối tượng LopHoc từ danh sách gốc bằng index
                    // (Cách này an toàn hơn lấy từng cell vì LopHoc chứa object con)
                    LopHoc lopHoc = listItem.get(selectedRowIndex);
                    
                    LopHocJFrame frame = new LopHocJFrame(lopHoc);
                    
                    if (!SessionUtil.isAdmin() && !SessionUtil.isGiaoVien()) {
                        frame.setViewMode(); // Chế độ xem
                    }
                    
                    frame.setTitle("Thông tin đăng ký học");
                    frame.setResizable(false);
                    frame.setLocationRelativeTo(null);
                    frame.addWindowListener(new java.awt.event.WindowAdapter() {
                        @Override
                        public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                            setDataToTable();
                        }
                    });
                    frame.setVisible(true);
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane();
        scrollPane.getViewport().add(table);
        scrollPane.setPreferredSize(new Dimension(1300, 400));
        
        //Thêm Renderer căn giữa cho các cột STT, điểm số
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(javax.swing.JLabel.CENTER);
        
        //Set cho cột STT
        if (table.getColumnCount() > 0){
            table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        }
        
        //Set cho cột điểm số
        /*if (table.getColumnCount() > 0){
            table.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);
        }  */
        
        jpnView.removeAll();
        jpnView.setLayout(new CardLayout());
        jpnView.add(scrollPane);
        jpnView.validate();
        jpnView.repaint();
    }
    
    public void setEvent() {
        // Nút Thêm
        btnAdd.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                LopHocJFrame frame = new LopHocJFrame(new LopHoc());
                frame.setTitle("Đăng ký khóa học mới");
                frame.setLocationRelativeTo(null);
                frame.setResizable(false);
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
        
        // Nút Xóa
        btnDelete.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRowIndex = table.getSelectedRow();
                if (selectedRowIndex == -1) {
                    JOptionPane.showMessageDialog(null, "Vui lòng chọn lớp cần xóa!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                selectedRowIndex = table.convertRowIndexToModel(selectedRowIndex);
                int maLopHoc = (int) table.getModel().getValueAt(selectedRowIndex, 0);
                
                int confirm = JOptionPane.showConfirmDialog(null, "Bạn có chắc chắn muốn xóa bản ghi này không?", "Cảnh báo", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    int result = lopHocService.delete(maLopHoc);
                    if (result > 0) {
                        JOptionPane.showMessageDialog(null, "Đã xóa thành công!");
                        setDataToTable();
                    } else {
                        JOptionPane.showMessageDialog(null, "Xóa thất bại!");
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
        
        btnExport.addMouseListener(new MouseAdapter(){
            @Override
            public void mouseClicked(MouseEvent e) {
                //1. Lấy từ khóa đang tìm kiếm
                String searchKey = jtfSearch.getText().trim();
                // 2. Tạo tiêu đề file thông minh
            String title = "DANH SÁCH ĐĂNG KÝ LỚP HỌC"; // Mặc định
            String sheetName = "DangKy_TongHop";
            
            if (!searchKey.isEmpty()) {
                // Nếu đang lọc theo khóa Java, tiêu đề sẽ là "DANH SÁCH... (JAVA)"
                title = "DANH SÁCH LỚP HỌC - " + searchKey.toUpperCase();
                sheetName = "Lop_" + searchKey;
            }
            
            // 3. Gọi hàm xuất
            // Lưu ý: Code này sẽ lấy đúng những gì đang hiện trên bảng (đã lọc)
            DataExport.exportToExcel(table, sheetName, title);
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
        
        btnRegister.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                //Kiểm tra vai trò: phải là học viên mới được đăng ký
                if (!SessionUtil.isHocVien()) {
                    JOptionPane.showMessageDialog(null, "Chức năng này chỉ dành cho Học Viên");
                    return;
                }
                
                //Kiểm tra đã chọn lớp chưa
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(null, "Vui lòng chọn lớp học muốn đăng ký!");
                    return;
                }
                
                try {
                    //Lấy thông tin lớp học đang chọn
                    selectedRow = table.convertRowIndexToModel(selectedRow);
                    DefaultTableModel model = (DefaultTableModel) table.getModel();
                    int maLop = (int) model.getValueAt(selectedRow, 0);
                    String tenLop = model.getValueAt(selectedRow, 2).toString();
                    boolean tinhTrangLop = (boolean) model.getValueAt(selectedRow, 6);
                    
                    //Kiểm tra lớp còn mở không
                    if (!tinhTrangLop) {
                        JOptionPane.showMessageDialog(null, "Lớp học này đã kết thúc hoặc chưa mở đăng ký!");
                        return;
                    }
                    
                    //Lấy thông tin học viên hiện tại đang đăng nhập
                    TaiKhoan tkHienTai = SessionUtil.getTaiKhoanHienTai();
                    int maSv = tkHienTai.getMa_hoc_vien();
                    
                    if (maSv == 0) {
                        JOptionPane.showMessageDialog(null, "Tài khoản hiện tại của bạn chưa liên kết với hồ sơ học viên nào!");
                        return;
                    }
                    
                    //Check tình trạng học viên (nếu tình trạng = 0 thì không cho đăng ký)
                    HocVien hvCurrent = hocVienService.getHocVienById(maSv);
                    if (hvCurrent != null && !hvCurrent.isTinh_trang()) {
                        JOptionPane.showMessageDialog(null, "CẢNH BÁO: Trạng thái hồ sơ sinh viên của bạn là 'Đã nghỉ/Bảo lưu'.\n" + "Bạn không được phép đăng ký lớp học mới");
                        return;
                    }
                    
                    //Chặn đăng ký nếu như đã có trong lớp học rồi
                    if (hvlhService.isStudentInClass(maSv, maLop)) {
                        JOptionPane.showMessageDialog(null, "Bạn ĐÃ ĐĂNG KÝ lớp học này rồi! Vui lòng không đăng ký lại.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    
                    //Hỏi xác nhận
                    int confirm = JOptionPane.showConfirmDialog(null, "Bạn có chắc muốn đăng ký lớp: " + tenLop + "?", "Xác nhận đăng ký", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        //Tạo đối tượng và gọi service
                        HocVienLopHoc hvlh = new HocVienLopHoc();
                        
                        LopHoc lh = new LopHoc();
                        lh.setMa_lop_hoc(maLop);
                        hvlh.setLopHoc(lh);
                        
                        HocVien hv = new HocVien();
                        hv.setMa_hoc_vien(maSv);
                        hvlh.setHocVien(hv);
                        
                        hvlh.setNgay_dang_ky(new Date());
                        hvlh.setDiem_so(0);
                        hvlh.setTinh_trang(true);
                        
                        //Gọi service
                        if (hvlhService.addOrUpdateStudent(hvlh)) {
                            JOptionPane.showMessageDialog(null, "Đăng ký thành công lớp " + tenLop + "!");
                        } else {
                            //Nếu addOrUpdateStudent trả về false hoặc throw exception do trùng
                            JOptionPane.showMessageDialog(null, "Bạn đã đăng ký lớp học này rồi");
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Lỗi hệ thống: " + ex.getMessage());
                }
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                btnRegister.setBackground(new Color(0,200,83));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnRegister.setBackground(new Color(153,255,0));
            }
            
        });
    }
}