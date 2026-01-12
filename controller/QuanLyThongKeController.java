/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package qlsv.controller;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JPanel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import qlsv.bean.KhoaHocBean;
import qlsv.service.ThongKeService;
import qlsv.service.ThongKeServiceImpl;

/**
 *
 * @author MSI.PC
 */
public class QuanLyThongKeController {
    
    private ThongKeService thongKeService = null;
    
    public QuanLyThongKeController() {
        this.thongKeService = new ThongKeServiceImpl();
    }
    
    public void setDataToChart1(JPanel jpnItem){
        List<KhoaHocBean> listItem = thongKeService.getListByKhoaHoc();
        
        DefaultPieDataset dataset = new DefaultPieDataset();
        if (listItem != null){
            for (KhoaHocBean item : listItem) {
                dataset.setValue(item.getTen_khoa_hoc(), item.getSo_luong_hoc_vien());
            }
        }
        
        JFreeChart chart = ChartFactory.createPieChart("TỶ LỆ HỌC VIÊN THEO KHÓA HỌC", dataset, true, true, false);
        
        // --- Style cho đẹp ---
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.white); // Nền trắng cho sang
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(jpnItem.getWidth(), 320));
        
        jpnItem.removeAll();
        jpnItem.setLayout(new CardLayout());
        jpnItem.add(chartPanel);
        jpnItem.validate();
        jpnItem.repaint();
    }
    
    public void setDataToChart2 (JPanel jpnItem){
        List<KhoaHocBean> listItem = thongKeService.getListByKhoaHoc();

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        if (listItem != null) {
            for (KhoaHocBean item : listItem) {
                dataset.addValue(item.getSo_luong_hoc_vien(), "Học viên", item.getTen_khoa_hoc());
            }
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "SỐ LƯỢNG HỌC VIÊN ĐĂNG KÝ", // Tiêu đề
                "Khóa học", "Số lượng",      // Trục X, Trục Y
                dataset, PlotOrientation.VERTICAL, false, true, false);

        // --- Style cho đẹp ---
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.white); // Nền trắng
        plot.setRangeGridlinePaint(Color.gray); // Đường kẻ ngang màu xám nhạt
        
        // Chỉnh màu cột
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(51, 153, 0)); // Màu xanh lá cây giống logo
        renderer.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter()); // Bỏ hiệu ứng bóng cũ kỹ

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(jpnItem.getWidth(), 320));
        
        jpnItem.removeAll();
        jpnItem.setLayout(new CardLayout());
        jpnItem.add(chartPanel);
        jpnItem.validate();
        jpnItem.repaint();
}
}