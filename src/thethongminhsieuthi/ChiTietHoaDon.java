/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package thethongminhsieuthi;

/**
 *
 * @author Admin
 */
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ChiTietHoaDon extends JDialog {

    private static final Color PRIMARY_COLOR    = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR    = new Color(39, 174, 96);
    private static final Color WARNING_COLOR    = new Color(243, 156, 18);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color CARD_COLOR       = Color.WHITE;
    private static final Color TEXT_PRIMARY     = new Color(44, 62, 80);
    private static final Color TEXT_SECONDARY   = new Color(127, 140, 141);
    private static final Color BORDER_COLOR     = new Color(189, 195, 199);
    private static final Color HIGHLIGHT_COLOR  = new Color(255, 243, 224);

    private JLabel lblCustomerId;
    private JLabel lblCustomerName;
    private JLabel lblPhone;
    private JLabel lblAddress;
    private JLabel lblDateTime;
    private JLabel lblTotal;
    private JTextArea txtNote;
    private JButton btnClose;

    public ChiTietHoaDon(Frame parent, String customerId, String customerName,
                         String phone, String address, Date purchaseTime,
                         DefaultTableModel invoiceData, double totalAmount, String note) {
        super(parent, "Chi Tiết Hóa Đơn", true);

        getContentPane().setBackground(BACKGROUND_COLOR);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initComponents(customerId, customerName, phone, address, purchaseTime, 
                      invoiceData, totalAmount, note);
        layoutComponents(invoiceData);

        pack();
        setMinimumSize(new Dimension(600, 650));
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    private void initComponents(String customerId, String customerName,
                               String phone, String address, Date purchaseTime,
                               DefaultTableModel invoiceData, double totalAmount, String note) {
        lblCustomerId   = createInfoLabel(customerId);
        lblCustomerName = createInfoLabel(customerName);
        lblPhone        = createInfoLabel(phone);
        lblAddress      = createInfoLabel(address);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        lblDateTime = createInfoLabel(sdf.format(purchaseTime));

        lblTotal = new JLabel(String.format("%,.0f vnđ", totalAmount));
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotal.setForeground(SUCCESS_COLOR);

        txtNote = new JTextArea(3, 20);
        txtNote.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtNote.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        txtNote.setLineWrap(true);
        txtNote.setWrapStyleWord(true);
        txtNote.setEditable(false);
        txtNote.setBackground(new Color(250, 250, 250));
        txtNote.setText(note != null && !note.isEmpty() ? note : "Không có ghi chú");

        btnClose = createStyledButton("Đóng", PRIMARY_COLOR);
        btnClose.addActionListener(e -> dispose());
    }

    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 45));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void layoutComponents(DefaultTableModel invoiceData) {
        setLayout(new BorderLayout(0, 0));

        // Header
        add(createHeaderPanel(), BorderLayout.NORTH);

        // Main content
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        mainPanel.add(createCustomerInfoCard());
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(createInvoiceTableCard(invoiceData));
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(createTotalAmountCard());
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(createNoteCard());

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        // Button panel
        add(createButtonPanel(), BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(PRIMARY_COLOR);

        JLabel titleLabel = new JLabel("CHI TIẾT HÓA ĐƠN");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Thông tin giao dịch đã hoàn thành");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(236, 240, 241));

        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subtitleLabel);

        JLabel iconLabel = new JLabel("CARD");
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        iconLabel.setForeground(Color.WHITE);

        panel.add(textPanel, BorderLayout.WEST);
        panel.add(iconLabel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createCustomerInfoCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 0, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("Thông Tin Khách Hàng");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(TEXT_PRIMARY);
        card.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.weightx = 0;

        // Mã KH
        gbc.gridy++;
        gbc.gridx = 0;
        card.add(createFieldLabel("Mã KH:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(lblCustomerId, gbc);

        // Họ tên
        gbc.gridy++;
        gbc.gridx = 0; gbc.weightx = 0;
        card.add(createFieldLabel("Họ Tên:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        card.add(lblCustomerName, gbc);

        // SĐT
        gbc.gridy++;
        gbc.gridx = 0; gbc.weightx = 0;
        card.add(createFieldLabel("SĐT:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        card.add(lblPhone, gbc);

        // Địa chỉ
        gbc.gridy++;
        gbc.gridx = 0; gbc.weightx = 0;
        card.add(createFieldLabel("Địa Chỉ:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        card.add(lblAddress, gbc);

        // Thời gian
        gbc.gridy++;
        gbc.gridx = 0; gbc.weightx = 0;
        card.add(createFieldLabel("Thời Gian:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        card.add(lblDateTime, gbc);

        return card;
    }

    private JPanel createInvoiceTableCard(DefaultTableModel invoiceData) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JLabel title = new JLabel("Chi Tiết Hóa Đơn");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(TEXT_PRIMARY);

        JTable tblInvoice = new JTable(invoiceData);
        tblInvoice.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblInvoice.setRowHeight(26);
        tblInvoice.setFillsViewportHeight(true);
        tblInvoice.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblInvoice.setEnabled(false);

        JScrollPane scroll = new JScrollPane(tblInvoice);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        int rowCount       = Math.max(1, invoiceData.getRowCount());
        int maxVisibleRows = 6;
        int visibleRows    = Math.min(rowCount, maxVisibleRows);
        int rowHeight      = tblInvoice.getRowHeight();
        int headerHeight   = tblInvoice.getTableHeader().getPreferredSize().height;
        int tableHeight    = headerHeight + visibleRows * rowHeight;

        scroll.setPreferredSize(new Dimension(0, tableHeight));

        card.add(title, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);

        return card;
    }

    private JPanel createTotalAmountCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(HIGHLIGHT_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(WARNING_COLOR, 2),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JLabel titleLabel = new JLabel("Tổng Số Tiền");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(TEXT_PRIMARY);

        JPanel amountPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
        amountPanel.setBackground(HIGHLIGHT_COLOR);
        amountPanel.add(lblTotal);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(amountPanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createNoteCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JLabel titleLabel = new JLabel("Ghi Chú");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(TEXT_PRIMARY);

        JScrollPane scrollPane = new JScrollPane(txtNote);
        scrollPane.setBorder(null);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        panel.add(btnClose);

        return panel;
    }
}

