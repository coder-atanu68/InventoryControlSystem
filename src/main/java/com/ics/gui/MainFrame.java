package com.ics.gui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("Inventory Control System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", new DashboardPanel());
        tabs.addTab("Products", new ProductPanel());
        tabs.addTab("Categories", new CategoryPanel());
        tabs.addTab("Suppliers", new SupplierPanel());
        tabs.addTab("Stock In / Out", new StockPanel());
        tabs.addTab("Inventory & Alerts", new InventoryPanel());
        add(tabs);
    }
}
