package com.ics.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

final class GuiUtil {
    private GuiUtil() { }
    static JPanel formPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        return panel;
    }
    static void addField(JPanel panel, GridBagConstraints constraints, int row, String label, JComponent field) {
        constraints.gridx = 0; constraints.gridy = row; constraints.weightx = 0; constraints.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(label), constraints);
        constraints.gridx = 1; constraints.weightx = 1; constraints.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, constraints);
    }
    static void showError(Component parent, Exception exception) { JOptionPane.showMessageDialog(parent, exception.getMessage(), "Inventory Control System", JOptionPane.ERROR_MESSAGE); }
    static void showInfo(Component parent, String message) { JOptionPane.showMessageDialog(parent, message, "Inventory Control System", JOptionPane.INFORMATION_MESSAGE); }
    static boolean confirmDelete(Component parent) { return JOptionPane.showConfirmDialog(parent, "Delete the selected record?", "Confirm delete", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION; }
}
