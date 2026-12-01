package com.ics.gui;

import com.ics.model.Product;
import com.ics.service.ProductService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

class InventoryPanel extends JPanel {
    private final ProductService service=new ProductService();
    private final JTextField search=new JTextField(24);
    private final JLabel alert=new JLabel();
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"SKU","Product","Unit price","Available","Minimum","Status"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table=new JTable(model);
    InventoryPanel(){setLayout(new BorderLayout(8,8));JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT));top.add(new JLabel("Search by product or SKU:"));top.add(search);JButton find=new JButton("Search");JButton showAll=new JButton("Show all");JButton refresh=new JButton("Refresh alerts");top.add(find);top.add(showAll);top.add(refresh);top.add(alert);add(top,BorderLayout.NORTH);add(new JScrollPane(table),BorderLayout.CENTER);find.addActionListener(e->load(search.getText()));showAll.addActionListener(e->{search.setText("");load("");});refresh.addActionListener(e->load(search.getText()));load("");}
    private void load(String query){try{List<Product> products=service.search(query);model.setRowCount(0);int low=0;for(Product p:products){boolean isLow=p.getQuantity()<=p.getMinimumStock();if(isLow)low++;model.addRow(new Object[]{p.getSku(),p.getName(),p.getUnitPrice(),p.getQuantity(),p.getMinimumStock(),isLow?"LOW STOCK":"OK"});}int totalLow=service.findLowStock().size();alert.setText(totalLow==0?"All products are above minimum stock.":"Low-stock alert: "+totalLow+" product(s)");}catch(SQLException e){GuiUtil.showError(this,e);}}
}
