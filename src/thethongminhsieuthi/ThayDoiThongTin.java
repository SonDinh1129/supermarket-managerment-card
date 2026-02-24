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
import java.text.SimpleDateFormat;
import javax.imageio.ImageIO;

public class ThayDoiThongTin extends JDialog {

    // Color Scheme
    private static final Color PRIMARY_COLOR    = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR    = new Color(39, 174, 96);
    private static final Color DANGER_COLOR     = new Color(231, 76, 60);
    private static final Color WARNING_COLOR    = new Color(243, 156, 18);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color CARD_COLOR       = Color.WHITE;
    private static final Color TEXT_PRIMARY     = new Color(44, 62, 80);
    private static final Color TEXT_SECONDARY   = new Color(127, 140, 141);
    private static final Color BORDER_COLOR     = new Color(189, 195, 199);

    private TheThongMinhSieuThi.CardInfo card;
    private TheThongMinh cardService;
    private boolean isUpdated = false;

    private JTextField txtNameEdit;
    private JTextField txtAddrEdit;
    private JTextField txtPhoneEdit;
    private JTextField txtDateEdit;
    private JComboBox<String> cmbGenderEdit;
    private JLabel photoLabel;
    private BufferedImage selectedPhoto = null;
    private JButton btnChoosePhoto;

    public ThayDoiThongTin(Frame parent,
                           TheThongMinhSieuThi.CardInfo card,
                           TheThongMinh cardService) {
        super(parent, "Cập Nhật Thông Tin", true);
        this.card = card;
        this.cardService = cardService;
        this.selectedPhoto = card.photo;

        getContentPane().setBackground(BACKGROUND_COLOR);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initComponents();

        pack();
        setMinimumSize(new Dimension(780, 620));
        setResizable(false);
        setLocationRelativeTo(parent);
        
        if (selectedPhoto != null) {
            updatePhotoLabel(selectedPhoto);
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 0));

        // Header
        add(createHeaderPanel(), BorderLayout.NORTH);

        // Main content
        JPanel mainPanel = new JPanel(new BorderLayout(25, 0));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 35, 20, 35));

        JPanel photoPanel = createPhotoPanel();
        JPanel formPanel  = createFormPanel();

        mainPanel.add(photoPanel, BorderLayout.WEST);
        mainPanel.add(formPanel,  BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // Bottom buttons
        add(createButtonPanel(), BorderLayout.SOUTH);
    }

    // ================= HEADER =================
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 35, 20, 35));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(PRIMARY_COLOR);

        JLabel titleLabel = new JLabel("CẬP NHẬT THÔNG TIN");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Chỉnh sửa thông tin cá nhân của bạn");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(Color.WHITE);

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

    // ================= PHOTO PANEL =================
    private JPanel createPhotoPanel() {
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

        photoLabel = new JLabel();
        photoLabel.setPreferredSize(new Dimension(200, 260));
        photoLabel.setMaximumSize(new Dimension(200, 260));
        photoLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 2),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        photoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        photoLabel.setBackground(new Color(248, 249, 250));
        photoLabel.setOpaque(true);
        photoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        if (selectedPhoto != null) {
            updatePhotoLabel(selectedPhoto);
        } else {
            photoLabel.setText("Chưa có ảnh");
            photoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            photoLabel.setForeground(TEXT_SECONDARY);
        }

        btnChoosePhoto = new JButton("Đổi Ảnh");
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
        panel.add(Box.createVerticalStrut(12));
        panel.add(photoLabel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(btnChoosePhoto);

        outerPanel.add(panel, BorderLayout.CENTER);
        return outerPanel;
    }

    // ================= FORM PANEL =================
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
        panel.add(createLabel("Mã Thẻ", "", false), gbc);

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
        panel.add(createLabel("Họ và Tên", "", true), gbc);

        txtNameEdit = createStyledTextField();
        txtNameEdit.setText(card.name != null ? card.name : "");
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(txtNameEdit, gbc);

        // Địa chỉ
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(createLabel("Địa Chỉ", "", true), gbc);

        txtAddrEdit = createStyledTextField();
        txtAddrEdit.setText(card.address != null ? card.address : "");
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(txtAddrEdit, gbc);

        // Ngày sinh
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(createLabel("Ngày Sinh", "", false), gbc);

        JPanel datePanel = createDatePanel();
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(datePanel, gbc);

        // Giới tính
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(createLabel("Giới Tính", "", false), gbc);

        String[] genders = {"Nam", "Nữ", "Khác"};
        cmbGenderEdit = new JComboBox<>(genders);
        styleComboBox(cmbGenderEdit);
        if (card.gender != null) cmbGenderEdit.setSelectedItem(card.gender);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(cmbGenderEdit, gbc);

        // Số điện thoại
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(createLabel("Số ĐT", "", false), gbc);

        txtPhoneEdit = createStyledTextField();
        txtPhoneEdit.setText(card.phone != null ? card.phone : "");
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(txtPhoneEdit, gbc);

        return panel;
    }

    private JPanel createLabel(String text, String icon, boolean required) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setBackground(CARD_COLOR);

        JLabel label = new JLabel(icon + " " + text);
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

    private JPanel createDatePanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 0));
        panel.setBackground(CARD_COLOR);

        txtDateEdit = createStyledTextField();
        if (card.birthDate != null) {
            txtDateEdit.setText(new SimpleDateFormat("dd-MM-yyyy").format(card.birthDate));
        }

        JButton btnCal = new JButton("📝");
        btnCal.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        btnCal.setBackground(PRIMARY_COLOR);
        btnCal.setForeground(Color.WHITE);
        btnCal.setFocusPainted(false);
        btnCal.setBorderPainted(false);
        btnCal.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCal.setPreferredSize(new Dimension(48, 30));
        btnCal.setToolTipText("Nhập ngày (dd-MM-yyyy)");

        btnCal.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnCal.setBackground(PRIMARY_COLOR.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnCal.setBackground(PRIMARY_COLOR);
            }
        });

        btnCal.addActionListener(e -> {
            String d = JOptionPane.showInputDialog(this,
                    "Nhập ngày sinh (dd-MM-yyyy):",
                    txtDateEdit.getText());
            if (d != null && !d.trim().isEmpty()) {
                txtDateEdit.setText(d.trim());
            }
        });

        panel.add(txtDateEdit, BorderLayout.CENTER);
        panel.add(btnCal,      BorderLayout.EAST);

        return panel;
    }

    private void styleComboBox(JComboBox<String> cb) {
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBackground(Color.WHITE);
        cb.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }

    // ================= BUTTON PANEL =================
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JButton btnUpdate = createStyledButton("Lưu Thay Đổi", SUCCESS_COLOR);
        JButton btnCancel = createStyledButton("Hủy Bỏ", DANGER_COLOR);

        btnUpdate.addActionListener(e -> handleUpdate());
        btnCancel.addActionListener(e -> dispose());

        panel.add(btnUpdate);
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

    // ================= LOGIC =================
    private void choosePhoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter(
                "Hình ảnh (*.jpg, *.png, *.jpeg)", "jpg", "png", "jpeg"));
        fc.setDialogTitle("Chọn ảnh mới");

        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File f = fc.getSelectedFile();
                selectedPhoto = ImageIO.read(f);

                if (selectedPhoto != null) {
                    updatePhotoLabel(selectedPhoto);
                    btnChoosePhoto.setText("Đã Chọn Ảnh Mới");
                    btnChoosePhoto.setBackground(SUCCESS_COLOR);
                } else {
                    showError("Không thể đọc file ảnh!");
                }
            } catch (Exception ex) {
                showError("Lỗi tải ảnh: " + ex.getMessage());
            }
        }
    }

    private void updatePhotoLabel(BufferedImage img) {
        int w = photoLabel.getWidth();
        int h = photoLabel.getHeight();

        // Nếu label chưa layout xong → dùng kích thước mong muốn
        if (w <= 1 || h <= 1) {
            Dimension d = photoLabel.getPreferredSize(); // 200x260
            w = d.width - 10;
            h = d.height - 10;
        }

        Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
        photoLabel.setIcon(new ImageIcon(scaled));
        photoLabel.setText("");
    }


    private void handleUpdate() {
        String name = txtNameEdit.getText().trim();
        String addr = txtAddrEdit.getText().trim();

        if (name.isEmpty() || addr.isEmpty()) {
            showError("Vui lòng nhập đầy đủ Họ tên và Địa chỉ!");
            if (name.isEmpty()) {
                txtNameEdit.requestFocus();
            } else {
                txtAddrEdit.requestFocus();
            }
            return;
        }

        // Cập nhật CardInfo
        card.name    = name;
        card.address = addr;
        card.phone   = txtPhoneEdit.getText().trim();
        card.gender  = (String) cmbGenderEdit.getSelectedItem();
        card.photo   = selectedPhoto;

        // Parse ngày sinh (dd-MM-yyyy / dd/MM/yyyy)
        String dateStr = "01/01/2000";
        try {
            String d = txtDateEdit.getText().trim();
            if (!d.isEmpty()) {
                d = d.replace("-", "/");
                card.birthDate = new SimpleDateFormat("dd/MM/yyyy").parse(d);
            }
            if (card.birthDate != null) {
                dateStr = new SimpleDateFormat("dd/MM/yyyy").format(card.birthDate);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Ngày sinh không đúng định dạng (dd-MM-yyyy / dd/MM/yyyy).\nSẽ dùng mặc định: 01/01/2000.",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
        }

        if (cardService == null) {
            showError("Không có kết nối thẻ!");
            return;
        }

        boolean okInfo = cardService.updateCustomerInfo(
                card.name != null ? card.name : "",
                dateStr,
                card.address != null ? card.address : "",
                card.gender != null ? card.gender : "",
                card.cardId,
                card.phone != null ? card.phone : ""
        );

        if (!okInfo) {
            showError("Ghi thông tin xuống thẻ thất bại!\nVui lòng thử lại.");
            return;
        }

        boolean okAvatar = true;
        if (selectedPhoto != null) {
            okAvatar = cardService.sendAvatar(selectedPhoto);
            if (!okAvatar) {
                JOptionPane.showMessageDialog(this,
                        "⚠️ Cập nhật thông tin thành công!\n\nTuy nhiên, ghi avatar xuống thẻ thất bại.",
                        "Cảnh Báo",
                        JOptionPane.WARNING_MESSAGE);
            }
        }
        
        if (okInfo) {
            boolean dbOk = thethongminhsieuthi.DatabaseHelpers.updateFullname(card.cardId, card.name);
            if (dbOk) {
                System.out.println("Đã cập nhật tên mới vào Database: " + card.name);
            } else {
                System.out.println("Lỗi cập nhật tên vào Database!");
            }
        }

        isUpdated = true;
        JOptionPane.showMessageDialog(this,
                "Cập nhật thông tin thành công!\n\nThông tin đã được lưu vào thẻ.",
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

    public boolean isInfoUpdated() {
        return isUpdated;
    }
}

