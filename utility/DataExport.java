package qlsv.utility;

import java.io.File;
import java.io.FileOutputStream;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class DataExport {

    public static void exportToExcel(JTable table, String sheetName, String title) {
        // 1. Cho người dùng chọn đường dẫn lưu file
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Chọn nơi lưu file Excel");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Excel Files (*.xlsx)", "xlsx"));
        
        int userSelection = fileChooser.showSaveDialog(null);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            
            // Tự động thêm đuôi .xlsx nếu người dùng quên
            if (!fileToSave.getAbsolutePath().endsWith(".xlsx")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".xlsx");
            }

            try (Workbook workbook = new XSSFWorkbook()) { // Tạo file Excel mới
                Sheet sheet = workbook.createSheet(sheetName);
                
                //1. XỬ LÝ TIÊU ĐỀ LỚN
                //Tạo dòng đầu tiên (Row 0) để chứa Title
                Row titleRow = sheet.createRow(0);
                Cell titleCell = titleRow.createCell(0);
                titleCell.setCellValue(title); // <--- Đưa chuỗi title vào đây
                
                // Tạo Style cho Title (To, Đậm, Căn giữa)
                CellStyle titleStyle = workbook.createCellStyle();
                Font titleFont = workbook.createFont();
                titleFont.setBold(true);
                titleFont.setFontHeightInPoints((short) 16); // Cỡ chữ 16
                titleFont.setColor(org.apache.poi.ss.usermodel.IndexedColors.BLUE.getIndex()); // Màu xanh
                titleStyle.setFont(titleFont);
                titleStyle.setAlignment(HorizontalAlignment.CENTER);
                titleCell.setCellStyle(titleStyle);
                
                // Merge (Gộp) các ô của dòng đầu tiên lại thành 1 để tiêu đề nằm giữa
                // Tham số: (FirstRow, LastRow, FirstCol, LastCol)
                if (table.getColumnCount() > 0) {
                    sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, table.getColumnCount() - 1));
                }
                
                // --- 2. Tạo Tiêu đề cột (Header) ---
                Row headerRow = sheet.createRow(1);
                
                // Style cho Header (In đậm, căn giữa)
                CellStyle headerStyle = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                font.setFontHeightInPoints((short) 12);
                headerStyle.setFont(font);
                headerStyle.setAlignment(HorizontalAlignment.CENTER);

                for (int i = 0; i < table.getColumnCount(); i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(table.getColumnName(i)); // Lấy tên cột từ JTable
                    cell.setCellStyle(headerStyle);
                }

                // --- 3. Ghi dữ liệu dòng (Data) ---
                // Lưu ý: Chỉ lấy dữ liệu đang hiển thị (sau khi lọc/search)
                int startRow = 2;
                for (int i = 0; i < table.getRowCount(); i++) {
                    Row row = sheet.createRow(i + startRow);
                    for (int j = 0; j < table.getColumnCount(); j++) {
                        Object value = table.getValueAt(i, j);
                        if (value != null) {
                            row.createCell(j).setCellValue(value.toString());
                        }
                    }
                }

                // --- 4. Thêm dòng Tổng kết ở cuối ---
                int lastRow = table.getRowCount() + startRow;
                Row footerRow = sheet.createRow(lastRow);
                Cell footerCell = footerRow.createCell(0);
                footerCell.setCellValue("Tổng cộng: " + table.getRowCount() + " bản ghi");
                
                // Tự động giãn độ rộng cột cho đẹp
                for (int i = 0; i < table.getColumnCount(); i++) {
                    sheet.autoSizeColumn(i);
                }

                // --- 4. Ghi ra file ---
                FileOutputStream out = new FileOutputStream(fileToSave);
                workbook.write(out);
                out.close();
                
                JOptionPane.showMessageDialog(null, "Xuất file thành công!\n" + fileToSave.getAbsolutePath());
                
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Lỗi khi xuất file: " + ex.getMessage());
            }
        }
    }
}