/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package thethongminhsieuthi;

/**
 *
 * @author Admin
 */

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.text.SimpleDateFormat;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;

public class TheThongMinhSieuThi extends JFrame {

    // Color Scheme
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);      // Blue
    private static final Color SECONDARY_COLOR = new Color(52, 152, 219);    // Light Blue
    private static final Color SUCCESS_COLOR = new Color(39, 174, 96);       // Green
    private static final Color DANGER_COLOR = new Color(231, 76, 60);        // Red
    private static final Color WARNING_COLOR = new Color(243, 156, 18);      // Orange
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);  // Light Gray
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color ORANGE_COLOR = Color.ORANGE;
    private static final Color TEXT_PRIMARY = new Color(44, 62, 80);
    private static final Color TEXT_SECONDARY = new Color(127, 140, 141);
    private static final Color BORDER_COLOR = new Color(189, 195, 199);

    public static class CardInfo {
        public String cardId;
        public String pin;
        public String name;
        public String address;
        public Date birthDate;
        public String gender;
        public String phone;
        public BufferedImage photo;
        public boolean isInitialized;

        public CardInfo(String cardId, String pin) {
            this.cardId = cardId;
            this.pin = pin;
            this.isInitialized = false;
        }
    }

    class Product {
        String stt;
        String code;
        String name;
        String price;
        String category;

        public Product(String stt, String code, String name, String price, String category) {
            this.stt = stt;
            this.code = code;
            this.name = name;
            this.price = price;
            this.category = category;
        }
    }

    private List<Product> allProducts = new ArrayList<>();

    // Customer
    private JTextField txtCustomerCode;
    private JTextField txtCustomerName;
    private JTextField txtAddress;
    private JButton btnChangeCustomerInfo;
    private JButton btnChangePIN;
    private JLabel lblAvatarInfoPanel;

    // Selected product
    private JTextField txtProductCode;
    private JTextField txtProductName;
    private JTextField txtPrice;
    private JSpinner spnQuantity;
    private JButton btnAddCash;
    private JButton btnAddToInvoice;
    private JLabel lblBalance;
    
    private JPanel lockWarningOverlay;
    private boolean isCardLocked = false;

    // Product search
    private JTextField txtSearch;
    private JButton btnSearch;
    private JComboBox<String> cmbFilter;
    private JTable tblProducts;
    private DefaultTableModel productTableModel;

    // Invoice
    private JTable tblInvoice;
    private DefaultTableModel invoiceTableModel;
    private JButton btnPayment;
    private JButton btnDelete;
    private JLabel lblExpectedTotal;        
    private JButton btnHistory;             

    // Bottom control
    private JButton btnReadCard;
    private JButton btnConnect;
    private JButton btnUnlockPin;

    // ====== Logic fields ======
    private java.util.Map<String, CardInfo> cardDatabase;
    private CardInfo currentCardInfo;
    private double currentBalance = 0.0;
    private TheThongMinh cardService;
    private boolean isConnected = false;
    private java.util.List<PurchaseRecord> purchaseHistory = new ArrayList<>();


    public TheThongMinhSieuThi() {
        setTitle("Hệ Thống Quản Lý Thẻ Thông Minh - Siêu Thị");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Khởi tạo cardService
        cardService = new TheThongMinh();
        cardDatabase = new java.util.HashMap<>();
        
        initComponents();
        layoutComponents();
        updateBalanceLabel();

        // Background chung
        getContentPane().setBackground(BACKGROUND_COLOR);
    }

    // ===================== UI INIT =====================
    private void initComponents() {
        // Customer Info
        txtCustomerCode = createStyledTextField(15);
        txtCustomerName = createStyledTextField(15);
        txtAddress = createStyledTextField(15);

        txtCustomerCode.setEditable(false);
        txtCustomerName.setEditable(false);
        txtAddress.setEditable(false);

        btnChangeCustomerInfo = createStyledButton("Thay Đổi Thông Tin", PRIMARY_COLOR);
        btnChangePIN = createStyledButton("Đổi PIN", WARNING_COLOR);

        lblAvatarInfoPanel = new JLabel("Ảnh Đại Diện", SwingConstants.CENTER);
        lblAvatarInfoPanel.setPreferredSize(new Dimension(120, 160));
        lblAvatarInfoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 2),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        lblAvatarInfoPanel.setBackground(Color.WHITE);
        lblAvatarInfoPanel.setOpaque(true);
        lblAvatarInfoPanel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblAvatarInfoPanel.setForeground(TEXT_SECONDARY);

        // Product selection
        txtProductCode = createStyledTextField(12);
        txtProductName = createStyledTextField(12);
        txtPrice = createStyledTextField(12);
        txtProductCode.setEditable(false);
        txtProductName.setEditable(false);
        txtPrice.setEditable(false);

        spnQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        styleSpinner(spnQuantity);

        btnAddCash = createStyledButton("Nạp Tiền", WARNING_COLOR);
        btnAddToInvoice = createStyledButton("Thêm Vào Hóa Đơn", PRIMARY_COLOR);

        lblBalance = new JLabel("Số dư: 0 vnđ");
        lblBalance.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBalance.setForeground(SUCCESS_COLOR);

        // Search
        txtSearch = createStyledTextField(20);
        btnSearch = createIconButton("Q", PRIMARY_COLOR);

        String[] filterOptions = {"Tất cả", "Sữa tươi", "Bánh quy", "Snack", "Nước ngọt"};
        cmbFilter = new JComboBox<>(filterOptions);
        styleComboBox(cmbFilter);

        // Product table
        String[] productColumns = {"STT", "Mã Hàng", "Tên Mặt Hàng", "Giá"};
        productTableModel = new DefaultTableModel(productColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblProducts = new JTable(productTableModel);
        styleTable(tblProducts);

        initSampleData();
        loadTableData("Tất cả");

        // Invoice table
        String[] invoiceColumns = {"STT", "Mã", "Tên mặt hàng", "Số lượng", "Thành tiền"};
        invoiceTableModel = new DefaultTableModel(invoiceColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblInvoice = new JTable(invoiceTableModel);
        styleTable(tblInvoice);

        // Action Buttons
        btnPayment = createStyledButton("Thanh Toán", SUCCESS_COLOR);
        btnDelete = createStyledButton("Xóa", DANGER_COLOR);
        
        lblExpectedTotal = new JLabel("Tổng tiền dự kiến: 0 vnđ");
        lblExpectedTotal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblExpectedTotal.setForeground(TEXT_PRIMARY);

        btnHistory = createStyledButton("Lịch Sử Mua Sắm", WARNING_COLOR);

        // Bottom Buttons
        btnReadCard = createStyledButton("Đọc Thẻ", PRIMARY_COLOR);
        btnConnect = createStyledButton("Kết Nối", SUCCESS_COLOR);
        btnUnlockPin = createStyledButton("Mở Khóa Thẻ", WARNING_COLOR);

        addActionListeners();
        updateInvoiceTotalLabel();
    }

    private JTextField createStyledTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }
    
    private JTextField createStyledTextFieldSearch(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        // DÙNG LẠI SEGOE UI ĐỂ TEXT TIẾNG VIỆT KHÔNG BỊ LỖI
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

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


    private JButton createIconButton(String icon, Color bgColor) {
        JButton button = new JButton(icon);
        button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(45, 35));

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

    private void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)
        ));
        comboBox.setBackground(Color.WHITE);
    }

    private void styleSpinner(JSpinner spinner) {
        spinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            ((JSpinner.DefaultEditor) editor).getTextField().setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(BORDER_COLOR, 1),
                            BorderFactory.createEmptyBorder(3, 8, 3, 8)
                    )
            );
        }
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(35);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0,0));
        table.setSelectionBackground(new Color(189,195,199));
        table.setSelectionForeground(TEXT_PRIMARY);

        // Body text
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);

        // === HEADER ===
        JTableHeader header = table.getTableHeader();
        DefaultTableCellRenderer headerRenderer =
                (DefaultTableCellRenderer) header.getDefaultRenderer();

        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
        headerRenderer.setFont(new Font("Segoe UI", Font.BOLD, 30));
        headerRenderer.setBackground(PRIMARY_COLOR);
        headerRenderer.setForeground(Color.BLACK);
        header.setPreferredSize(new Dimension(header.getWidth(), 40));

        // === BODY CELL CENTER ===
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        centerRenderer.setForeground(TEXT_PRIMARY);
        centerRenderer.setBackground(Color.WHITE);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private JPanel createCard(String title, JPanel content) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);

        return card;
    }

    // ===================== DATA INIT =====================
    private void initSampleData() {
        allProducts.add(new Product("1", "MH2", "Lốc 3 hộp sữa tươi Vinamilk 200ml", "38,000 vnđ", "Sữa tươi"));
        allProducts.add(new Product("2", "MH3", "Lốc 4 hộp Vinamilk Green Farm", "33,000 vnđ", "Sữa tươi"));
        allProducts.add(new Product("3", "MH4", "Sữa tươi TH True Milk 1L", "38,000 vnđ", "Sữa tươi"));
        allProducts.add(new Product("4", "BQ01", "Bánh quy Cosy", "25,000 vnđ", "Bánh quy"));
        allProducts.add(new Product("5", "BQ02", "Bánh quy Oreo", "15,000 vnđ", "Bánh quy"));
        allProducts.add(new Product("6", "SN01", "Snack Khoai tây O'Star", "10,000 vnđ", "Snack"));
        allProducts.add(new Product("7", "SN02", "Snack Poca tôm hùm", "6,000 vnđ", "Snack"));
        allProducts.add(new Product("8", "NN01", "Coca Cola 330ml", "10,000 vnđ", "Nước ngọt"));
    }

    private void loadTableData(String category) {
        productTableModel.setRowCount(0);
        int stt = 1;
        for (Product p : allProducts) {
            if (category.equals("Tất cả") || p.category.equals(category)) {
                productTableModel.addRow(new Object[]{stt++, p.code, p.name, p.price});
            }
        }
    }

    private String generateNextCustomerCode() {
        int nextId = cardDatabase.size() + 1;
        return String.format("KH%03d", nextId);
    }

    // ===================== ACTION LISTENERS =====================
    private void addActionListeners() {
        cmbFilter.addActionListener(e -> {
            String selectedCategory = cmbFilter.getSelectedItem().toString();
            loadTableData(selectedCategory);
        });

        btnSearch.addActionListener(e -> handleSearch());

        tblProducts.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleProductSelection();
            }
        });

        btnConnect.addActionListener(e -> handleConnect());
        btnReadCard.addActionListener(e -> handleReadCard());
        btnUnlockPin.addActionListener(e -> handleUnlockPin());
        btnChangeCustomerInfo.addActionListener(e -> handleChangeInfo());
        btnChangePIN.addActionListener(e -> handleChangePIN());
        btnAddCash.addActionListener(e -> handleTopUp());
        btnAddToInvoice.addActionListener(e -> addProductToInvoice());
        btnDelete.addActionListener(e -> deleteSelectedInvoiceItem());
        btnPayment.addActionListener(e -> processPayment());
        btnHistory.addActionListener(e -> showHistoryDialog());
    }

    private void handleSearch() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        String selectedCategory = cmbFilter.getSelectedItem().toString();
        productTableModel.setRowCount(0);
        int stt = 1;

        for (Product p : allProducts) {
            if (!selectedCategory.equals("Tất cả") && !p.category.equals(selectedCategory)) {
                continue;
            }
            boolean matchKeyword = p.name.toLowerCase().contains(keyword)
                    || p.code.toLowerCase().contains(keyword);
            if (!keyword.isEmpty() && !matchKeyword) {
                continue;
            }
            productTableModel.addRow(new Object[]{stt++, p.code, p.name, p.price});
        }

        if (productTableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy sản phẩm phù hợp!",
                    "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void handleProductSelection() {
        int selectedRow = tblProducts.getSelectedRow();
        if (selectedRow != -1) {
            txtProductCode.setText(productTableModel.getValueAt(selectedRow, 1).toString());
            txtProductName.setText(productTableModel.getValueAt(selectedRow, 2).toString());
            txtPrice.setText(productTableModel.getValueAt(selectedRow, 3).toString());
        }
    }

    // ===================== CONNECT / CLEAR =====================
    private void handleConnect() {
        if (!isConnected) {
            if (cardService.connect()) {
                // SELECT APPLET
                byte[] selectCmd = {
                        (byte) 0x00, (byte) 0xA4, (byte) 0x04, (byte) 0x00,
                        (byte) 0x06, (byte) 0x11, (byte) 0x22, (byte) 0x33,
                        (byte) 0x44, (byte) 0x55, (byte) 0x01
                };
                String response = cardService.sendAPDU(selectCmd);
                if (response != null && !response.startsWith("ERROR")) {
                    isConnected = true;
                    btnConnect.setText("Ngắt Kết Nối");
                    btnConnect.setBackground(SUCCESS_COLOR);
                    JOptionPane.showMessageDialog(this, "Kết nối thẻ & SELECT APPLET thành công!",
                            "Thành công", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Kết nối được nhưng SELECT APPLET thất bại!\n" + response,
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Lỗi: Không tìm thấy đầu đọc thẻ/Virtual Reader!",
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            cardService.disconnect();
            isConnected = false;
            btnConnect.setText("Kết Nối");
            btnConnect.setBackground(SUCCESS_COLOR);
            clearCustomerInfo();
            JOptionPane.showMessageDialog(this, "Đã ngắt kết nối.",
                    "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void clearCustomerInfo() {
        txtCustomerCode.setText("");
        txtCustomerName.setText("");
        txtAddress.setText("");
        lblAvatarInfoPanel.setIcon(null);
        lblAvatarInfoPanel.setText("Ảnh Đại Diện");
        currentCardInfo = null;
        currentBalance = 0;
        lblBalance.setText("Số dư: 0 vnđ");
    }

    // =====================READ CARD / PIN / INFO =====================
    private void handleReadCard() {
        if (!isConnected) {
            JOptionPane.showMessageDialog(this, "Vui lòng kết nối thẻ trước!");
            return;
        }
        
        setCardLocked(false);

        // 1. Hỏi trạng thái thẻ
        byte status = cardService.getCardStatus();
        // 0x00 = đã khởi tạo & bình thường
        // 0x01 = chưa khởi tạo
        // 0x02 = thẻ bị khóa

        if (status == (byte) 0x02) {
            setCardLocked(true);
            JOptionPane.showMessageDialog(this, "Thẻ đang bị khóa (sai PIN quá 3 lần)!\nVui lòng sử dụng nút 'Mở Khóa Thẻ'.",
                    "Thẻ Bị Khóa", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 2. Yêu cầu nhập PIN
        JPasswordField pf = new JPasswordField();
        int select = JOptionPane.showConfirmDialog(
                this, pf, "Nhập mã PIN", JOptionPane.OK_CANCEL_OPTION
        );
        if (select != JOptionPane.OK_OPTION) return;

        String inputPin = new String(pf.getPassword());

        // 3. Gửi lên thẻ, nhận về số lần còn lại
        int remain = cardService.checkPinWithCounter(inputPin);

        if (remain == -1) {
            JOptionPane.showMessageDialog(this, "Lỗi kiểm tra PIN!");
            return;
        }

        if (remain != 3) { // PIN sai
            if (remain > 0) {
                JOptionPane.showMessageDialog(this,
                        "Sai PIN! Bạn còn " + remain + " lần thử.");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Sai PIN! Thẻ đã bị khóa!");
                setCardLocked(true);
            }
            return;
        }

        // 4. Nếu thẻ chưa khởi tạo -> mở form khởi tạo
        if (status == (byte) 0x01) {
            CardInfo newCard = new CardInfo(generateNextCustomerCode(), inputPin);

            KhoiTaoThe dialog = new KhoiTaoThe(this, newCard, cardService);
            dialog.setVisible(true);

            if (dialog.isSaved()) {
                currentCardInfo = newCard;
                currentCardInfo.isInitialized = true;

                String infoAfterInit = cardService.getCustomerInfo();
                if (infoAfterInit != null) {
                    String[] parts = infoAfterInit.split("\\.");
                    if (parts.length >= 6) {
                        String hoTen = parts[0];
                        String ngaySinhStr = parts[1];
                        String diaChi = parts[2];
                        String gioiTinh = parts[3];
                        String maKH = parts[4];
                        String phone = parts[5];

                        txtCustomerName.setText(hoTen);
                        txtAddress.setText(diaChi);
                        txtCustomerCode.setText(maKH);

                        currentCardInfo.name = hoTen;
                        currentCardInfo.address = diaChi;
                        currentCardInfo.gender = gioiTinh;
                        currentCardInfo.cardId = maKH;
                        currentCardInfo.phone = phone;
                        currentCardInfo.pin = inputPin;
                        try {
                            java.text.SimpleDateFormat sdf =
                                    new java.text.SimpleDateFormat("dd/MM/yyyy");
                            currentCardInfo.birthDate = sdf.parse(ngaySinhStr);
                        } catch (Exception ex) {
                            currentCardInfo.birthDate = null;
                        }
                        refreshBalanceFromCard();
                    }
                }
                
                System.out.println("Đang lấy Public Key để lưu DB...");
                byte[][] keys = cardService.getRawPublicKeyFromCard();
                
                if (keys != null) {
                    boolean dbSuccess = DatabaseHelpers.saveCardInfo(
                            newCard.cardId,      // Mã KH (ví dụ KH003)
                            newCard.name,        // Họ tên
                            keys[0],             // Modulus
                            keys[1]              // Exponent
                    );
                    
                    if (dbSuccess) {
                        System.out.println("-> Đã lưu vào MySQL thành công!");
                    } else {
                        JOptionPane.showMessageDialog(this, 
                            "Lưu vào Database thất bại (Check log)!", 
                            "Cảnh báo Database", JOptionPane.WARNING_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Không lấy được Public Key từ thẻ! Chưa lưu DB.", 
                        "Lỗi Key", JOptionPane.ERROR_MESSAGE);
                }
                
                // Kiểm tra trạng thái avatar
                cardService.checkAvatarStatus();

                // Lấy avatar
                BufferedImage avatar = cardService.getAvatar();
                if (avatar != null) {
                    currentCardInfo.photo = avatar;
                    Image scaled = avatar.getScaledInstance(
                            lblAvatarInfoPanel.getWidth(),
                            lblAvatarInfoPanel.getHeight(),
                            Image.SCALE_SMOOTH
                    );
                    lblAvatarInfoPanel.setIcon(new ImageIcon(scaled));
                }

                JOptionPane.showMessageDialog(this,
                        "Khởi tạo thẻ & tải thông tin thành công!");
                
                if (currentCardInfo != null && currentCardInfo.cardId != null) {
                    loadHistoryFromDB(currentCardInfo.cardId);
                }
            }
            return;
        }

        // 5. status == 0x00: thẻ đã khởi tạo => đọc thông tin
        String info = cardService.getCustomerInfo();
        if (info == null) {
            JOptionPane.showMessageDialog(this, "Không đọc được thông tin!");
            return;
        }

        String[] parts = info.split("\\.");
        if (parts.length >= 6) {
            String hoTen = parts[0];
            String ngaySinhStr = parts[1];
            String diaChi = parts[2];
            String gioiTinh = parts[3];
            String maKH = parts[4];
            String soDT = parts[5];

            txtCustomerName.setText(hoTen);
            txtAddress.setText(diaChi);
            txtCustomerCode.setText(maKH);

            if (currentCardInfo == null) {
                currentCardInfo = new CardInfo(maKH, inputPin);
            }

            currentCardInfo.name = hoTen;
            currentCardInfo.address = diaChi;
            currentCardInfo.gender = gioiTinh;
            currentCardInfo.cardId = maKH;
            currentCardInfo.pin = inputPin;
            currentCardInfo.phone = soDT;
            try {
                java.text.SimpleDateFormat sdf =
                        new java.text.SimpleDateFormat("dd/MM/yyyy");
                currentCardInfo.birthDate = sdf.parse(ngaySinhStr);
            } catch (Exception ex) {
                currentCardInfo.birthDate = null;
            }
        }

        // Avatar
        BufferedImage avatar = cardService.getAvatar();
        if (avatar != null) {
            currentCardInfo.photo = avatar;
            Image scaled = avatar.getScaledInstance(
                    lblAvatarInfoPanel.getWidth(),
                    lblAvatarInfoPanel.getHeight(),
                    Image.SCALE_SMOOTH
            );
            lblAvatarInfoPanel.setIcon(new ImageIcon(scaled));
        }

        JOptionPane.showMessageDialog(this, "Đọc thẻ thành công!");
        refreshBalanceFromCard();
        
        if (currentCardInfo != null && currentCardInfo.cardId != null) {
            loadHistoryFromDB(currentCardInfo.cardId);
        }
    }
    
    private void createLockWarningOverlay() {
        // Panel nền tối, không vẽ tam giác nữa
        lockWarningOverlay = new JPanel(new GridBagLayout());
        lockWarningOverlay.setBackground(new Color(0, 0, 0, 150)); 
        lockWarningOverlay.setVisible(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 0, 0, 0);

        JPanel messagePanel = new JPanel();
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        messagePanel.setBackground(new Color(255, 255, 255, 250));
        messagePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DANGER_COLOR, 3),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        JLabel titleLabel = new JLabel("THẺ BỊ KHÓA");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(DANGER_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel msgLabel = new JLabel("Thẻ đã bị khóa do nhập sai PIN quá 3 lần");
        msgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        msgLabel.setForeground(TEXT_PRIMARY);
        msgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel instructionLabel = new JLabel("Vui lòng sử dụng nút 'Mở Khóa Thẻ' để tiếp tục");
        instructionLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        instructionLabel.setForeground(WARNING_COLOR);
        instructionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        messagePanel.add(titleLabel);
        messagePanel.add(Box.createVerticalStrut(15));
        messagePanel.add(msgLabel);
        messagePanel.add(Box.createVerticalStrut(10));
        messagePanel.add(instructionLabel);

        lockWarningOverlay.add(messagePanel, gbc);
    }
    
    public void setCardLocked(boolean locked) {
        isCardLocked = locked;

        if (lockWarningOverlay == null) {
            createLockWarningOverlay();
        }

        lockWarningOverlay.setVisible(locked);

        // Disable/Enable tất cả components trừ bottom panel
        txtCustomerCode.setEnabled(!locked);
        txtCustomerName.setEnabled(!locked);
        txtAddress.setEnabled(!locked);
        btnChangeCustomerInfo.setEnabled(!locked);
        btnChangePIN.setEnabled(!locked);

        txtProductCode.setEnabled(!locked);
        txtProductName.setEnabled(!locked);
        txtPrice.setEnabled(!locked);
        spnQuantity.setEnabled(!locked);
        btnAddCash.setEnabled(!locked);
        btnAddToInvoice.setEnabled(!locked);

        txtSearch.setEnabled(!locked);
        btnSearch.setEnabled(!locked);
        cmbFilter.setEnabled(!locked);
        tblProducts.setEnabled(!locked);

        tblInvoice.setEnabled(!locked);
        btnPayment.setEnabled(!locked);
        btnDelete.setEnabled(!locked);
        btnHistory.setEnabled(!locked);

        // Bottom panel buttons vẫn enable
        btnConnect.setEnabled(true);
        btnReadCard.setEnabled(true);
        btnUnlockPin.setEnabled(true);
    }

    private void handleUnlockPin() {
        if (!isConnected) {
            JOptionPane.showMessageDialog(this, "Chưa kết nối thẻ!");
            return;
        }

        byte[] cmd = new byte[]{
                (byte) 0x80, (byte) 0x11, 0x00, 0x00, 0x00
        };

        String resp = cardService.sendAPDU(cmd);
        System.out.println("Unlock PIN resp: " + resp);

        boolean ok = false;
        if (resp != null) {
            String clean = resp.trim().toUpperCase().replace(" ", "");
            // Chấp nhận cả "OK" lẫn chuỗi có kết thúc bằng 9000
            if (clean.equals("OK") || clean.endsWith("9000")) {
                ok = true;
            }
        }

        if (ok) {
            setCardLocked(false);
            JOptionPane.showMessageDialog(this,
                    "Mở khóa thẻ thành công!\nVui lòng đọc thẻ lại.",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Mở khóa thẻ thất bại!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }


    private void handleChangeInfo() {
        if (currentCardInfo == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng đọc thẻ trước!");
            return;
        }

        ThayDoiThongTin dlg = new ThayDoiThongTin(this, currentCardInfo, cardService);
        dlg.setVisible(true);

        if (dlg.isInfoUpdated()) {
            // Đọc lại chuỗi thông tin khách hàng
            String info = cardService.getCustomerInfo();
            if (info != null) {
                String[] parts = info.split("\\.");
                if (parts.length >= 6) {
                    currentCardInfo.name = parts[0];
                    currentCardInfo.address = parts[2];
                    currentCardInfo.gender = parts[3];
                    currentCardInfo.cardId = parts[4];
                    currentCardInfo.phone = parts[5];
                }
            }

            // Đọc lại avatar từ thẻ
            BufferedImage avatar = cardService.getAvatar();
            if (avatar != null) {
                currentCardInfo.photo = avatar;
            }

            refreshCustomerPanel();
        }
    }

    private void handleChangePIN() {
        if (currentCardInfo == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng đọc thẻ trước!");
            return;
        }
        DoiPin dlg = new DoiPin(this, currentCardInfo, cardService);
        dlg.setVisible(true);

        if (dlg.isPinChanged()) {
            JOptionPane.showMessageDialog(this, "Bạn đã đổi PIN. Vui lòng nhớ PIN mới!");
        }
    }

    // ===================== TOP UP =====================
    private void handleTopUp() {
        if (!isConnected) {
            JOptionPane.showMessageDialog(this, "Vui lòng kết nối thẻ trước!");
            return;
        }

        // 1. Lấy số dư CŨ từ thẻ
        long oldBalance = cardService.getBalance();
        if (oldBalance < 0) {
            JOptionPane.showMessageDialog(this, "Lỗi đọc số dư thẻ!");
            return;
        }

        Double amountObj = NapTien.showDialog(this);
        if (amountObj == null) return;
        long amount = amountObj.longValue();

        // 2. Tạo Timestamp
        int timestamp = (int) (System.currentTimeMillis() / 1000);

        // 3. Gửi lệnh nạp
        byte[] signature = cardService.topUp(amount, timestamp);

        if (signature == null) {
            JOptionPane.showMessageDialog(this, "Nạp tiền thất bại (Lỗi APDU)!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 4. VERIFY với oldBalance (giá trị TRƯỚC khi nạp)
        boolean isValid = verifyTransactionSignature(
            currentCardInfo.cardId, 
            (byte)0x01,      // TopUp
            (int)amount, 
            timestamp, 
            oldBalance,      // ← PHẢI LÀ GIÁ TRỊ CŨ
            signature
        );

        if (isValid) {
            // Cập nhật giao diện
            currentBalance = oldBalance + amount;
            lblBalance.setText(String.format("Số dư: %,.0f vnđ", (double) currentBalance));

            JOptionPane.showMessageDialog(this,
                    String.format("Nạp tiền thành công!\nRSA Verified: Chữ ký số hợp lệ.\n\nĐã nạp: %,.0f vnđ", (double) amount),
                    "Giao dịch an toàn", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, 
                    "CẢNH BÁO GIẢ MẠO!\nChữ ký số RSA không hợp lệ.\nGiao dịch có thể đã bị can thiệp!", 
                    "Bảo mật", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBalanceLabel() {
        lblBalance.setText(String.format("Số dư: %,.0f vnđ", currentBalance));
    }

    // ===================== INVOICE LOGIC =====================
    public static class PurchaseRecord {
    String customerId;
    String customerName;
    String phone;
    String address;
    Date time;
    double total;
    List<InvoiceItem> items;
    String note;

        public static class InvoiceItem {
            String code;
            String name;
            int quantity;
            double totalPrice;

            public InvoiceItem(String code, String name, int quantity, double totalPrice) {
                this.code = code;
                this.name = name;
                this.quantity = quantity;
                this.totalPrice = totalPrice;
            }
        }

        PurchaseRecord(String customerId, String customerName, String phone, String address, 
                       Date time, double total, List<InvoiceItem> items, String note) {
            this.customerId = customerId;
            this.customerName = customerName;
            this.phone = phone;
            this.address = address;
            this.time = time;
            this.total = total;
            this.items = items;
            this.note = note;
        }
    }
    
    private static class HistoryEntryDTO {
        String time;    // "yyyy-MM-dd HH:mm:ss"
        double total;
        String note;
        java.util.List<HistoryItemDTO> items;
    }

    private static class HistoryItemDTO {
        String code;
        String name;
        int quantity;
        double totalPrice;
    }
    
    private void loadHistoryFromDB(String cardId) {
        purchaseHistory.clear();

        String json = DatabaseHelpers.loadHistoryJson(cardId);
        if (json == null || json.trim().isEmpty()) {
            return;
        }

        try {
            // Tạo Gson
            com.google.gson.Gson gson = new com.google.gson.GsonBuilder().create();

            // JSON trên DB là một mảng: [ {...}, {...}, ... ]
            HistoryEntryDTO[] dtoArray = gson.fromJson(json, HistoryEntryDTO[].class);
            if (dtoArray == null) return;

            java.text.SimpleDateFormat sdf =
                    new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            for (HistoryEntryDTO dto : dtoArray) {
                // Parse time
                java.util.Date time;
                try {
                    time = sdf.parse(dto.time);
                } catch (Exception ex) {
                    time = new java.util.Date();
                }

                // Map lại items
                java.util.List<PurchaseRecord.InvoiceItem> items =
                        new java.util.ArrayList<>();
                if (dto.items != null) {
                    for (HistoryItemDTO itemDto : dto.items) {
                        PurchaseRecord.InvoiceItem it = new PurchaseRecord.InvoiceItem(
                                itemDto.code,
                                itemDto.name,
                                itemDto.quantity,
                                itemDto.totalPrice
                        );
                        items.add(it);
                    }
                }

                String cid   = (currentCardInfo != null) ? currentCardInfo.cardId  : cardId;
                String cname = (currentCardInfo != null) ? currentCardInfo.name    : "";
                String phone = (currentCardInfo != null) ? currentCardInfo.phone   : "";
                String addr  = (currentCardInfo != null) ? currentCardInfo.address : "";

                PurchaseRecord pr = new PurchaseRecord(
                        cid,
                        cname,
                        phone,
                        addr,
                        time,
                        dto.total,
                        items,
                        dto.note
                );

                purchaseHistory.add(pr);
            }
            pruneOldHistory();

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Lỗi khi load history JSON từ DB: " + e.getMessage());
        }
    }

    
    private void addProductToInvoice() {
        String code = txtProductCode.getText().trim();
        String name = txtProductName.getText().trim();
        String priceStr = txtPrice.getText().trim();
        int quantity = (Integer) spnQuantity.getValue();

        if (code.isEmpty() || name.isEmpty() || priceStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm!",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String cleanPrice = priceStr.replace("vnđ", "").replace(",", "").trim();
        try {
            double unitPrice = Double.parseDouble(cleanPrice);
            double totalPrice = unitPrice * quantity;

            int stt = invoiceTableModel.getRowCount() + 1;
            invoiceTableModel.addRow(new Object[]{
                    stt,
                    code,
                    name,
                    quantity,
                    String.format("%,.0f vnđ", totalPrice)
            });

            txtProductCode.setText("");
            txtProductName.setText("");
            txtPrice.setText("");
            spnQuantity.setValue(1);
            updateInvoiceTotalLabel();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Giá không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedInvoiceItem() {
        int selectedRow = tblInvoice.getSelectedRow();
        if (selectedRow != -1) {
            invoiceTableModel.removeRow(selectedRow);
            // cập nhật STT
            for (int i = 0; i < invoiceTableModel.getRowCount(); i++) {
                invoiceTableModel.setValueAt(i + 1, i, 0);
            }
            updateInvoiceTotalLabel();
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn mặt hàng cần xóa!",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void processPayment() {
        if (!isConnected) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng kết nối thẻ và đọc thẻ trước khi thanh toán!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (invoiceTableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Hóa đơn trống!",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double total = calculateInvoiceTotal();
        if (total <= 0) {
            JOptionPane.showMessageDialog(this, "Hóa đơn trống!",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        long oldBalance = cardService.getBalance();
        if (oldBalance < 0) {
             JOptionPane.showMessageDialog(this, "Lỗi đọc số dư thẻ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
             return;
        }

        refreshBalanceFromCard();

        if (currentBalance < total) {
            JOptionPane.showMessageDialog(this,
                    String.format("Số dư không đủ!\nSố dư hiện tại: %,.0f vnđ\nTổng hóa đơn: %,.0f vnđ",
                            currentBalance, total),
                    "Không đủ số dư",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String customerId = txtCustomerCode.getText().trim();
        String customerName = txtCustomerName.getText().trim();
        String address = txtAddress.getText().trim();
        String phone = (currentCardInfo != null && currentCardInfo.phone != null)
                ? currentCardInfo.phone : "";

        HoaDon dialog = new HoaDon(
                this,
                customerId,
                customerName,
                phone,
                address,
                invoiceTableModel,
                total
        );
        dialog.setVisible(true);

        if (!dialog.isConfirmed()) {
            return;
        }

        String note = dialog.getNote();
        long amountVnd = (long) total;
        
        int timestamp = (int) (System.currentTimeMillis() / 1000);
        byte[] signature = cardService.debit(amountVnd, timestamp);
        
        if (signature == null) {
            JOptionPane.showMessageDialog(this, "Thanh toán thất bại trên thẻ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // txType = 0x02 (Quy ước cho Debit trong hàm hash của Applet)
        boolean isValid = verifyTransactionSignature(currentCardInfo.cardId, (byte)0x02, (int)amountVnd, timestamp, oldBalance, signature);

        if (isValid) {
            // --- GIAO DỊCH THÀNH CÔNG ---
            refreshBalanceFromCard();

            // Tạo danh sách item để lưu lịch sử
            java.util.List<PurchaseRecord.InvoiceItem> items = new java.util.ArrayList<>();
            for (int i = 0; i < invoiceTableModel.getRowCount(); i++) {
                String code = invoiceTableModel.getValueAt(i, 1).toString();
                String name = invoiceTableModel.getValueAt(i, 2).toString();
                int quantity = Integer.parseInt(invoiceTableModel.getValueAt(i, 3).toString());
                
                String totalStr = invoiceTableModel.getValueAt(i, 4).toString();
                String clean = totalStr.replace("vnđ", "").replace(",", "").trim();
                double itemTotal = Double.parseDouble(clean);

                items.add(new PurchaseRecord.InvoiceItem(code, name, quantity, itemTotal));
            }

            addPurchaseToHistory(customerId, customerName, phone, address, total, items, note);
            clearInvoice();
            
            // --- LƯU XUỐNG DATABASE ---
            if (currentCardInfo != null) {
                // Lọc lịch sử của riêng thẻ này để lưu
                java.util.List<PurchaseRecord> historyForThisCard = new java.util.ArrayList<>();
                for (PurchaseRecord r : purchaseHistory) {
                    // So sánh cardId
                    if (r.customerId != null && r.customerId.equals(currentCardInfo.cardId)) {
                        historyForThisCard.add(r);
                    }
                }

                String historyJson = convertHistoryToJson(historyForThisCard);
                boolean dbOk = DatabaseHelpers.updateHistory(currentCardInfo.cardId, historyJson);

                if (dbOk) {
                    System.out.println("-> Database: Đã đồng bộ lịch sử.");
                } else {
                    System.err.println("-> Database: Lỗi lưu lịch sử!");
                }
            }

            JOptionPane.showMessageDialog(this, 
                "Thanh toán thành công!\nXác thực RSA: Chữ ký hợp lệ.", 
                "Thành công", JOptionPane.INFORMATION_MESSAGE);

        } else {
            // --- GIAO DỊCH CÓ DẤU HIỆU GIẢ MẠO ---
            JOptionPane.showMessageDialog(this, 
                "CẢNH BÁO: Chữ ký số RSA KHÔNG hợp lệ!\nCó thể thẻ giả hoặc dữ liệu bị can thiệp.", 
                "Lỗi Bảo Mật", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String formatVND(double amount) {
        return String.format("%,.0f vnđ", amount);
    }
    
    // Hàm xác thực chữ ký RSA lấy Public Key từ Database
    private boolean verifyTransactionSignature(String cardId, byte type, int amount, int timestamp, long oldBalance, byte[] signature) {
        try {
            // 1. Lấy Public Key từ Database
            java.security.PublicKey pubKey = thethongminhsieuthi.DatabaseHelpers.getPublicKeyFromDB(cardId);

            if (pubKey == null) {
                JOptionPane.showMessageDialog(this, "Cảnh báo: Không tìm thấy Public Key trong DB!");
                return false;
            }

            // 2. Tái tạo dữ liệu gốc (13 bytes)
            java.nio.ByteBuffer buffer = java.nio.ByteBuffer.allocate(13);
            buffer.put(type);
            buffer.putInt(amount);
            buffer.putInt(timestamp);
            buffer.putInt((int)oldBalance);
            byte[] originalData = buffer.array();

            // *** DEBUG LOG ***
            System.out.println("=== VERIFY TRANSACTION ===");
            System.out.println("Type: 0x" + String.format("%02X", type));
            System.out.println("Amount: " + amount);
            System.out.println("Timestamp: " + timestamp);
            System.out.println("OldBalance: " + oldBalance);
            System.out.print("Original Data (13 bytes): ");
            for (byte b : originalData) {
                System.out.printf("%02X ", b);
            }
            System.out.println();

            // 3. Hash SHA-256 (32 bytes)
            java.security.MessageDigest sha256 = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = sha256.digest(originalData);

            System.out.print("SHA-256 Hash (32 bytes): ");
            for (byte b : hash) {
                System.out.printf("%02X ", b);
            }
            System.out.println();

            // 4. Tạo DigestInfo structure (19 bytes header + 32 bytes hash = 51 bytes)
            byte[] SHA256_HEADER = {
                (byte) 0x30, (byte) 0x31, (byte) 0x30, (byte) 0x0d, (byte) 0x06, (byte) 0x09, 
                (byte) 0x60, (byte) 0x86, (byte) 0x48, (byte) 0x01, (byte) 0x65, (byte) 0x03, 
                (byte) 0x04, (byte) 0x02, (byte) 0x01, (byte) 0x05, (byte) 0x00, (byte) 0x04, (byte) 0x20
            };

            byte[] digestInfo = new byte[51]; // 19 + 32
            System.arraycopy(SHA256_HEADER, 0, digestInfo, 0, 19);
            System.arraycopy(hash, 0, digestInfo, 19, 32);

            System.out.print("DigestInfo (51 bytes): ");
            for (int i = 0; i < digestInfo.length; i++) {
                System.out.printf("%02X ", digestInfo[i]);
            }
            System.out.println();

            // 5. Decrypt signature bằng Public Key
            javax.crypto.Cipher rsaCipher = javax.crypto.Cipher.getInstance("RSA/ECB/PKCS1Padding");
            rsaCipher.init(javax.crypto.Cipher.DECRYPT_MODE, pubKey);
            byte[] decrypted = rsaCipher.doFinal(signature);

            System.out.print("Decrypted Signature (" + decrypted.length + " bytes): ");
            for (int i = 0; i < Math.min(decrypted.length, 51); i++) {
                System.out.printf("%02X ", decrypted[i]);
            }
            System.out.println();

            // 6. So sánh DigestInfo
            boolean result = java.util.Arrays.equals(digestInfo, decrypted);

            System.out.println("VERIFY RESULT: " + result);
            System.out.println("==========================");

            return result;

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("EXCEPTION: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Lỗi xác thực RSA: " + e.getMessage());
            return false;
        }
    }

    private void refreshBalanceFromCard() {
        if (!isConnected || cardService == null) return;

        long bal = cardService.getBalance();
        if (bal < 0) {
            lblBalance.setText("Số dư: ? vnđ");
        } else {
            currentBalance = bal;
            lblBalance.setText("Số dư: " + formatVND(currentBalance));
        }
    }

    private void clearInvoice() {
        invoiceTableModel.setRowCount(0);
        txtProductCode.setText("");
        txtProductName.setText("");
        txtPrice.setText("");
        spnQuantity.setValue(1);
        updateInvoiceTotalLabel();
    }
    
    private void addPurchaseToHistory(String customerId, String customerName, String phone, 
                                  String address, double total, 
                                  List<PurchaseRecord.InvoiceItem> items, String note) {
        if (customerId == null || customerId.isEmpty()) customerId = "(không rõ)";
        if (customerName == null || customerName.isEmpty()) customerName = "(không rõ)";
        if (phone == null) phone = "";
        if (address == null) address = "";

        purchaseHistory.add(new PurchaseRecord(customerId, customerName, phone, address, 
                                              new Date(), total, items, note));
        pruneOldHistory();
    }

    private void pruneOldHistory() {
        long now = System.currentTimeMillis();
        long threeDaysMillis = 3L * 24 * 60 * 60 * 1000;
        purchaseHistory.removeIf(r -> r.time.getTime() < now - threeDaysMillis);
    }

    private void showHistoryDialog() {
        pruneOldHistory();
        LichSu dialog = new LichSu(this, purchaseHistory);
        dialog.setVisible(true);
    }
    
    // Hàm chuyển List<PurchaseRecord> sang chuỗi JSON đơn giản để lưu DB
    private String convertHistoryToJson(java.util.List<PurchaseRecord> history) {
        java.util.List<HistoryEntryDTO> dtoList = new java.util.ArrayList<>();

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        for (PurchaseRecord r : history) {
            HistoryEntryDTO dto = new HistoryEntryDTO();
            dto.time  = sdf.format(r.time);
            dto.total = r.total;
            dto.note  = (r.note == null) ? "" : r.note;
            dto.items = new java.util.ArrayList<>();

            if (r.items != null) {
                for (PurchaseRecord.InvoiceItem it : r.items) {
                    HistoryItemDTO itemDto = new HistoryItemDTO();
                    itemDto.code       = it.code;
                    itemDto.name       = it.name;
                    itemDto.quantity   = it.quantity;
                    itemDto.totalPrice = it.totalPrice;
                    dto.items.add(itemDto);
                }
            }

            dtoList.add(dto);
        }

        Gson gson = new GsonBuilder().create();
        return gson.toJson(dtoList);
    }
    
    private double calculateInvoiceTotal() {
        double total = 0;
        for (int i = 0; i < invoiceTableModel.getRowCount(); i++) {
            String totalStr = invoiceTableModel.getValueAt(i, 4).toString();
            String clean = totalStr.replace("vnđ", "").replace(",", "").trim();
            try {
                total += Double.parseDouble(clean);
            } catch (NumberFormatException ignore) {}
        }
        return total;
    }

    private void updateInvoiceTotalLabel() {
        double total = calculateInvoiceTotal();
        lblExpectedTotal.setText("Tổng tiền dự kiến: " + formatVND(total));
    }

    private void refreshCustomerPanel() {
        if (currentCardInfo == null) {
            txtCustomerName.setText("");
            txtAddress.setText("");
            txtCustomerCode.setText("");
            lblAvatarInfoPanel.setIcon(null);
            lblAvatarInfoPanel.setText("Ảnh Đại Diện");
            return;
        }

        txtCustomerName.setText(currentCardInfo.name);
        txtAddress.setText(currentCardInfo.address);
        txtCustomerCode.setText(currentCardInfo.cardId);

        if (currentCardInfo.photo != null) {
            Image scaled = currentCardInfo.photo.getScaledInstance(
                    lblAvatarInfoPanel.getWidth(),
                    lblAvatarInfoPanel.getHeight(),
                    Image.SCALE_SMOOTH
            );
            lblAvatarInfoPanel.setIcon(new ImageIcon(scaled));
            lblAvatarInfoPanel.setText("");
        } else {
            lblAvatarInfoPanel.setIcon(null);
            lblAvatarInfoPanel.setText("Ảnh Đại Diện");
        }
    }

    // ===================== LAYOUT =====================
    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Thẻ Thông Minh Quản Lý Siêu Thị", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(TEXT_PRIMARY);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(CARD_COLOR);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        topBar.add(title, BorderLayout.WEST);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel leftPanel = createLeftPanel();
        leftPanel.setPreferredSize(new Dimension(350, 0));
        JPanel rightPanel = createRightPanel();

        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        JPanel bottomPanel = createBottomPanel();

        JScrollPane scroll = new JScrollPane(mainPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(topBar, BorderLayout.NORTH);
        
        JLayeredPane layeredPane = new JLayeredPane();

        if (lockWarningOverlay == null) {
            createLockWarningOverlay();
        }

        layeredPane.setPreferredSize(new Dimension(1000, 600)); 
        scroll.setBounds(0, 0, 1000, 600);
        lockWarningOverlay.setBounds(0, 0, 1000, 600);

        layeredPane.add(scroll, JLayeredPane.DEFAULT_LAYER);
        layeredPane.add(lockWarningOverlay, JLayeredPane.PALETTE_LAYER);

        layeredPane.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                Dimension size = layeredPane.getSize();
                scroll.setBounds(0, 0, size.width, size.height);
                lockWarningOverlay.setBounds(0, 0, size.width, size.height);
            }
        });

        add(layeredPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }


    private JPanel createLeftPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BACKGROUND_COLOR);

        // Customer Card
        JPanel customerContent = new JPanel(new GridBagLayout());
        customerContent.setBackground(CARD_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Avatar
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        customerContent.add(lblAvatarInfoPanel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        customerContent.add(new JLabel("Mã KH:"), gbc);
        gbc.gridx = 1;
        customerContent.add(txtCustomerCode, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        customerContent.add(new JLabel("Họ tên:"), gbc);
        gbc.gridx = 1;
        customerContent.add(txtCustomerName, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        customerContent.add(new JLabel("Địa chỉ:"), gbc);
        gbc.gridx = 1;
        customerContent.add(txtAddress, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        btnPanel.setBackground(CARD_COLOR);
        btnPanel.add(btnChangeCustomerInfo);
        btnPanel.add(btnChangePIN);
        customerContent.add(btnPanel, gbc);

        JPanel customerCard = createCard("Thông Tin Khách Hàng", customerContent);
        panel.add(customerCard);
        panel.add(Box.createVerticalStrut(15));

        // Product selection card
        JPanel productContent = new JPanel(new GridBagLayout());
        productContent.setBackground(CARD_COLOR);
        gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        productContent.add(new JLabel("Mã hàng:"), gbc);
        gbc.gridx = 1;
        productContent.add(txtProductCode, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        productContent.add(new JLabel("Tên hàng:"), gbc);
        gbc.gridx = 1;
        productContent.add(txtProductName, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        productContent.add(new JLabel("Giá:"), gbc);
        gbc.gridx = 1;
        productContent.add(txtPrice, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        productContent.add(new JLabel("Số lượng:"), gbc);
        gbc.gridx = 1;
        productContent.add(spnQuantity, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        JPanel productBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        productBtnPanel.setBackground(CARD_COLOR);
        productBtnPanel.add(btnAddCash);
        productBtnPanel.add(btnAddToInvoice);
        productContent.add(productBtnPanel, gbc);

        gbc.gridy++;
        productContent.add(lblBalance, gbc);

        JPanel productCard = createCard("Sản Phẩm Được Chọn", productContent);
        panel.add(productCard);

        return panel;
    }

    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(BACKGROUND_COLOR);

        // Product search card
        JPanel searchContent = new JPanel(new BorderLayout(10, 10));
        searchContent.setBackground(CARD_COLOR);

        JPanel searchTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchTop.setBackground(CARD_COLOR);
        searchTop.add(new JLabel("Tìm kiếm:"));
        searchTop.add(txtSearch);
        searchTop.add(btnSearch);
        searchTop.add(new JLabel("Danh mục:"));
        searchTop.add(cmbFilter);

        JScrollPane productScroll = new JScrollPane(tblProducts);
        productScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        productScroll.setPreferredSize(new Dimension(0, 220));

        searchContent.add(searchTop, BorderLayout.NORTH);
        searchContent.add(productScroll, BorderLayout.CENTER);

        JPanel searchCard = createCard("Danh Sách Sản Phẩm", searchContent);

        // Invoice card
        JPanel invoiceContent = new JPanel(new BorderLayout(10, 10));
        invoiceContent.setBackground(CARD_COLOR);

        JScrollPane invoiceScroll = new JScrollPane(tblInvoice);
        invoiceScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        JPanel summaryPanel = new JPanel(new BorderLayout());
        summaryPanel.setBackground(CARD_COLOR);
        summaryPanel.add(lblExpectedTotal, BorderLayout.WEST);
        
        JPanel invoiceBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        invoiceBtnPanel.setBackground(CARD_COLOR);
        invoiceBtnPanel.add(btnHistory);
        invoiceBtnPanel.add(btnPayment);
        invoiceBtnPanel.add(btnDelete);
        
        JPanel bottomInvoice = new JPanel();
        bottomInvoice.setLayout(new BoxLayout(bottomInvoice, BoxLayout.Y_AXIS));
        bottomInvoice.setBackground(CARD_COLOR);
        bottomInvoice.add(summaryPanel);
        bottomInvoice.add(Box.createVerticalStrut(5));
        bottomInvoice.add(invoiceBtnPanel);

        invoiceContent.add(invoiceScroll, BorderLayout.CENTER);
        invoiceContent.add(bottomInvoice, BorderLayout.SOUTH);

        JPanel invoiceCard = createCard("Hóa Đơn", invoiceContent);

        panel.add(searchCard, BorderLayout.NORTH);
        panel.add(invoiceCard, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftButtons.setBackground(CARD_COLOR);
        leftButtons.add(btnConnect);
        leftButtons.add(btnReadCard);
        leftButtons.add(btnUnlockPin);

        panel.add(leftButtons, BorderLayout.WEST);

        return panel;
    }

    // ===================== MAIN =====================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            TheThongMinhSieuThi frame = new TheThongMinhSieuThi();
            frame.setVisible(true);
        });
    }
}

