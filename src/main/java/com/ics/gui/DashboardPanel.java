package com.ics.gui;

import com.ics.model.Product;
import com.ics.service.ProductService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

class DashboardPanel extends JPanel {
    private final ProductService service=new ProductService();
    private final JLabel productCount=new JLabel(), availableCount=new JLabel(), lowStock=new JLabel();
    private final JTextArea lowStockList=new JTextArea();
    DashboardPanel(){setLayout(new BorderLayout(12,12));setBorder(new EmptyBorder(24,24,24,24));JPanel summary=new JPanel(new GridLayout(1,3,12,12));summary.add(card("Products",productCount));summary.add(card("Units available",availableCount));summary.add(card("Low-stock products",lowStock));add(summary,BorderLayout.NORTH);lowStockList.setEditable(false);lowStockList.setFont(new Font(Font.MONOSPACED,Font.PLAIN,13));add(new JScrollPane(lowStockList),BorderLayout.CENTER);JButton refresh=new JButton("Refresh dashboard");refresh.addActionListener(e->refresh());add(refresh,BorderLayout.SOUTH);refresh();}
    private JPanel card(String title,JLabel value){JPanel panel=new JPanel(new BorderLayout());panel.setBorder(BorderFactory.createTitledBorder(title));value.setHorizontalAlignment(SwingConstants.CENTER);value.setFont(value.getFont().deriveFont(Font.BOLD,28f));panel.add(value);return panel;}
    private void refresh(){try{List<Product> products=service.findAll();List<Product> low=service.findLowStock();int units=products.stream().mapToInt(Product::getQuantity).sum();productCount.setText(String.valueOf(products.size()));availableCount.setText(String.valueOf(units));lowStock.setText(String.valueOf(low.size()));StringBuilder text=new StringBuilder("Low-stock alerts\n\n");if(low.isEmpty())text.append("No low-stock products.");else for(Product p:low)text.append(p.getSku()).append(" | ").append(p.getName()).append(" | available: ").append(p.getQuantity()).append(" | minimum: ").append(p.getMinimumStock()).append('\n');lowStockList.setText(text.toString());}catch(SQLException e){GuiUtil.showError(this,e);}}
}
