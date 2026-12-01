package com.ics.gui;

import com.ics.model.Supplier;
import com.ics.service.SupplierService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

class SupplierPanel extends JPanel {
    private final SupplierService service = new SupplierService();
    private final JTextField name = new JTextField(), contact = new JTextField(), phone = new JTextField(), email = new JTextField(), address = new JTextField();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Contact", "Phone", "Email", "Address"}, 0) { public boolean isCellEditable(int r, int c) { return false; } };
    private final JTable table = new JTable(model); private int selectedId;
    SupplierPanel() { setLayout(new BorderLayout(8, 8)); add(createForm(), BorderLayout.WEST); add(new JScrollPane(table), BorderLayout.CENTER); table.getSelectionModel().addListSelectionListener(e -> loadSelected()); refresh(); }
    private JPanel createForm() {
        JPanel panel = GuiUtil.formPanel(); panel.setPreferredSize(new Dimension(330, 0)); GridBagConstraints c = new GridBagConstraints(); c.insets = new Insets(4,4,4,4); c.anchor = GridBagConstraints.NORTHWEST;
        GuiUtil.addField(panel,c,0,"Name",name); GuiUtil.addField(panel,c,1,"Contact person",contact); GuiUtil.addField(panel,c,2,"Phone",phone); GuiUtil.addField(panel,c,3,"Email",email); GuiUtil.addField(panel,c,4,"Address",address);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT)); JButton add = new JButton("Add"), update = new JButton("Update"), delete = new JButton("Delete"), clear = new JButton("Clear"), refresh = new JButton("Refresh"); buttons.add(add);buttons.add(update);buttons.add(delete);buttons.add(clear);
        c.gridx=0;c.gridy=5;c.gridwidth=2;panel.add(buttons,c); c.gridy=6;panel.add(refresh,c); add.addActionListener(e->save(false));update.addActionListener(e->save(true));delete.addActionListener(e->delete());clear.addActionListener(e->clear());refresh.addActionListener(e->refresh()); return panel;
    }
    private Supplier supplier() { return new Supplier(selectedId,name.getText().trim(),contact.getText().trim(),phone.getText().trim(),email.getText().trim(),address.getText().trim()); }
    private void save(boolean updating) { try { if(updating){requireSelection();service.update(supplier());}else service.create(supplier());clear();refresh(); } catch(Exception e){GuiUtil.showError(this,e);} }
    private void delete() { try { requireSelection();if(GuiUtil.confirmDelete(this)){service.delete(selectedId);clear();refresh();} }catch(Exception e){GuiUtil.showError(this,e);} }
    private void requireSelection(){if(selectedId==0)throw new IllegalArgumentException("Select a supplier from the table first.");}
    private void loadSelected(){int row=table.getSelectedRow();if(row<0)return;selectedId=(int)model.getValueAt(row,0);name.setText((String)model.getValueAt(row,1));contact.setText((String)model.getValueAt(row,2));phone.setText((String)model.getValueAt(row,3));email.setText((String)model.getValueAt(row,4));address.setText((String)model.getValueAt(row,5));}
    private void clear(){selectedId=0;table.clearSelection();name.setText("");contact.setText("");phone.setText("");email.setText("");address.setText("");}
    private void refresh(){try{List<Supplier> list=service.findAll();model.setRowCount(0);for(Supplier s:list)model.addRow(new Object[]{s.getId(),s.getName(),s.getContactPerson(),s.getPhone(),s.getEmail(),s.getAddress()});}catch(SQLException e){GuiUtil.showError(this,e);}}
}
