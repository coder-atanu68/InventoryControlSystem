package com.ics.gui;

import com.ics.model.Category;
import com.ics.service.CategoryService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

class CategoryPanel extends JPanel {
    private final CategoryService service = new CategoryService();
    private final JTextField nameField = new JTextField();
    private final JTextArea descriptionArea = new JTextArea(3, 20);
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Description"}, 0) { public boolean isCellEditable(int row, int column) { return false; } };
    private final JTable table = new JTable(tableModel);
    private int selectedId;

    CategoryPanel() {
        setLayout(new BorderLayout(8, 8));
        add(createForm(), BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(event -> loadSelected());
        refresh();
    }
    private JPanel createForm() {
        JPanel panel = GuiUtil.formPanel(); panel.setPreferredSize(new Dimension(320, 0));
        GridBagConstraints c = new GridBagConstraints(); c.insets = new Insets(4, 4, 4, 4); c.anchor = GridBagConstraints.NORTHWEST;
        GuiUtil.addField(panel, c, 0, "Name", nameField);
        GuiUtil.addField(panel, c, 1, "Description", new JScrollPane(descriptionArea));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add"), update = new JButton("Update"), delete = new JButton("Delete"), clear = new JButton("Clear"), refresh = new JButton("Refresh");
        buttons.add(add); buttons.add(update); buttons.add(delete); buttons.add(clear);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2; panel.add(buttons, c);
        c.gridy = 3; panel.add(refresh, c);
        add.addActionListener(e -> save(false)); update.addActionListener(e -> save(true)); delete.addActionListener(e -> delete()); clear.addActionListener(e -> clear()); refresh.addActionListener(e -> refresh());
        return panel;
    }
    private void save(boolean updating) {
        try {
            Category category = new Category(selectedId, nameField.getText().trim(), descriptionArea.getText().trim());
            if (updating) { requireSelection(); service.update(category); } else service.create(category);
            clear(); refresh();
        } catch (Exception exception) { GuiUtil.showError(this, exception); }
    }
    private void delete() {
        try { requireSelection(); if (GuiUtil.confirmDelete(this)) { service.delete(selectedId); clear(); refresh(); } } catch (Exception exception) { GuiUtil.showError(this, exception); }
    }
    private void requireSelection() { if (selectedId == 0) throw new IllegalArgumentException("Select a category from the table first."); }
    private void loadSelected() {
        int row = table.getSelectedRow(); if (row < 0) return;
        selectedId = (int) tableModel.getValueAt(row, 0); nameField.setText((String) tableModel.getValueAt(row, 1)); descriptionArea.setText((String) tableModel.getValueAt(row, 2));
    }
    private void clear() { selectedId = 0; table.clearSelection(); nameField.setText(""); descriptionArea.setText(""); }
    private void refresh() {
        try { List<Category> categories = service.findAll(); tableModel.setRowCount(0); for (Category category : categories) tableModel.addRow(new Object[]{category.getId(), category.getName(), category.getDescription()}); }
        catch (SQLException exception) { GuiUtil.showError(this, exception); }
    }
}
