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
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;

public class NapTien extends JDialog {

private static final Color PRIMARY_COLOR    = new Color(41, 128, 185);
private static final Color SUCCESS_COLOR    = new Color(39, 174, 96);
private static final Color DANGER_COLOR     = new Color(231, 76, 60);
private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
private static final Color CARD_COLOR       = Color.WHITE;
private static final Color TEXT_PRIMARY     = new Color(44, 62, 80);
private static final Color TEXT_SECONDARY   = new Color(127, 140, 141);
private static final Color BORDER_COLOR     = new Color(189, 195, 199);

private JTextField txtAmount;
private JButton btnTopUp;
private JButton btnCancel;
private double topUpAmount = 0;
private boolean confirmed = false;

public NapTien(Frame parent) {
    super(parent, "Nạp tiền", true);

    getContentPane().setBackground(BACKGROUND_COLOR);
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);

    initComponents();
    layoutComponents();

    pack();                    
    setResizable(false);
    setLocationRelativeTo(parent);
    setMinimumSize(new Dimension(480, 280));
}

private void initComponents() {
    txtAmount = new JTextField();
    txtAmount.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    txtAmount.setHorizontalAlignment(JTextField.RIGHT);
    txtAmount.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
    ));
    txtAmount.setToolTipText("Nhập số tiền VNĐ, ví dụ: 50000");
    // ép chiều cao cho chắc chắn hiển thị
    txtAmount.setPreferredSize(new Dimension(220, 32));
    txtAmount.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
    txtAmount.setMinimumSize(new Dimension(120, 28));

    // Chỉ cho nhập số và dấu phẩy
    ((AbstractDocument) txtAmount.getDocument()).setDocumentFilter(new DocumentFilter() {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {
            if (isValidNumberInput(string)) {
                super.insertString(fb, offset, string, attr);
            }
        }
        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            if (isValidNumberInput(text)) {
                super.replace(fb, offset, length, text, attrs);
            }
        }
        private boolean isValidNumberInput(String s) {
            return s.matches("[0-9,]*");
        }
    });

    btnTopUp  = createStyledButton("Xác Nhận Nạp", SUCCESS_COLOR);
    btnCancel = createStyledButton("Hủy Bỏ", DANGER_COLOR);

    btnTopUp.addActionListener(e -> handleTopUp());
    btnCancel.addActionListener(e -> handleCancel());

    // Enter để nạp tiền
    txtAmount.addKeyListener(new KeyAdapter() {
        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                handleTopUp();
            }
        }
    });
}

private JButton createStyledButton(String text, Color bgColor) {
    JButton button = new JButton(text);
    button.setFont(new Font("Segoe UI", Font.BOLD, 13));
    button.setBackground(bgColor);
    button.setForeground(Color.WHITE);
    button.setFocusPainted(false);
    button.setBorderPainted(false);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setPreferredSize(new Dimension(170, 40));

    button.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent e) {
            button.setBackground(bgColor.darker());
        }
        @Override
        public void mouseExited(MouseEvent e) {
            button.setBackground(bgColor);
        }
    });

    return button;
}

private void layoutComponents() {
    setLayout(new BorderLayout(0, 0));

    // ===== Header =====
    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(PRIMARY_COLOR);
    header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

    JPanel textPanel = new JPanel();
    textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
    textPanel.setBackground(PRIMARY_COLOR);

    JLabel titleLabel = new JLabel("Nạp Tiền Vào Thẻ");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
    titleLabel.setForeground(Color.WHITE);

    JLabel subLabel = new JLabel("Nhập số tiền bạn muốn nạp (VNĐ)");
    subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    subLabel.setForeground(new Color(236, 240, 241));

    textPanel.add(titleLabel);
    textPanel.add(Box.createVerticalStrut(5));
    textPanel.add(subLabel);

    header.add(textPanel, BorderLayout.WEST);
    add(header, BorderLayout.NORTH);

    // ===== Main card =====
    JPanel mainCard = new JPanel();
    mainCard.setLayout(new BoxLayout(mainCard, BoxLayout.Y_AXIS));
    mainCard.setBackground(CARD_COLOR);
    mainCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
    ));

    JLabel lblAmount = new JLabel("Số tiền cần nạp (vnđ)");
    lblAmount.setFont(new Font("Segoe UI", Font.BOLD, 14));
    lblAmount.setForeground(TEXT_PRIMARY);

    JLabel hint = new JLabel("Ví dụ: 50000  (năm mươi nghìn đồng)");
    hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
    hint.setForeground(TEXT_SECONDARY);

    mainCard.add(lblAmount);
    mainCard.add(Box.createVerticalStrut(8));
    mainCard.add(txtAmount);
    mainCard.add(Box.createVerticalStrut(6));
    mainCard.add(hint);

    JPanel centerWrapper = new JPanel(new BorderLayout());
    centerWrapper.setBackground(BACKGROUND_COLOR);
    centerWrapper.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));
    centerWrapper.add(mainCard, BorderLayout.CENTER);

    add(centerWrapper, BorderLayout.CENTER);

    // ===== Buttons =====
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 12));
    buttonPanel.setBackground(CARD_COLOR);
    buttonPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
    ));
    buttonPanel.add(btnTopUp);
    buttonPanel.add(btnCancel);

    add(buttonPanel, BorderLayout.SOUTH);
}

// ===== Logic =====
private void handleTopUp() {
    String amountStr = txtAmount.getText().trim();

    if (amountStr.isEmpty()) {
        JOptionPane.showMessageDialog(this,
                "Vui lòng nhập số tiền!",
                "Lỗi",
                JOptionPane.WARNING_MESSAGE);
        return;
    }

    try {
        topUpAmount = Double.parseDouble(amountStr.replace(",", ""));

        if (topUpAmount <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Số tiền phải lớn hơn 0!",
                    "Lỗi",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        confirmed = true;
        dispose();

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this,
                "Số tiền không hợp lệ!",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }
}

private void handleCancel() {
    confirmed = false;
    dispose();
}

public boolean isConfirmed() {
    return confirmed;
}

public double getTopUpAmount() {
    return topUpAmount;
}

public static Double showDialog(Frame parent) {
    NapTien dialog = new NapTien(parent);
    dialog.setVisible(true);

    if (dialog.isConfirmed()) {
        return dialog.getTopUpAmount();
    }
    return null;
}
}

