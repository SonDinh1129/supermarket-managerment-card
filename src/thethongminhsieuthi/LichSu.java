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
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class LichSu extends JDialog {

    private static final Color PRIMARY_COLOR    = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR    = new Color(39, 174, 96);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color CARD_COLOR       = Color.WHITE;
    private static final Color TEXT_PRIMARY     = new Color(44, 62, 80);
    private static final Color TEXT_SECONDARY   = new Color(127, 140, 141);
    private static final Color BORDER_COLOR     = new Color(189, 195, 199);

    private JTable tblHistory;
    private DefaultTableModel model;
    private JButton btnViewDetail;
    private List<TheThongMinhSieuThi.PurchaseRecord> historyList;

    public LichSu(Frame parent, List<TheThongMinhSieuThi.PurchaseRecord> history) {
        super(parent, "LỊCH SỬ MUA SẮM", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(BACKGROUND_COLOR);

        this.historyList = history;
        initComponents(history);
        layoutComponents();

        pack();
        setMinimumSize(new Dimension(750, 450));
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void initComponents(List<TheThongMinhSieuThi.PurchaseRecord> history) {
        String[] cols = {"Thời gian", "Mã KH", "Họ tên", "Tổng tiền"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        for (TheThongMinhSieuThi.PurchaseRecord r : history) {
            model.addRow(new Object[]{
                    sdf.format(r.time),
                    r.customerId,
                    r.customerName,
                    String.format("%,.0f vnđ", r.total)
            });
        }

        tblHistory = new JTable(model);
        tblHistory.setRowHeight(28);
        tblHistory.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblHistory.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblHistory.setFillsViewportHeight(true);
        tblHistory.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tblHistory.getColumnCount(); i++) {
            tblHistory.getColumnModel().getColumn(i).setCellRenderer(center);
        }

        btnViewDetail = createStyledButton("Xem Chi Tiết", PRIMARY_COLOR);
        btnViewDetail.setEnabled(false);
        
        // Enable button khi chọn row
        tblHistory.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                btnViewDetail.setEnabled(tblHistory.getSelectedRow() != -1);
            }
        });

        tblHistory.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    viewSelectedDetail();
                }
            }
        });

        btnViewDetail.addActionListener(e -> viewSelectedDetail());
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor.darker());
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void viewSelectedDetail() {
        int selectedRow = tblHistory.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                    "Vui lòng chọn một giao dịch để xem chi tiết!",
                    "Thông báo", 
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        TheThongMinhSieuThi.PurchaseRecord record = historyList.get(selectedRow);
        
        String[] cols = {"STT", "Mã", "Tên mặt hàng", "Số lượng", "Thành tiền"};
        DefaultTableModel detailModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        int stt = 1;
        for (TheThongMinhSieuThi.PurchaseRecord.InvoiceItem item : record.items) {
            detailModel.addRow(new Object[]{
                    stt++,
                    item.code,
                    item.name,
                    item.quantity,
                    String.format("%,.0f vnđ", item.totalPrice)
            });
        }

        // Hiển thị dialog hóa đơn
        ChiTietHoaDon detailDialog = new ChiTietHoaDon(
                (Frame) getOwner(),
                record.customerId,
                record.customerName,
                record.phone,
                record.address,
                record.time,
                detailModel,
                record.total,
                record.note
        );
        detailDialog.setVisible(true);
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(0, 0));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_COLOR);
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("Lịch Sử Mua Sắm");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JPanel textPanel = new JPanel();
        textPanel.setBackground(PRIMARY_COLOR);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(4));

        JLabel icon = new JLabel("CARD");
        icon.setFont(new Font("Segoe UI", Font.BOLD, 24));
        icon.setForeground(Color.WHITE);

        header.add(textPanel, BorderLayout.WEST);
        header.add(icon, BorderLayout.EAST);

        // Main card
        JPanel mainCard = new JPanel(new BorderLayout(0, 12));
        mainCard.setBackground(CARD_COLOR);
        mainCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lbl = new JLabel("Danh sách giao dịch");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(TEXT_PRIMARY);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JScrollPane scroll = new JScrollPane(tblHistory);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        mainCard.add(lbl, BorderLayout.NORTH);
        mainCard.add(scroll, BorderLayout.CENTER);

        // Bottom panel
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(CARD_COLOR);
        bottom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setBackground(CARD_COLOR);
        rightPanel.add(btnViewDetail);

        bottom.add(rightPanel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        add(mainCard, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }
}
