package com.ics.gui;

import com.ics.dao.StockTransactionDao;
import com.ics.model.Product;
import com.ics.model.StockTransaction;
import com.ics.service.ProductService;
import com.ics.service.StockService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class StockPanel extends JPanel {
    private final ProductService productService = new ProductService();
    private final StockService stockService = new StockService();
    private final StockTransactionDao transactionDao = new StockTransactionDao();
    private final JComboBox<ProductChoice> product = new JComboBox<>();
    private final JComboBox<StockTransaction.TransactionType> type = new JComboBox<>(StockTransaction.TransactionType.values());
    private final JTextField quantity = new JTextField(); private final JTextArea notes = new JTextArea(3, 20);
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Date", "Product", "Type", "Quantity", "Notes"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table=new JTable(model); private final Map<Integer,String> productNames=new HashMap<>();
    StockPanel(){setLayout(new BorderLayout(8,8));add(createForm(),BorderLayout.WEST);add(new JScrollPane(table),BorderLayout.CENTER);refresh();}
    private JPanel createForm(){JPanel panel=GuiUtil.formPanel();panel.setPreferredSize(new Dimension(340,0));GridBagConstraints c=new GridBagConstraints();c.insets=new Insets(4,4,4,4);c.anchor=GridBagConstraints.NORTHWEST;GuiUtil.addField(panel,c,0,"Product",product);GuiUtil.addField(panel,c,1,"Transaction",type);GuiUtil.addField(panel,c,2,"Quantity",quantity);GuiUtil.addField(panel,c,3,"Notes",new JScrollPane(notes));JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT));JButton record=new JButton("Record transaction"),refresh=new JButton("Refresh");buttons.add(record);buttons.add(refresh);c.gridx=0;c.gridy=4;c.gridwidth=2;panel.add(buttons,c);record.addActionListener(e->record());refresh.addActionListener(e->refresh());return panel;}
    private void record(){try{ProductChoice selection=(ProductChoice)product.getSelectedItem();if(selection==null)throw new IllegalArgumentException("Add a product before recording stock.");int amount=Integer.parseInt(quantity.getText().trim());stockService.record(selection.id,(StockTransaction.TransactionType)type.getSelectedItem(),amount,notes.getText().trim());GuiUtil.showInfo(this,"Stock transaction recorded.");quantity.setText("");notes.setText("");refresh();}catch(NumberFormatException e){GuiUtil.showError(this,new IllegalArgumentException("Quantity must be a whole number."));}catch(Exception e){GuiUtil.showError(this,e);}}
    private void refresh(){try{List<Product> products=productService.findAll();product.removeAllItems();productNames.clear();for(Product p:products){product.addItem(new ProductChoice(p.getId(),p.getSku()+" - "+p.getName()+" (available: "+p.getQuantity()+")"));productNames.put(p.getId(),p.getName());}model.setRowCount(0);for(StockTransaction t:transactionDao.findAll())model.addRow(new Object[]{t.getTransactionDate(),productNames.getOrDefault(t.getProductId(),"Deleted product #"+t.getProductId()),t.getTransactionType(),t.getQuantity(),t.getNotes()});}catch(SQLException e){GuiUtil.showError(this,e);}}
    private static class ProductChoice{private final int id;private final String label;ProductChoice(int id,String label){this.id=id;this.label=label;}public String toString(){return label;}}
}
