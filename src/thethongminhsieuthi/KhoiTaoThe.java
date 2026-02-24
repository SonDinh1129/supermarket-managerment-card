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
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.text.SimpleDateFormat;

public class KhoiTaoThe extends JDialog {

    // Color Scheme
    private static final Color PRIMARY_COLOR    = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR    = new Color(39, 174, 96);
    private static final Color DANGER_COLOR     = new Color(231, 76, 60);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color CARD_COLOR       = Color.WHITE;
    private static final Color TEXT_PRIMARY     = new Color(44, 62, 80);
    private static final Color TEXT_SECONDARY   = new Color(127, 140, 141);
    private static final Color BORDER_COLOR     = new Color(189, 195, 199);

    private TheThongMinhSieuThi.CardInfo card;
    private boolean saved = false;
    private TheThongMinh cardService;

    private JTextField txtName, txtAddress, txtPhone;
    private JPasswordField txtPin, txtConfirmPin;
    private JComboBox<String> cbDay, cbMonth, cbYear;
    private JRadioButton rdMale, rdFemale;
    private ButtonGroup genderGroup;
    private JLabel lblAvatar;
    private BufferedImage selectedImage = null;
    private JButton btnChoosePhoto;

    public KhoiTaoThe(Frame parent, TheThongMinhSieuThi.CardInfo card, TheThongMinh cardService) {
        super(parent, "KHỞI TẠO THẺ MỚI", true);
        this.card = card;
        this.cardService = cardService;

        getContentPane().setBackground(BACKGROUND_COLOR);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initComponents();

        pack();
        setMinimumSize(new Dimension(780, 620));
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 0));

        // Header Panel
        add(createHeaderPanel(), BorderLayout.NORTH);

        // Main Content (KHÔNG dùng scroll nữa)
        JPanel mainPanel = new JPanel(new BorderLayout(25, 0));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 35, 20, 35));

        JPanel avatarPanel = createAvatarPanel();
        JPanel formPanel   = createFormPanel();

        mainPanel.add(avatarPanel, BorderLayout.WEST);
        mainPanel.add(formPanel,   BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // Bottom
        add(createButtonPanel(), BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 35, 20, 35));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(PRIMARY_COLOR);

        JLabel titleLabel = new JLabel("KHỞI TẠO THẺ MỚI");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Điền thông tin để kích hoạt thẻ thông minh của bạn");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(236, 240, 241));

        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subtitleLabel);

        JLabel iconLabel = new JLabel("CARD");
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        iconLabel.setForeground(Color.WHITE);

        panel.add(textPanel, BorderLayout.WEST);
        panel.add(iconLabel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createAvatarPanel() {
        JPanel outerPanel = new JPanel(new BorderLayout());
        outerPanel.setBackground(BACKGROUND_COLOR);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        JLabel titleLabel = new JLabel("Ảnh Đại Diện");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("(Tùy chọn)");
        subtitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblAvatar = new JLabel("Chưa có ảnh", SwingConstants.CENTER);
        lblAvatar.setPreferredSize(new Dimension(200, 260));
        lblAvatar.setMaximumSize(new Dimension(200, 260));
        lblAvatar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 2),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        lblAvatar.setBackground(new Color(248, 249, 250));
        lblAvatar.setOpaque(true);
        lblAvatar.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblAvatar.setForeground(TEXT_SECONDARY);
        lblAvatar.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnChoosePhoto = new JButton("Chọn Ảnh");
        btnChoosePhoto.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnChoosePhoto.setBackground(PRIMARY_COLOR);
        btnChoosePhoto.setForeground(Color.WHITE);
        btnChoosePhoto.setFocusPainted(false);
        btnChoosePhoto.setBorderPainted(false);
        btnChoosePhoto.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnChoosePhoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnChoosePhoto.setMaximumSize(new Dimension(200, 38));
        btnChoosePhoto.addActionListener(e -> choosePhoto());
        btnChoosePhoto.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnChoosePhoto.setBackground(PRIMARY_COLOR.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnChoosePhoto.setBackground(PRIMARY_COLOR);
            }
        });

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(3));
        panel.add(subtitleLabel);
        panel.add(Box.createVerticalStrut(12));
        panel.add(lblAvatar);
        panel.add(Box.createVerticalStrut(15));
        panel.add(btnChoosePhoto);

        outerPanel.add(panel, BorderLayout.CENTER);
        return outerPanel;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // Mã thẻ
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(createLabel("Mã Thẻ", true), gbc);

        JTextField txtId = createStyledTextField();
        txtId.setText(card.cardId);
        txtId.setEditable(false);
        txtId.setBackground(new Color(236, 240, 241));
        txtId.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(txtId, gbc);

        // Họ tên
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(createLabel("Họ và Tên", true), gbc);

        txtName = createStyledTextField();
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(txtName, gbc);

        // Ngày sinh
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(createLabel("Ngày Sinh", false), gbc);

        JPanel datePanel = createDatePanel();
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(datePanel, gbc);

        // Giới tính
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(createLabel("Giới Tính", false), gbc);

        JPanel genderPanel = createGenderPanel();
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(genderPanel, gbc);

        // Địa chỉ
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(createLabel("Địa Chỉ", false), gbc);

        txtAddress = createStyledTextField();
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(txtAddress, gbc);

        // Số điện thoại
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(createLabel("Số Điện Thoại", false), gbc);

        txtPhone = createStyledTextField();
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(txtPhone, gbc);

        // PIN
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(createLabel("Mã PIN", true), gbc);

        txtPin = createStyledPasswordField();
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(txtPin, gbc);

        // Xác nhận PIN
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(createLabel("Xác Nhận PIN", true), gbc);

        txtConfirmPin = createStyledPasswordField();
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(txtConfirmPin, gbc);

        return panel;
    }

    private JPanel createLabel(String text, boolean required) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setBackground(CARD_COLOR);

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT_PRIMARY);

        if (required) {
            JLabel requiredLabel = new JLabel(" *");
            requiredLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            requiredLabel.setForeground(DANGER_COLOR);
            panel.add(label);
            panel.add(requiredLabel);
        } else {
            panel.add(label);
        }

        return panel;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setPreferredSize(new Dimension(260, 30));
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setEchoChar('●');
        field.setPreferredSize(new Dimension(260, 30));
        return field;
    }

    private JPanel createDatePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panel.setBackground(CARD_COLOR);

        cbDay = new JComboBox<>();
        cbMonth = new JComboBox<>();
        cbYear = new JComboBox<>();

        for (int i = 1; i <= 31; i++) cbDay.addItem(String.format("%02d", i));
        for (int i = 1; i <= 12; i++) cbMonth.addItem(String.format("%02d", i));
        int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        for (int i = 1900; i <= currentYear; i++) cbYear.addItem(String.valueOf(i));
        cbYear.setSelectedItem("2000");

        styleComboBox(cbDay);
        styleComboBox(cbMonth);
        styleComboBox(cbYear);

        panel.add(cbDay);
        panel.add(new JLabel("/"));
        panel.add(cbMonth);
        panel.add(new JLabel("/"));
        panel.add(cbYear);

        return panel;
    }

    private JPanel createGenderPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        panel.setBackground(CARD_COLOR);

        rdMale   = new JRadioButton("Nam");
        rdFemale = new JRadioButton("Nữ");
        genderGroup = new ButtonGroup();
        genderGroup.add(rdMale);
        genderGroup.add(rdFemale);
        rdMale.setSelected(true);

        styleRadioButton(rdMale);
        styleRadioButton(rdFemale);

        panel.add(rdMale);
        panel.add(rdFemale);

        return panel;
    }

    private void styleComboBox(JComboBox<String> cb) {
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBackground(Color.WHITE);
        cb.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
    }

    private void styleRadioButton(JRadioButton rb) {
        rb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rb.setBackground(CARD_COLOR);
        rb.setFocusPainted(false);
        rb.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JButton btnSave   = createStyledButton("Lưu Thông Tin", SUCCESS_COLOR);
        JButton btnCancel = createStyledButton("Hủy Bỏ", DANGER_COLOR);

        btnSave.addActionListener(e -> saveData());
        btnCancel.addActionListener(e -> dispose());

        panel.add(btnSave);
        panel.add(btnCancel);

        return panel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(190, 44));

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

    private void choosePhoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Hình ảnh (*.jpg, *.png, *.jpeg)", "jpg", "png", "jpeg"));
        fc.setDialogTitle("Chọn ảnh đại diện");

        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File f = fc.getSelectedFile();
                selectedImage = ImageIO.read(f);

                if (selectedImage != null) {
                    Image scaled = selectedImage.getScaledInstance(
                            lblAvatar.getWidth() - 10,
                            lblAvatar.getHeight() - 10,
                            Image.SCALE_SMOOTH
                    );
                    lblAvatar.setIcon(new ImageIcon(scaled));
                    lblAvatar.setText("");
                    btnChoosePhoto.setText("Đã Chọn Ảnh");
                    btnChoosePhoto.setBackground(SUCCESS_COLOR);
                } else {
                    showError("Không thể đọc file ảnh!");
                }
            } catch (Exception ex) {
                showError("Lỗi đọc ảnh: " + ex.getMessage());
            }
        }
    }

    private void saveData() {
        String name     = txtName.getText().trim();
        String pin      = new String(txtPin.getPassword());
        String confirm  = new String(txtConfirmPin.getPassword());

        if (name.isEmpty()) {
            showError("Vui lòng nhập Họ và Tên!");
            txtName.requestFocus();
            return;
        }
        if (pin.isEmpty()) {
            showError("Vui lòng nhập Mã PIN!");
            txtPin.requestFocus();
            return;
        }
        if (!pin.equals(confirm)) {
            showError("Mã PIN xác nhận không khớp!\nVui lòng kiểm tra lại.");
            txtPin.setText("");
            txtConfirmPin.setText("");
            txtPin.requestFocus();
            return;
        }
        if (pin.length() < 4) {
            showError("Mã PIN phải có ít nhất 4 ký tự!");
            txtPin.requestFocus();
            return;
        }

        card.name    = name;
        card.address = txtAddress.getText().trim();
        card.phone   = txtPhone.getText().trim();
        card.pin     = pin;
        card.gender  = rdMale.isSelected() ? "Nam" : "Nữ";
        card.photo   = selectedImage;

        try {
            String dateStr = cbDay.getSelectedItem() + "/" +
                             cbMonth.getSelectedItem() + "/" +
                             cbYear.getSelectedItem();
            card.birthDate = new SimpleDateFormat("dd/MM/yyyy").parse(dateStr);

            if (cardService != null) {
                boolean okInfo = cardService.initCustomerInfo(
                        card.name,
                        dateStr,
                        card.address,
                        card.gender,
                        card.cardId,
                        card.phone,
                        card.pin
                );

                boolean okAvatar = true;
                if (selectedImage != null) {
                    okAvatar = cardService.sendAvatar(selectedImage);
                }

                if (!okInfo || !okAvatar) {
                    showError("Ghi dữ liệu xuống thẻ thất bại (info="
                            + okInfo + ", avatar=" + okAvatar + ")!\nVui lòng thử lại.");
                    return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Lỗi xử lý dữ liệu: " + e.getMessage());
            return;
        }

        card.isInitialized = true;
        saved = true;

        JOptionPane.showMessageDialog(this,
                "Khởi tạo thẻ thành công!\n\nThẻ của bạn đã sẵn sàng sử dụng.",
                "Thành Công",
                JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    public boolean isSaved() {
        return saved;
    }
}

