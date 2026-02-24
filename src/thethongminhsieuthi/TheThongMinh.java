/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package thethongminhsieuthi;

/**
 *
 * @author Admin
 */
import java.util.List;
import javax.smartcardio.*;
import javax.swing.JOptionPane;
import java.nio.charset.StandardCharsets;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.awt.Graphics2D;
public class TheThongMinh {
   
    private CardTerminal terminal;
    private Card card;
    private CardChannel channel;
   
    public TheThongMinh() {
    }
    // Kết nối 
    public boolean connect() {
        try {
            //Lấy danh sách các thiết bị đọc thẻ
            TerminalFactory factory = TerminalFactory.getDefault();
            List<CardTerminal> terminals = factory.terminals().list();
            if (terminals.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Lỗi: Không tìm thấy đầu đọc thẻ nào!");
                return false;
            }
            // Tạo mảng tên để đưa vào hộp thoại chọn
            String[] terminalNames = new String[terminals.size()];
            for (int i = 0; i < terminals.size(); i++) {
                terminalNames[i] = terminals.get(i).getName();
            }
            //  Hiển thị hộp thoại cho người dùng chọn
            String selectedName = (String) JOptionPane.showInputDialog(
                    null,
                    "Chọn thiết bị đầu đọc:",
                    "Kết nối thẻ",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    terminalNames,
                    terminalNames[0]);
            // Nếu người dùng bấm Cancel hoặc tắt hộp thoại
            if (selectedName == null) {
                return false; // Hủy kết nối
            }
            //Tìm lại đối tượng Terminal dựa trên tên đã chọn
            terminal = null;
            for (CardTerminal t : terminals) {
                if (t.getName().equals(selectedName)) {
                    terminal = t;
                    break;
                }
            }
            if (terminal == null) return false;
            // Kiểm tra thẻ và kết nối
            System.out.println("Đang kết nối tới: " + terminal.getName());
            if (!terminal.isCardPresent()) {
                JOptionPane.showMessageDialog(null, "Lỗi: Không có thẻ trong thiết bị: " + terminal.getName());
                return false;
            }
            // Kết nối với thẻ
            card = terminal.connect("*");
            channel = card.getBasicChannel();
            System.out.println("Đã kết nối thành công!");
            System.out.println("ATR: " + bytesToHex(card.getATR().getBytes()));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi kết nối PC/SC: " + e.getMessage());
            return false;
        }
    }
    //Ngắt kết nối
    public void disconnect() {
        try {
            if (card != null) {
                card.disconnect(false); // false = không reset thẻ
            }
        } catch (CardException e) {
            e.printStackTrace();
        }
    }
    //Gửi lệnh APDU và nhận phản hồi
    public String sendAPDU(byte[] commandBytes) {
        if (channel == null) return "ERROR: No Connection";
        try {
            // Chuyển mảng byte thô sang đối tượng CommandAPDU của thư viện
            int cla = commandBytes[0] & 0xFF;
            int ins = commandBytes[1] & 0xFF;
            int p1 = commandBytes[2] & 0xFF;
            int p2 = commandBytes[3] & 0xFF;
           
            CommandAPDU command;
           
            // Nếu chỉ có Header (5 byte: CLA INS P1 P2 Le)
            if (commandBytes.length == 5) {
                 int le = commandBytes[4] & 0xFF;
                 command = new CommandAPDU(cla, ins, p1, p2, le);
            }
            // Nếu có Data gửi đi (CLA INS P1 P2 Lc Data...)
            else if (commandBytes.length > 5) {
                int lc = commandBytes[4] & 0xFF;
                byte[] data = new byte[lc];
                System.arraycopy(commandBytes, 5, data, 0, lc);
               
                // Kiểm tra xem cuối cùng có Le không
                if (commandBytes.length > 5 + lc) {
                    int le = commandBytes[commandBytes.length - 1] & 0xFF;
                    command = new CommandAPDU(cla, ins, p1, p2, data, le);
                } else {
                    command = new CommandAPDU(cla, ins, p1, p2, data);
                }
            } else {
                // Lệnh 4 byte
                command = new CommandAPDU(cla, ins, p1, p2);
            }
            System.out.println("Gửi lệnh: " + bytesToHex(command.getBytes()));
            // Gửi lệnh đi
            ResponseAPDU response = channel.transmit(command);
           
            // Lấy kết quả
            int sw = response.getSW();
            byte[] dataOut = response.getData();
           
            System.out.println("Nhận về (SW=" + Integer.toHexString(sw) + "): " + bytesToHex(dataOut));
            // Kiểm tra trạng thái thành công (9000)
            if (sw == 0x9000) {
                if (dataOut.length > 0) {
                    return new String(dataOut); // Trả về text nếu có dữ liệu
                }
                return "OK";
            } else {
                return "ERROR: " + Integer.toHexString(sw);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "EXCEPTION: " + e.getMessage();
        }
    }
   
    //Khởi tạo thông tin khách hàng (INS_INIT_CUSTOMER = 0x10)
    public boolean initCustomerInfo(String hoten, String ngaysinh, String diachi, String gioitinh, String makhachhang, String phone, String pin) {
        // Chuẩn bị dữ liệu:
        String dataStr = hoten + "." + ngaysinh + "." + diachi + "." + gioitinh + "." + makhachhang + "." + phone + "." + pin;
        byte[] data = dataStr.getBytes(StandardCharsets.UTF_8);
       
        byte[] cmd = {(byte)0x80, (byte)0x10, (byte)0x00, (byte)0x00}; // Header
       
        return sendAPDUCheckSuccess(cmd, data);
    }
    // Lấy thông tin khách hàng (INS_GETINFO = 0x13)
    public String getCustomerInfo() {
        byte[] cmd = {(byte)0x80, (byte)0x13, (byte)0x00, (byte)0x00};
        String result = sendAPDUGetData(cmd);
        if (result != null && result.startsWith("ERROR: 6300")) {
            // 0x6300 = PIN verification required
            JOptionPane.showMessageDialog(null, "Yêu cầu xác thực PIN trước khi đọc thông tin!");
            return null;
        }
        return result;
    }
   
    public byte getCardStatus() {
        if (channel == null) return (byte)0x7F;
        try {
            CommandAPDU cmd = new CommandAPDU(0x80, 0x18, 0x00, 0x00, 1);
            System.out.println("Gửi lệnh CHECK_CARD: " + bytesToHex(cmd.getBytes()));
            ResponseAPDU resp = channel.transmit(cmd);
            int sw = resp.getSW();
            byte[] data = resp.getData();
            System.out.println("Nhận về (SW=" + Integer.toHexString(sw) + "): " + bytesToHex(data));
            if (sw == 0x9000 && data.length > 0) {
                return data[0]; // 00 / 01 / 02 như định nghĩa ở applet
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return (byte)0x7F; // lỗi
    }
   
    public boolean checkCard() {
        byte s = getCardStatus();
        return (s == 0x00); // chỉ true khi đã init & không khóa
    }
   
    // Đọc số dư từ thẻ
    public long getBalance() {
        if (channel == null) {
            System.err.println("Channel is null, chưa connect thẻ.");
            return -1;
        }
        try {
            byte[] cmd = new byte[] {
                (byte)0x80, (byte)0x24, 0x00, 0x00, 0x00 // INS_GET_BALANCE
            };
            ResponseAPDU resp = channel.transmit(new CommandAPDU(cmd));
            if (resp.getSW() == 0x6300) {
                JOptionPane.showMessageDialog(null, "Yêu cầu xác thực PIN trước khi đọc số dư!");
                return -1;
            }
            if (resp.getSW() != 0x9000) return -1;
            byte[] data = resp.getData();
            if (data.length < 4) return -1;
            int val = ((data[0] & 0xFF) << 24) |
                      ((data[1] & 0xFF) << 16) |
                      ((data[2] & 0xFF) << 8) |
                      (data[3] & 0xFF);
            return (long) val;
        } catch (javax.smartcardio.CardException e) {
            e.printStackTrace();
            return -1;
        }
    }
    // --- NẠP TIỀN (Trả về chữ ký RSA) ---
    public byte[] topUp(long amount, int timestamp) {
        if (channel == null) return null;
        try {
            int val = (int) amount;
            byte[] data = new byte[8];
            
            // Ghi Amount (4 byte)
            data[0] = (byte)(val >>> 24);
            data[1] = (byte)(val >>> 16);
            data[2] = (byte)(val >>> 8);
            data[3] = (byte)(val);
            
            // Ghi Timestamp (4 byte)
            data[4] = (byte)(timestamp >>> 24);
            data[5] = (byte)(timestamp >>> 16);
            data[6] = (byte)(timestamp >>> 8);
            data[7] = (byte)(timestamp);
            
            byte[] cmd = new byte[] {
                (byte)0x80, (byte)0x25, 0x00, 0x00, 0x08 // INS_TOP_UP
            };
            
            CommandAPDU fullCmd = new CommandAPDU(cmd[0], cmd[1], cmd[2], cmd[3], data);
            ResponseAPDU resp = channel.transmit(fullCmd);
            
            if (resp.getSW() == 0x9000) {
                return resp.getData(); // Trả về Chữ ký (Signature)
            } else {
                return null; // Lỗi
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    // --- THANH TOÁN (Trả về chữ ký RSA) ---
    public byte[] debit(long amount, int timestamp) {
        if (channel == null) return null;
        try {
            int val = (int) amount;
            byte[] data = new byte[8];
            
            // Amount
            data[0] = (byte)(val >>> 24);
            data[1] = (byte)(val >>> 16);
            data[2] = (byte)(val >>> 8);
            data[3] = (byte)(val);
            
            // Timestamp
            data[4] = (byte)(timestamp >>> 24);
            data[5] = (byte)(timestamp >>> 16);
            data[6] = (byte)(timestamp >>> 8);
            data[7] = (byte)(timestamp);
            
            byte[] cmd = new byte[] {
                (byte)0x80, (byte)0x26, 0x00, 0x00, 0x08 // INS_DEBIT
            };
            
            CommandAPDU fullCmd = new CommandAPDU(cmd[0], cmd[1], cmd[2], cmd[3], data);
            ResponseAPDU resp = channel.transmit(fullCmd);
            
            if (resp.getSW() == 0x9000) {
                return resp.getData(); // Trả về Chữ ký
            } else {
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public void checkAvatarStatus() {
        if (channel == null) {
            System.out.println("Channel is null");
            return;
        }
        try {
            CommandAPDU cmd = new CommandAPDU(0x80, 0x28, 0x00, 0x00, 6);
            ResponseAPDU resp = channel.transmit(cmd);

            if (resp.getSW() == 0x9000) {
                byte[] data = resp.getData();
                if (data.length >= 6) {
                    int lenPlain = ((data[0] & 0xFF) << 8) | (data[1] & 0xFF);
                    int lenEnc   = ((data[2] & 0xFF) << 8) | (data[3] & 0xFF);
                    boolean init = data[4] == 0x01;
                    boolean pinOk = data[5] == 0x01;

                    System.out.println("=== AVATAR STATUS ===");
                    System.out.println("len_avatar_plain: " + lenPlain);
                    System.out.println("len_avatar (encrypted): " + lenEnc);
                    System.out.println("initialized: " + init);
                    System.out.println("pin_verified: " + pinOk);
                    System.out.println("====================");
                }
            } else {
                System.out.println("Check status failed: " + Integer.toHexString(resp.getSW()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public BufferedImage getAvatar() {
        if (channel == null) {
            System.out.println("ERROR: Channel is null");
            return null;
        }

        // Kiểm tra trạng thái trước
        System.out.println("\n=== BEFORE GET_AVATAR ===");
        checkAvatarStatus();

        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            int offset = 0;

            while (true) {
                int p1 = (offset >> 8) & 0xFF;
                int p2 = offset & 0xFF;

                CommandAPDU cmd = new CommandAPDU(0x80, 0x22, p1, p2, 0xFF);

                System.out.println("GET_AVATAR at offset " + offset + " (P1=" + 
                                 String.format("%02X", p1) + " P2=" + 
                                 String.format("%02X", p2) + ")");

                ResponseAPDU resp = channel.transmit(cmd);
                int sw = resp.getSW();

                System.out.println("Response SW: " + Integer.toHexString(sw));

                if (sw == 0x6A88) {
                    System.out.println("ERROR: Thẻ chưa có avatar (SW_REFERENCE_DATA_NOT_FOUND)");
                    return null;
                }

                if (sw == 0x6984) {
                    System.out.println("ERROR: Lỗi giải mã avatar (SW_DATA_INVALID)");
                    return null;
                }

                if (sw == 0x6300) {
                    System.out.println("ERROR: Cần xác thực PIN");
                    JOptionPane.showMessageDialog(null, 
                        "Vui lòng xác thực PIN trước khi đọc avatar!");
                    return null;
                }

                if (sw == 0x6F00) {
                    System.out.println("ERROR: SW_UNKNOWN - có exception trong applet");
                    return null;
                }

                // Kiểm tra các SW khác
                if ((sw & 0xFF00) == 0x6F00) {
                    int reason = sw & 0xFF;
                    System.out.println("ERROR: CryptoException reason=" + reason);
                    return null;
                }

                if ((sw & 0xFF00) == 0x6C00) {
                    int reason = sw & 0xFF;
                    System.out.println("ERROR: CommitAvatar CryptoException reason=" + reason);
                    return null;
                }

                if (sw != 0x9000) {
                    System.out.println("ERROR: Unknown SW=" + Integer.toHexString(sw));
                    break;
                }

                byte[] chunk = resp.getData();
                System.out.println("Received " + chunk.length + " bytes");

                if (chunk.length == 0) {
                    System.out.println("Empty chunk, stopping");
                    break;
                }

                baos.write(chunk);

                if (chunk.length < 0xFF) {
                    System.out.println("Last chunk (< 255 bytes), stopping");
                    break;
                }

                offset += chunk.length;

                if (offset > 10000) {
                    System.out.println("ERROR: Exceeded 10KB limit");
                    break;
                }
            }

            byte[] imgBytes = baos.toByteArray();
            System.out.println("Total received: " + imgBytes.length + " bytes");

            if (imgBytes.length == 0) {
                System.out.println("ERROR: No image data");
                return null;
            }

            // Debug In header JPEG
            System.out.print("JPEG header: ");
            for (int i = 0; i < Math.min(10, imgBytes.length); i++) {
                System.out.printf("%02X ", imgBytes[i]);
            }
            System.out.println();

            // Kiểm tra JPEG signature
            if (imgBytes.length < 2 || 
                (imgBytes[0] & 0xFF) != 0xFF || 
                (imgBytes[1] & 0xFF) != 0xD8) {
                System.out.println("ERROR: Not a valid JPEG (missing FF D8 header)");
                return null;
            }

            ByteArrayInputStream bais = new ByteArrayInputStream(imgBytes);
            BufferedImage result = ImageIO.read(bais);

            if (result == null) {
                System.out.println("ERROR: ImageIO.read() returned null");
            } else {
                System.out.println("SUCCESS: Decoded image " 
                    + result.getWidth() + "x" + result.getHeight());
            }

            return result;

        } catch (Exception e) {
            System.out.println("EXCEPTION in getAvatar: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    public boolean sendAvatar(BufferedImage img) {
        if (channel == null || img == null) {
            System.out.println("ERROR: channel or image is null");
            return false;
        }

        try {
            // Resize ảnh
            int w = 120;
            int h = 160;
            BufferedImage scaled = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = scaled.createGraphics();
            g2.drawImage(img, 0, 0, w, h, null);
            g2.dispose();

            // Encode JPEG
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(scaled, "jpg", baos);
            byte[] data = baos.toByteArray();
            System.out.println("Avatar size after resize+JPEG: " + data.length + " bytes");

            // Gửi từng chunk
            int offset = 0;
            int chunkSize = 200; // Chunk size

            while (offset < data.length) {
                int chunk = Math.min(chunkSize, data.length - offset);
                byte[] header = {
                    (byte)0x80, (byte)0x21,
                    (byte)((offset >> 8) & 0xFF),
                    (byte)(offset & 0xFF)
                };

                byte[] part = new byte[chunk];
                System.arraycopy(data, offset, part, 0, chunk);

                System.out.println("Sending chunk at offset " + offset + ", size=" + chunk);
                boolean ok = sendAPDUCheckSuccess(header, part);

                if (!ok) {
                    System.out.println("ERROR: Failed to send chunk at offset " + offset);
                    return false;
                }

                offset += chunk;
            }

            System.out.println("All chunks sent successfully. Total: " + data.length + " bytes");
            System.out.println("Now committing avatar...");

            // Commit avatar
            byte[] cmdCommit = { (byte)0x80, (byte)0x27, 0x00, 0x00 };

            try {
                CommandAPDU cmd = new CommandAPDU(cmdCommit[0], cmdCommit[1], 
                                                 cmdCommit[2], cmdCommit[3]);
                ResponseAPDU resp = channel.transmit(cmd);
                int sw = resp.getSW();

                System.out.println("COMMIT_AVATAR response: SW=" + Integer.toHexString(sw));

                if (sw == 0x9000) {
                    System.out.println("Avatar committed successfully!");
                    return true;
                }

                // Decode error
                if (sw == 0x6300) {
                    System.out.println("ERROR: PIN verification required");
                    return false;
                }

                if (sw == 0x6A88) {
                    System.out.println("ERROR: No avatar data to commit");
                    return false;
                }

                if ((sw & 0xFF00) == 0x6C00) {
                    int reason = sw & 0xFF;
                    System.out.println("ERROR: CryptoException in commitAvatar, reason=" + reason);
                    System.out.println("CryptoException meanings:");
                    System.out.println("  1 = ILLEGAL_VALUE");
                    System.out.println("  2 = UNINITIALIZED_KEY");
                    System.out.println("  3 = NO_SUCH_ALGORITHM");
                    System.out.println("  4 = INVALID_INIT");
                    System.out.println("  5 = ILLEGAL_USE");
                    return false;
                }

                if (sw == 0x6F00) {
                    System.out.println("ERROR: Unknown error (SW_UNKNOWN)");
                    return false;
                }

                System.out.println("ERROR: Unknown SW=" + Integer.toHexString(sw));
                return false;

            } catch (CardException e) {
                System.out.println("CardException during commit: " + e.getMessage());
                e.printStackTrace();
                return false;
            }

        } catch (Exception e) {
            System.out.println("Exception in sendAvatar: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    public boolean sendAPDUCheckSuccess(byte[] header, byte[] data) {
        if (channel == null) return false;
        try {
            // Chuyển byte sang int (để tránh lỗi số âm trong Java)
            int cla = header[0] & 0xFF;
            int ins = header[1] & 0xFF;
            int p1 = header[2] & 0xFF;
            int p2 = header[3] & 0xFF;
            CommandAPDU command;
           
            if (data != null && data.length > 0) {
                // Nếu có dữ liệu gửi đi (Lc tự động tính)
                command = new CommandAPDU(cla, ins, p1, p2, data);
            } else {
                command = new CommandAPDU(cla, ins, p1, p2);
            }
            // Gửi lệnh
            ResponseAPDU response = channel.transmit(command);
          
            if (response.getSW() == 0x9000) {
                return true;
            } else {
                System.out.println("Lỗi APDU: " + Integer.toHexString(response.getSW()));
                return false;
            }
        } catch (CardException e) {
            e.printStackTrace();
            return false;
        }
    }
   
    public String sendAPDUGetData(byte[] header) {
        if (channel == null) return null;
        try {
            int cla = header[0] & 0xFF;
            int ins = header[1] & 0xFF;
            int p1 = header[2] & 0xFF;
            int p2 = header[3] & 0xFF;
            // Tham số thứ 5 là Le (Expected Length).
            CommandAPDU command = new CommandAPDU(cla, ins, p1, p2, 256);
            ResponseAPDU response = channel.transmit(command);
            int sw = response.getSW();
            if (sw == 0x6300) {
                return "ERROR: 6300";
            }
            if (sw == 0x9000) {
                byte[] dataOut = response.getData();
                System.out.println("GETINFO RAW: " + bytesToHex(dataOut));

                if (dataOut.length > 0) {
                    String s = new String(dataOut, StandardCharsets.UTF_8);
                    System.out.println("GETINFO STR: " + s);
                    return s;
                }
                return "";
            } else {
                System.out.println("Lỗi Get Data: " + Integer.toHexString(sw));
                return null;
            }
        } catch (CardException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public int changePinWithCounter(String oldPin, String newPin) {
        if (channel == null) return -1;
        try {
            String payload = oldPin + "." + newPin;
            byte[] data = payload.getBytes(StandardCharsets.UTF_8);

            CommandAPDU cmd = new CommandAPDU(
                    0x80, 0x23, 0x00, 0x00,  // CLA, INS_CHANGE_PIN, P1, P2
                    data
            );

            ResponseAPDU resp = channel.transmit(cmd);
            int sw = resp.getSW();
            if (sw != 0x9000) {
                System.out.println("Lỗi CHANGE_PIN, SW=" + Integer.toHexString(sw));
                return -1;
            }

            byte[] rdata = resp.getData();
            if (rdata.length < 2) return -1;

            int status = rdata[0] & 0xFF; 
            int remain = rdata[1] & 0xFF; 

            if (status == 0x00) {
                return 3;
            } else {
                if (remain == 0) {
                    return -2;
                }
                return remain;  // 1 hoặc 2
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            return -1;
        }
    }
   
    public boolean changePin(String oldPin, String newPin) {
        int result = changePinWithCounter(oldPin, newPin);

        if (result == 3) {
            // Đổi PIN OK
            return true;
        }

        if (result >= 0 && result < 3) {
            // PIN cũ sai, còn result lần
            JOptionPane.showMessageDialog(null,
                    "PIN cũ sai! Còn " + result + " lần thử.");
            return false;
        }

        if (result == -2) {
            // Thẻ đã bị khóa do sai 3 lần
            JOptionPane.showMessageDialog(null,
                    "PIN cũ sai quá 3 lần!\nThẻ đã bị KHÓA.\n" +
                    "Vui lòng dùng chức năng 'Mở Khóa Thẻ'.");
            return false;
        }

        JOptionPane.showMessageDialog(null,
                "Lỗi giao tiếp khi đổi PIN.\nVui lòng thử lại!");
        return false;
    }
   
    public int checkPinWithCounter(String pin) {
        if (channel == null) return -1;
        try {
            byte[] pinBytes = pin.getBytes(StandardCharsets.UTF_8);
            CommandAPDU cmd = new CommandAPDU(0x80, 0x20, 0x00, 0x00, pinBytes);
            ResponseAPDU resp = channel.transmit(cmd);
            if (resp.getSW() != 0x9000) {
                System.out.println("Lỗi checkPin, SW=" + Integer.toHexString(resp.getSW()));
                return -1;
            }
            byte[] data = resp.getData();
            if (data.length < 2) return -1;
            int status = data[0] & 0xFF;
            int counter = data[1] & 0xFF;
            if (status == 0) {
                return 3;
            } else {
                return counter;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }
    
    public boolean updateCustomerInfo(String hoten, String ngaysinh, String diachi, 
                                  String gioitinh, String makhachhang, String phone) {
        String dataStr = hoten + "." + ngaysinh + "." + diachi + "." + 
                         gioitinh + "." + makhachhang + "." + phone;
        byte[] data = dataStr.getBytes(StandardCharsets.UTF_8);

        byte[] cmd = {(byte) 0x80, (byte) 0x14, (byte) 0x00, (byte) 0x00};
        return sendAPDUCheckSuccess(cmd, data);
    }
    
    public byte[][] getRawPublicKeyFromCard() {
        if (channel == null) return null;
        try {
            // Gửi lệnh INS_GET_PUBKEY = 0x29
            CommandAPDU cmd = new CommandAPDU(0x80, 0x29, 0x00, 0x00, 256);
            ResponseAPDU resp = channel.transmit(cmd);
            
            if (resp.getSW() != 0x9000) {
                System.out.println("Lỗi lấy Public Key: " + Integer.toHexString(resp.getSW()));
                return null;
            }
            
            byte[] data = resp.getData();
            int offset = 0;
            
            // 1. Đọc độ dài Modulus (2 byte)
            if (offset + 2 > data.length) return null;
            int modLen = ((data[offset] & 0xFF) << 8) | (data[offset+1] & 0xFF);
            offset += 2;
            
            // 2. Đọc Modulus
            if (offset + modLen > data.length) return null;
            byte[] modulus = new byte[modLen];
            System.arraycopy(data, offset, modulus, 0, modLen);
            offset += modLen;
            
            // 3. Đọc độ dài Exponent (2 byte)
            if (offset + 2 > data.length) return null;
            int expLen = ((data[offset] & 0xFF) << 8) | (data[offset+1] & 0xFF);
            offset += 2;
            
            // 4. Đọc Exponent
            if (offset + expLen > data.length) return null;
            byte[] exponent = new byte[expLen];
            System.arraycopy(data, offset, exponent, 0, expLen);
            
            // Trả về mảng 2 chiều: [0]=Modulus, [1]=Exponent
            return new byte[][] { modulus, exponent };
            
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
   
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString();
    }
}
