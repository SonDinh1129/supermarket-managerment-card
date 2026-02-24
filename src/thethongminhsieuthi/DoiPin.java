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
import java.awt.*;

public class DoiPin extends JDialog {

    // Color Scheme
    private static final Color PRIMARY_COLOR    = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR    = new Color(39, 174, 96);
    private static final Color DANGER_COLOR     = new Color(231, 76, 60);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color CARD_COLOR       = Color.WHITE;
    private static final Color TEXT_PRIMARY     = new Color(44, 62, 80);
    private static final Color BORDER_COLOR     = new Color(189, 195, 199);

    private TheThongMinhSieuThi.CardInfo card;
    private TheThongMinh cardService;      
    private boolean isChanged = false;     // cờ báo đổi PIN thành công

    private JPasswordField txtOldPin;
    private JPasswordField txtNewPin;
    private JPasswordField txtConfirmPin;

    public DoiPin(Frame parent, TheThongMinhSieuThi.CardInfo card, TheThongMinh cardService) {
        super(parent, "Thay Đổi Mã PIN", true);
        this.card = card;
        this.cardService = cardService;

        getContentPane().setBackground(BACKGROUND_COLOR);

        initComponents();

        pack();
        setMinimumSize(new Dimension(320, 220));
        setLocationRelativeTo(parent);
        setResizable(false);
    }


    private void initComponents() {
        setLayout(new BorderLayout(0, 0));

        // Header Panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Main Content
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));


        // Form Panel
        JPanel formPanel = createFormPanel();

        mainPanel.add(formPanel, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("THAY ĐỔI MÃ PIN");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Bảo mật tài khoản của bạn");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(236, 240, 241));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(PRIMARY_COLOR);
        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subtitleLabel);

        panel.add(textPanel, BorderLayout.WEST);
        return panel;
    }


    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        // Old PIN
        gbc.gridy = 0;
        panel.add(createLabel("Mã PIN Hiện Tại"), gbc);

        gbc.gridy = 1;
        txtOldPin = createStyledPasswordField();
        panel.add(txtOldPin, gbc);

        gbc.gridy = 2;
        panel.add(Box.createVerticalStrut(10), gbc);

        // New PIN
        gbc.gridy = 3;
        panel.add(createLabel("Mã PIN Mới"), gbc);

        gbc.gridy = 4;
        txtNewPin = createStyledPasswordField();
        panel.add(txtNewPin, gbc);

        gbc.gridy = 5;
        panel.add(Box.createVerticalStrut(10), gbc);

        // Confirm PIN
        gbc.gridy = 6;
        panel.add(createLabel("Xác Nhận PIN Mới"), gbc);

        gbc.gridy = 7;
        txtConfirmPin = createStyledPasswordField();
        panel.add(txtConfirmPin, gbc);

        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        field.setEchoChar('●');
        return field;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JButton btnChange = createStyledButton("Xác Nhận Đổi PIN", SUCCESS_COLOR);
        JButton btnCancel = createStyledButton("Hủy Bỏ", DANGER_COLOR);

        btnChange.addActionListener(e -> handleChangePin());
        btnCancel.addActionListener(e -> dispose());

        panel.add(btnChange);
        panel.add(btnCancel);

        return panel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(180, 40));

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

    private void handleChangePin() {
        String oldPin     = new String(txtOldPin.getPassword());
        String newPin     = new String(txtNewPin.getPassword());
        String confirmPin = new String(txtConfirmPin.getPassword());

        // 1. Kiểm tra rỗng
        if (oldPin.isEmpty() || newPin.isEmpty() || confirmPin.isEmpty()) {
            showError("Vui lòng điền đầy đủ!");
            return;
        }

        // 2. Kiểm tra trùng PIN mới và xác nhận
        if (!newPin.equals(confirmPin)) {
            showError("PIN mới không khớp!");
            txtNewPin.setText("");
            txtConfirmPin.setText("");
            txtNewPin.requestFocus();
            return;
        }

        // 3. Độ dài PIN
        if (newPin.length() < 4) {
            showError("PIN phải có ít nhất 4 ký tự!");
            return;
        }

        // 4. Kiểm tra kết nối thẻ
        if (cardService == null) {
            showError("Không có kết nối thẻ!");
            return;
        }

        // 5. Gửi lệnh đổi PIN, lấy kết quả
        int result = cardService.changePinWithCounter(oldPin, newPin);

        if (result == -1) {
            showError("Lỗi giao tiếp với thẻ!");
            return;
        }

        if (result == -2) {
            // Thẻ đã bị khóa (sai 3 lần)
            showError("Mã PIN hiện tại sai quá 3 lần.\nThẻ đã bị KHÓA!\nVui lòng dùng nút 'Mở Khóa Thẻ'.");
            // Nếu muốn hiển thị overlay khóa thẻ luôn:
            if (getOwner() instanceof TheThongMinhSieuThi) {
                TheThongMinhSieuThi main = (TheThongMinhSieuThi) getOwner();
                main.setCardLocked(true);
            }
            dispose();
            return;
        }

        if (result >= 0 && result < 3) {
            showError("Mã PIN hiện tại không đúng!\nBạn còn " + result + " lần thử.");
            txtOldPin.setText("");
            txtOldPin.requestFocus();
            return;
        }

        if (result == 3) {
            // Đổi thành công
            card.pin = newPin;
            isChanged = true;
            showSuccess("Đổi PIN thành công (đã lưu xuống thẻ)!");
            dispose();
        } else {
            showError("Lỗi không xác định khi đổi PIN!");
        }
    }


    private void showError(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Thành Công",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public boolean isPinChanged() {
        return isChanged;
    }
}

