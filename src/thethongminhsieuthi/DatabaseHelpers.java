/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package thethongminhsieuthi;

/**
 *
 * @author Admin
 */
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.Properties;

public class DatabaseHelpers {
    // Cấu hình kết nối
    private static String URL;
    private static String USER;
    private static String PASS; 
    
    static {
        loadConfig();
    }
    
    private static void loadConfig() {
        Properties props = new Properties();
        InputStream input = null;
        
        try {
            // Cách 1: Đọc từ file trong project root
            input = new FileInputStream("config.properties");
            
            // Hoặc Cách 2: Đọc từ classpath (nếu file nằm trong src)
            // input = DatabaseHelpers.class.getClassLoader().getResourceAsStream("config.properties");
            
            props.load(input);
            
            URL = props.getProperty("db.url");
            USER = props.getProperty("db.user");
            PASS = props.getProperty("db.password");
            
            System.out.println("✓ Đã load config thành công!");
            
        } catch (IOException e) {
            System.err.println("✗ Lỗi khi đọc file config.properties!");
            e.printStackTrace();
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static Connection getConnection() throws SQLException {
        if (URL == null || USER == null || PASS == null) {
            throw new SQLException("Thông tin kết nối database chưa được cấu hình!");
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // 1. Lưu thông tin thẻ và Public Key vào DB (Dùng khi khởi tạo thẻ)
    public static boolean saveCardInfo(String cardId, String fullname, byte[] modulus, byte[] exponent) {
        String sql = "INSERT INTO user (card_id, fullname, public_key_modulus, public_key_exponent) VALUES (?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE fullname=?, public_key_modulus=?, public_key_exponent=?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String modHex = bytesToHex(modulus);
            String expHex = bytesToHex(exponent);

            pstmt.setString(1, cardId);
            pstmt.setString(2, fullname);
            pstmt.setString(3, modHex);
            pstmt.setString(4, expHex);
            
            // Phần update nếu trùng ID
            pstmt.setString(5, fullname);
            pstmt.setString(6, modHex);
            pstmt.setString(7, expHex);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 2. Lấy Public Key từ DB dựa vào Card ID (Dùng khi Verify)
    public static PublicKey getPublicKeyFromDB(String cardId) {
        String sql = "SELECT public_key_modulus, public_key_exponent FROM user WHERE card_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, cardId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String modHex = rs.getString("public_key_modulus");
                String expHex = rs.getString("public_key_exponent");

                // Chuyển Hex String về BigInteger
                BigInteger modulus = new BigInteger(modHex, 16);
                BigInteger exponent = new BigInteger(expHex, 16);

                // Tạo lại PublicKey object
                RSAPublicKeySpec spec = new RSAPublicKeySpec(modulus, exponent);
                KeyFactory factory = KeyFactory.getInstance("RSA");
                return factory.generatePublic(spec);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public static boolean updateFullname(String cardId, String newName) {
        String sql = "UPDATE user SET fullname = ? WHERE card_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newName);
            pstmt.setString(2, cardId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 2. Hàm cập nhật Lịch sử (Dùng khi thanh toán xong)
    public static boolean updateHistory(String cardId, String historyJson) {
        String sql = "UPDATE user SET history = ? WHERE card_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, historyJson);
            pstmt.setString(2, cardId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static String loadHistoryJson(String cardId) {
        String sql = "SELECT history FROM `user` WHERE card_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, cardId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("history");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Hàm phụ trợ chuyển byte[] sang Hex String
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }
}

