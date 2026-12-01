package com.ics.gui;

import com.ics.model.Category;
import com.ics.model.Product;
import com.ics.model.Supplier;
import com.ics.service.CategoryService;
import com.ics.service.ProductService;
import com.ics.service.SupplierService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

class ProductPanel extends JPanel {
    private final ProductService productService = new ProductService();
    private final CategoryService categoryService = new CategoryService();
    private final SupplierService supplierService = new SupplierService();
    private final JTextField sku = new JTextField(), name = new JTextField(), price = new JTextField("0"), quantity = new JTextField("0"), minimumStock = new JTextField("0");
    private final JComboBox<Choice> category = new JComboBox<>(), supplier = new JComboBox<>();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "SKU", "Name", "Category ID", "Supplier ID", "Price", "Available", "Minimum"}, 0) { public boolean isCellEditable(int r, int c) { return false; } };
    private final JTable table = new JTable(model); private int selectedId;

    ProductPanel() { setLayout(new BorderLayout(8,8)); add(createForm(), BorderLayout.WEST); add(new JScrollPane(table), BorderLayout.CENTER); table.getSelectionModel().addListSelectionListener(e -> loadSelected()); refreshAll(); }
    private JPanel createForm() {
        JPanel panel=GuiUtil.formPanel();panel.setPreferredSize(new Dimension(335,0));GridBagConstraints c=new GridBagConstraints();c.insets=new Insets(4,4,4,4);c.anchor=GridBagConstraints.NORTHWEST;
        GuiUtil.addField(panel,c,0,"SKU",sku); GuiUtil.addField(panel,c,1,"Name",name); GuiUtil.addField(panel,c,2,"Category",category); GuiUtil.addField(panel,c,3,"Supplier",supplier); GuiUtil.addField(panel,c,4,"Unit price",price); GuiUtil.addField(panel,c,5,"Initial stock",quantity); GuiUtil.addField(panel,c,6,"Minimum stock",minimumStock);
        JLabel note=new JLabel("Use Stock In / Out after product creation."); note.setFont(note.getFont().deriveFont(Font.ITALIC, 11f)); c.gridx=0;c.gridy=7;c.gridwidth=2;panel.add(note,c);
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT));JButton add=new JButton("Add"),update=new JButton("Update"),delete=new JButton("Delete"),clear=new JButton("Clear"),refresh=new JButton("Refresh lists");buttons.add(add);buttons.add(update);buttons.add(delete);buttons.add(clear);c.gridy=8;panel.add(buttons,c);c.gridy=9;panel.add(refresh,c);
        add.addActionListener(e->save(false));update.addActionListener(e->save(true));delete.addActionListener(e->delete());clear.addActionListener(e->clear());refresh.addActionListener(e->refreshAll());return panel;
    }
    private void save(boolean updating) {
        try {
            Product product=new Product(selectedId,sku.getText().trim(),name.getText().trim(),choiceId(category),choiceId(supplier),parseDouble(price,"Unit price"),updating?0:parseInt(quantity,"Initial stock"),parseInt(minimumStock,"Minimum stock"));
            if(updating){requireSelection();productService.update(product);}else productService.create(product); clear();refreshProducts();
        } catch(Exception e){GuiUtil.showError(this,e);}
    }
    private void delete(){try{requireSelection();if(GuiUtil.confirmDelete(this)){productService.delete(selectedId);clear();refreshProducts();}}catch(Exception e){GuiUtil.showError(this,e);}}
    private void loadSelected(){int row=table.getSelectedRow();if(row<0)return;selectedId=(int)model.getValueAt(row,0);sku.setText((String)model.getValueAt(row,1));name.setText((String)model.getValueAt(row,2));selectChoice(category,(Integer)model.getValueAt(row,3));selectChoice(supplier,(Integer)model.getValueAt(row,4));price.setText(String.valueOf(model.getValueAt(row,5)));quantity.setText(String.valueOf(model.getValueAt(row,6)));quantity.setEnabled(false);minimumStock.setText(String.valueOf(model.getValueAt(row,7)));}
    private void clear(){selectedId=0;table.clearSelection();sku.setText("");name.setText("");category.setSelectedIndex(0);supplier.setSelectedIndex(0);price.setText("0");quantity.setText("0");quantity.setEnabled(true);minimumStock.setText("0");}
    private void refreshAll(){refreshChoices();refreshProducts();}
    private void refreshChoices(){try{category.removeAllItems();supplier.removeAllItems();category.addItem(new Choice(null,"Not specified"));supplier.addItem(new Choice(null,"Not specified"));for(Category c:categoryService.findAll())category.addItem(new Choice(c.getId(),c.getName()));for(Supplier s:supplierService.findAll())supplier.addItem(new Choice(s.getId(),s.getName()));}catch(SQLException e){GuiUtil.showError(this,e);}}
    private void refreshProducts(){try{List<Product> list=productService.findAll();model.setRowCount(0);for(Product p:list)model.addRow(new Object[]{p.getId(),p.getSku(),p.getName(),p.getCategoryId(),p.getSupplierId(),p.getUnitPrice(),p.getQuantity(),p.getMinimumStock()});}catch(SQLException e){GuiUtil.showError(this,e);}}
    private void requireSelection(){if(selectedId==0)throw new IllegalArgumentException("Select a product from the table first.");}
    private Integer choiceId(JComboBox<Choice> combo){Choice value=(Choice)combo.getSelectedItem();return value==null?null:value.id;}
    private void selectChoice(JComboBox<Choice> combo,Integer id){for(int i=0;i<combo.getItemCount();i++){if(java.util.Objects.equals(combo.getItemAt(i).id,id)){combo.setSelectedIndex(i);return;}}combo.setSelectedIndex(0);}
    private int parseInt(JTextField field,String label){try{return Integer.parseInt(field.getText().trim());}catch(NumberFormatException e){throw new IllegalArgumentException(label+" must be a whole number.");}}
    private double parseDouble(JTextField field,String label){try{return Double.parseDouble(field.getText().trim());}catch(NumberFormatException e){throw new IllegalArgumentException(label+" must be a number.");}}
    private static class Choice { private final Integer id;private final String name;Choice(Integer id,String name){this.id=id;this.name=name;}public String toString(){return name;} }
}
