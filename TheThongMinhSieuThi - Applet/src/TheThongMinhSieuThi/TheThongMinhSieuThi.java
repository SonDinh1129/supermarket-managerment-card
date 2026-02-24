package TheThongMinhSieuThi;

import javacard.framework.*;
import javacard.security.*;
import javacardx.crypto.*;

/**
 * TH THÔNG MINH SIÊU TH - BN DÙNG MASTER KEY
 *
 * - D liu cá nhân + RSA private: mã hóa bng master_key (AES-128-CBC, PKCS7).
 * - master_key c bc bi key_from_pin (KDF t pin_hash + salt).
 * - pin_hash = SHA256(PIN), không lu PIN plaintext.
 */
public class TheThongMinhSieuThi extends Applet {

    // ==================== INS CODES ====================
    private static final byte INS_INIT_CUSTOMER   = (byte) 0x10;
    private static final byte INS_UNBLOCK_CARD    = (byte) 0x11;
    private static final byte INS_GETINFO         = (byte) 0x13;
    private static final byte INS_UPDATE_INFO 	  = (byte) 0x14;
    private static final byte INS_CHECK_CARD      = (byte) 0x18;
    private static final byte INS_CLEAR_CARD      = (byte) 0x19;
    private static final byte INS_CHECK_PIN       = (byte) 0x20;
    private static final byte INS_SET_AVATAR      = (byte) 0x21;
    private static final byte INS_GET_AVATAR      = (byte) 0x22;
    private static final byte INS_CHANGE_PIN      = (byte) 0x23;
    private static final byte INS_GET_BALANCE     = (byte) 0x24;
    private static final byte INS_TOP_UP          = (byte) 0x25;
    private static final byte INS_DEBIT           = (byte) 0x26;
    private static final byte INS_COMMIT_AVATAR   = (byte) 0x27;
    private static final byte INS_CHECK_AVATAR    = (byte) 0x28;
    private static final byte INS_GET_PUBKEY      = (byte) 0x29;
    

    // ==================== EEPROM DATA ====================

    // 1 blob thông tin: "HoTen.NgaySinh.DiaChi.GioiTinh.MaKH.SDT"
    private byte[] encrypted_info;      // mã hóa bng master_key
    private short  len_info_plain;      //  dài plaintext thc
    private short  clen_info;           //  dài ciphertext (padded)

    // PIN
    private byte[] pin_hash;     // SHA-256(PIN)
    private byte[] pin_salt;     // salt cho KDF t pin_hash

    // master key (c bc)
    private byte[] encrypted_master_key;  // master_key (16) + pad PKCS7 -> 32
    private byte[] aes_iv_master;         // IV dùng cho AES wrap/unwarp master_key
    private byte[] aes_iv_data;           // IV dùng cho encrypt/decrypt d liu

    // s d & avatar
    private byte[] balance;
    
    private byte[] avatar_plain;        // lu plaintext (staging + decrypt)
	private byte[] avatar;              // lu CIPHERTEXT
	private short  len_avatar_plain;    // ô dai nh tht (plaintext)
	private short  len_avatar;          // ô dai ciphertext (a pad)
	private byte[] aes_iv_avatar;       // IV riêng cho avatar

    // RSA
    private byte[] rsa_public_modulus;
    private byte[] rsa_public_exponent;
    private byte[] rsa_private_encrypted;      // mã hóa bng master_key
    private RSAPublicKey rsaPublicKey;
    private RSAPrivateKey rsaPrivateKey;
    private Cipher rsaCipher;
    private static final byte ALG_RSA_SHA256_PKCS1 = (byte) 14;
    private static final byte[] SHA256_HEADER = {
    (byte) 0x30, (byte) 0x31, (byte) 0x30, (byte) 0x0d, (byte) 0x06, (byte) 0x09, 
    (byte) 0x60, (byte) 0x86, (byte) 0x48, (byte) 0x01, (byte) 0x65, (byte) 0x03, 
    (byte) 0x04, (byte) 0x02, (byte) 0x01, (byte) 0x05, (byte) 0x00, (byte) 0x04, (byte) 0x20
};

    // ==================== TRNG THÁI ====================
    private boolean initialized;
    private boolean block_card;
    private byte    pin_counter;

    // ==================== CRYPTO & BUFFER ====================
    private AESKey       aesKeyData;      // dùng master_key
    private AESKey       aesKeyFromPin;   // key_from_pin
    private Cipher       aesCipher;
    private MessageDigest sha256;
    private RandomData   random;

    private byte[] master_key;           // 16 bytes, RAM
    private byte[] tempBuffer;           // RAM chung (encrypt/decrypt, hash,...)
    private byte[] aesKeyBuffer;         // RAM, 32 bytes: output KDF + wrap master_key
    private byte[] kdfBuffer;            // RAM, 48 bytes: pin_hash||pin_salt
    private byte[] decryptedPrivateKey;  // RAM cho RSA private
    private boolean[] pin_verified;

    // ==================== STATUS WORDS ====================
    private static final short SW_PIN_VERIFICATION_REQUIRED  = (short) 0x6300;
    private static final short SW_PIN_BLOCKED                = (short) 0x6983;
    private static final short SW_REFERENCE_DATA_NOT_FOUND   = (short) 0x6A88;
    private static final short SW_DATA_INVALID               = (short) 0x6984;

    // ==================== INSTALL ====================
    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new TheThongMinhSieuThi();
    }

    public TheThongMinhSieuThi() {
        register();

        // EEPROM
        encrypted_info = new byte[256];

        pin_hash  = new byte[32];
        pin_salt  = new byte[16];

        encrypted_master_key = new byte[32];
        aes_iv_master        = new byte[16];
        aes_iv_data          = new byte[16];

        balance   = new byte[4];
        
        avatar    = new byte[6144];
        avatar_plain  = new byte[6144];     // plaintext (staging / decrypt)
		aes_iv_avatar = new byte[16];       // IV cho avatar

        rsa_public_modulus    = new byte[128];
        rsa_public_exponent   = new byte[3];
        rsa_private_encrypted = new byte[272];

        // RAM
        master_key          = JCSystem.makeTransientByteArray((short) 16, JCSystem.CLEAR_ON_DESELECT);
        tempBuffer          = JCSystem.makeTransientByteArray((short) 512, JCSystem.CLEAR_ON_DESELECT);
        aesKeyBuffer        = JCSystem.makeTransientByteArray((short) 32,  JCSystem.CLEAR_ON_DESELECT);
        kdfBuffer           = JCSystem.makeTransientByteArray((short) 48,  JCSystem.CLEAR_ON_DESELECT);
        decryptedPrivateKey = JCSystem.makeTransientByteArray((short) 272, JCSystem.CLEAR_ON_DESELECT);
        pin_verified        = JCSystem.makeTransientBooleanArray((short) 1, JCSystem.CLEAR_ON_DESELECT);

        try {
			aesKeyData    = (AESKey) KeyBuilder.buildKey(KeyBuilder.TYPE_AES, KeyBuilder.LENGTH_AES_128, false);
			aesKeyFromPin = (AESKey) KeyBuilder.buildKey(KeyBuilder.TYPE_AES, KeyBuilder.LENGTH_AES_128, false);
			aesCipher     = Cipher.getInstance(Cipher.ALG_AES_BLOCK_128_CBC_NOPAD, false);

			rsaPublicKey  = (RSAPublicKey)  KeyBuilder.buildKey(KeyBuilder.TYPE_RSA_PUBLIC,  KeyBuilder.LENGTH_RSA_1024, false);
			rsaPrivateKey = (RSAPrivateKey) KeyBuilder.buildKey(KeyBuilder.TYPE_RSA_PRIVATE, KeyBuilder.LENGTH_RSA_1024, false);
			
			// *** SA LI: Dùng ALG_RSA_SHA_PKCS1 (SHA-1) ***
			// Vì JCIDE ch h tr SHA-1, không có raw RSA
			rsaCipher = Cipher.getInstance(Cipher.ALG_RSA_PKCS1, false);			
			// SHA-256 cho hash transaction data
			sha256 = MessageDigest.getInstance(MessageDigest.ALG_SHA_256, false);
			random = RandomData.getInstance(RandomData.ALG_SECURE_RANDOM);
		} catch (CryptoException e) {
			ISOException.throwIt(e.getReason());
		}

        initialized     = false;
        block_card      = false;
        pin_counter     = 3;
        pin_verified[0] = false;

        // PIN mc nh "1234"
        byte[] defaultPin = { '1', '2', '3', '4' };
        sha256.doFinal(defaultPin, (short) 0, (short) 4, pin_hash, (short) 0);

        // salt & IV & master_key mc nh (cho th trng)
        random.generateData(pin_salt,      (short) 0, (short) 16);
        random.generateData(aes_iv_master, (short) 0, (short) 16);
        random.generateData(aes_iv_data,   (short) 0, (short) 16);

        deriveKeyFromPinHashToAesKeyFromPin();
        initMasterKeyForNewCard();

        JCSystem.requestObjectDeletion();
    }

    // ==================== KDF & MASTER KEY ====================

    /**
     * KDF: pin_hash[32] + pin_salt[16] -> aesKeyFromPin (key_from_pin)
     */
    private void deriveKeyFromPinHashToAesKeyFromPin() {
        // kdfBuffer[0..47] = pin_hash || pin_salt
        Util.arrayCopy(pin_hash, (short) 0, kdfBuffer, (short) 0,  (short) 32);
        Util.arrayCopy(pin_salt, (short) 0, kdfBuffer, (short) 32, (short) 16);

        // K0 = SHA256(pin_hash || pin_salt) -> aesKeyBuffer[0..31]
        sha256.reset();
        sha256.doFinal(kdfBuffer, (short) 0, (short) 48, aesKeyBuffer, (short) 0);

        // Lp thêm 400 vòng
        short rounds = (short) 400;
        for (short i = 0; i < rounds; i++) {
            sha256.reset();
            sha256.doFinal(aesKeyBuffer, (short) 0, (short) 32, aesKeyBuffer, (short) 0);
        }

        // 16 byte u làm key AES-128
        aesKeyFromPin.setKey(aesKeyBuffer, (short) 0);
    }

    /**
     * To master_key mi (ln u / clear card) + bc bi key_from_pin.
     */
    private void initMasterKeyForNewCard() {
        // Sinh master_key ngu nhiên
        random.generateData(master_key, (short) 0, (short) 16);

        // Dùng aesKeyBuffer làm vùng 32 byte  bc master_key
        Util.arrayCopy(master_key, (short) 0, aesKeyBuffer, (short) 0, (short) 16);
        Util.arrayFillNonAtomic(aesKeyBuffer, (short) 16, (short) 16, (byte) 16); // PKCS7 pad=16

        // Mã hóa master_key bng key_from_pin
        aesCipher.init(aesKeyFromPin, Cipher.MODE_ENCRYPT, aes_iv_master, (short) 0, (short) 16);
        aesCipher.doFinal(aesKeyBuffer, (short) 0, (short) 32, encrypted_master_key, (short) 0);

        // Dùng master_key  mã hóa d liu
        aesKeyData.setKey(master_key, (short) 0);
    }

    /**
     * Unwrap master_key t encrypted_master_key bng key_from_pin hin ti.
     */
    private void unwrapMasterKeyFromCurrentPin() {
        aesCipher.init(aesKeyFromPin, Cipher.MODE_DECRYPT, aes_iv_master, (short) 0, (short) 16);
        aesCipher.doFinal(encrypted_master_key, (short) 0, (short) 32, tempBuffer, (short) 0);

        byte pad = tempBuffer[(short) 31];
        if (pad < 1 || pad > 16) {
            pin_verified[0] = false;
            ISOException.throwIt(SW_DATA_INVALID);
        }
        Util.arrayCopy(tempBuffer, (short) 0, master_key, (short) 0, (short) 16);
        aesKeyData.setKey(master_key, (short) 0);
    }

    /**
     * Ch bc li master_key (khi i PIN, key_from_pin thay i).
     */
    private void rewrapMasterKeyWithNewPin() {
        Util.arrayCopy(master_key, (short) 0, tempBuffer, (short) 0, (short) 16);
        Util.arrayFillNonAtomic(tempBuffer, (short) 16, (short) 16, (byte) 16);
        aesCipher.init(aesKeyFromPin, Cipher.MODE_ENCRYPT, aes_iv_master, (short) 0, (short) 16);
        aesCipher.doFinal(tempBuffer, (short) 0, (short) 32, encrypted_master_key, (short) 0);
    }

    // ==================== MAIN PROCESS ====================

    public void process(APDU apdu) {
        if (selectingApplet()) return;

        byte[] buffer = apdu.getBuffer();
        byte ins = buffer[ISO7816.OFFSET_INS];

        short len = 0;
        switch (ins) {
            case INS_INIT_CUSTOMER:
            case INS_CHECK_PIN:
            case INS_SET_AVATAR:
            case INS_TOP_UP:
            case INS_DEBIT:
            case INS_CHANGE_PIN:
            case INS_UPDATE_INFO:
                len = apdu.setIncomingAndReceive();
                break;
            default:
                break;
        }

        switch (ins) {
            case INS_INIT_CUSTOMER: 
            	initCustomer(apdu, len);        
            	break;
            case INS_GETINFO:       
            	getCustomerInfo(apdu);          
            	break;
            case INS_CHECK_PIN:    
            	checkPin(apdu, len);            
            	break;
            case INS_CHECK_CARD:    
            	checkCard(apdu);                
            	break;
            case INS_CLEAR_CARD:    
            	clearCard(apdu);                
            	break;
            case INS_SET_AVATAR:
            	setAvatar(apdu, len);           
            	break;
            case INS_GET_AVATAR:    
            	getAvatar(apdu);                
            	break;
            case INS_COMMIT_AVATAR:
				commitAvatar(apdu);
				break;
            case INS_CHANGE_PIN:    
            	changePin(apdu, len);          
            	 break;
            case INS_GET_BALANCE:   
            	getBalance(apdu);               
            	break;
            case INS_TOP_UP:        
            	topUpWithSignature(apdu, len);  
            	break;
            case INS_DEBIT:         
            	debitWithSignature(apdu, len);  
            	break;
            case INS_UNBLOCK_CARD:  
            	unblockCard(apdu);              
            	break;
            case INS_UPDATE_INFO:
				updateCustomerInfo(apdu, len);
				break;
			case INS_CHECK_AVATAR:
				checkAvatarStatus(apdu);
				break;
			case INS_GET_PUBKEY:
                getPublicKey(apdu);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

    // ==================== [1] INIT CUSTOMER ====================
    /**
     * PC gi: "HoTen.NgaySinh.DiaChi.GioiTinh.MaKH.SDT"
     */
    private void initCustomer(APDU apdu, short len) {
		if (initialized) {
			ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
		}

		byte[] buffer = apdu.getBuffer();
		Util.arrayCopy(buffer, ISO7816.OFFSET_CDATA, tempBuffer, (short) 0, len);

		// Tìm du chm cui cùng
		short lastDot = -1;
		for (short i = 0; i < len; i++) {
			if (tempBuffer[i] == (byte)'.') {
				lastDot = i;
			}
		}
		if (lastDot <= 0 || lastDot >= (short)(len - 1)) {
			ISOException.throwIt(ISO7816.SW_WRONG_DATA);
		}

		len_info_plain = lastDot;
		short len_pin  = (short)(len - lastDot - 1);

		if (len_info_plain <= 0 || len_info_plain > (short)240 ||
			len_pin <= 0 || len_pin > (short)32) {
			ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
		}

		// Hash PIN
		short pinOff = (short)(lastDot + 1);
		sha256.reset();
		sha256.doFinal(tempBuffer, pinOff, len_pin, pin_hash, (short)0);

		// KDF  to key_from_pin
		deriveKeyFromPinHashToAesKeyFromPin();
		
		// To master_key mi
		initMasterKeyForNewCard();

		// === CRITICAL: master_key ã  trong RAM và aesKeyData ã c set ===
		
		// To RSA & mã hóa private key
		generateRSAKeyPair();
		encryptRSAPrivateKey();

		// Mã hóa thông tin khách hàng
		clen_info = encryptInfoBlob(tempBuffer, (short)0, len_info_plain);

		initialized     = true;
		block_card      = false;
		pin_counter     = 3;
		pin_verified[0] = true;
		
		// === Bây gi master_key ã sn sàng  encrypt avatar ===
	}

    // ==================== [2] GET INFO ====================
    private void getCustomerInfo(APDU apdu) {
		if (!initialized || block_card) {
			ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
		}
		if (!pin_verified[0]) {
			ISOException.throwIt(SW_PIN_VERIFICATION_REQUIRED);
		}

		// === M BO MASTER_KEY SN SÀNG ===
		ensureMasterKeyReady();

		byte[] buffer = apdu.getBuffer();
		short plainLen = decryptInfoBlobTo(buffer);

		apdu.setOutgoingAndSend((short)0, plainLen);
	}
    
    //================Thay i thông tin=============
    private void updateCustomerInfo(APDU apdu, short len) {
		if (!initialized) {
			ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
		}
		
		if (!pin_verified[0]) {
			ISOException.throwIt(SW_PIN_VERIFICATION_REQUIRED);
		}
		
		byte[] buffer = apdu.getBuffer();
		Util.arrayCopy(buffer, ISO7816.OFFSET_CDATA, tempBuffer, (short) 0, len);
		
		// Không parse PIN - ch có thông tin
		len_info_plain = len;
		
		if (len_info_plain <= 0 || len_info_plain > (short) 240) {
			ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
		}
		
		clen_info = encryptInfoBlob(tempBuffer, (short) 0, len_info_plain);
	}


    // ==================== [3] NP TIN / THANH TOÁN ====================
    private void topUpWithSignature(APDU apdu, short len) {
        if (!initialized || block_card) ISOException.throwIt(SW_PIN_BLOCKED);
        if (!pin_verified[0])          ISOException.throwIt(SW_PIN_VERIFICATION_REQUIRED);
        
        ensureMasterKeyReady();

        byte[] buffer = apdu.getBuffer();
        if (len != 8) ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);

        int amount    = bytesToInt(buffer, ISO7816.OFFSET_CDATA);
        int timestamp = bytesToInt(buffer, (short)(ISO7816.OFFSET_CDATA + 4));
        if (amount <= 0) ISOException.throwIt(ISO7816.SW_WRONG_DATA);

        short hashLen = createTransactionHash(amount, (byte)0x01, timestamp);
        decryptRSAPrivateKey();
        restoreRSAPrivateKey();
        short sigLen = signHash(tempBuffer, (short)0, hashLen, buffer, (short)0);

        int currentBalance = bytesToInt(balance, (short)0);
        intToBytes(currentBalance + amount, balance, (short)0);

        apdu.setOutgoingAndSend((short)0, sigLen);
    }

    private void debitWithSignature(APDU apdu, short len) {
        if (!initialized || block_card) ISOException.throwIt(SW_PIN_BLOCKED);
        if (!pin_verified[0])          ISOException.throwIt(SW_PIN_VERIFICATION_REQUIRED);

        ensureMasterKeyReady();
        
        byte[] buffer = apdu.getBuffer();
        if (len != 8) ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);

        int amount    = bytesToInt(buffer, ISO7816.OFFSET_CDATA);
        int timestamp = bytesToInt(buffer, (short)(ISO7816.OFFSET_CDATA + 4));
        if (amount <= 0) ISOException.throwIt(ISO7816.SW_WRONG_DATA);

        int currentBalance = bytesToInt(balance, (short)0);
        if (amount > currentBalance) ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);

        short hashLen = createTransactionHash(amount, (byte)0x02, timestamp);
        decryptRSAPrivateKey();
        restoreRSAPrivateKey();
        short sigLen = signHash(tempBuffer, (short)0, hashLen, buffer, (short)0);

        intToBytes(currentBalance - amount, balance, (short)0);
        apdu.setOutgoingAndSend((short)0, sigLen);
    }

    // ==================== AES BLOB ENCRYPT/DECRYPT ====================
    private short encryptInfoBlob(byte[] src, short srcOff, short lenPlain) {
        short blockSize = 16;
        short padNeeded = (short)(blockSize - (lenPlain % blockSize));
        if (padNeeded == 0) padNeeded = blockSize;
        short paddedLen = (short)(lenPlain + padNeeded);

        if (paddedLen > encrypted_info.length) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }

        Util.arrayCopy(src, srcOff, tempBuffer, (short)0, lenPlain);
        Util.arrayFillNonAtomic(tempBuffer, lenPlain, padNeeded, (byte)padNeeded);

        aesCipher.init(aesKeyData, Cipher.MODE_ENCRYPT, aes_iv_data, (short)0, (short)16);
        aesCipher.doFinal(tempBuffer, (short)0, paddedLen, encrypted_info, (short)0);

        return paddedLen;
    }

    private short decryptInfoBlobTo(byte[] dest) {
        if (clen_info == 0) {
            ISOException.throwIt(SW_REFERENCE_DATA_NOT_FOUND);
        }

        short blockSize = 16;
        if ((short)(clen_info % blockSize) != 0) {
            ISOException.throwIt(SW_DATA_INVALID);
        }

        aesCipher.init(aesKeyData, Cipher.MODE_DECRYPT, aes_iv_data, (short)0, (short)16);
        aesCipher.doFinal(encrypted_info, (short)0, clen_info, tempBuffer, (short)0);

        byte pad = tempBuffer[(short)(clen_info - 1)];
        if (pad < 1 || pad > blockSize) {
            ISOException.throwIt(SW_DATA_INVALID);
        }

        short plainLen = (short)(clen_info - pad);
        if (plainLen != len_info_plain) {
            ISOException.throwIt(SW_DATA_INVALID);
        }

        Util.arrayCopy(tempBuffer, (short)0, dest, (short)0, plainLen);
        return plainLen;
    }

    // ==================== RSA & HASH ====================
    private void generateRSAKeyPair() {
        try {
            KeyPair kp = new KeyPair(KeyPair.ALG_RSA, KeyBuilder.LENGTH_RSA_1024);
            kp.genKeyPair();
            rsaPublicKey  = (RSAPublicKey)  kp.getPublic();
            rsaPrivateKey = (RSAPrivateKey) kp.getPrivate();
            rsaPublicKey.getModulus(rsa_public_modulus, (short)0);
            rsaPublicKey.getExponent(rsa_public_exponent, (short)0);
        } catch (CryptoException e) {
            ISOException.throwIt(e.getReason());
        }
    }

    private void encryptRSAPrivateKey() {
        short off = 0;
        off += rsaPrivateKey.getModulus(decryptedPrivateKey, off);  // 128
        off += rsaPrivateKey.getExponent(decryptedPrivateKey, off); // 128

        short privateLen = off; // 256

        short blockSize = 16;
        short padNeeded = (short)(blockSize - (privateLen % blockSize));
        if (padNeeded == 0) padNeeded = blockSize;
        short paddedLen = (short)(privateLen + padNeeded);

        Util.arrayFillNonAtomic(decryptedPrivateKey, privateLen, padNeeded, (byte)padNeeded);

        aesCipher.init(aesKeyData, Cipher.MODE_ENCRYPT, aes_iv_data, (short)0, (short)16);
        aesCipher.doFinal(decryptedPrivateKey, (short)0, paddedLen, rsa_private_encrypted, (short)0);
    }

    private void decryptRSAPrivateKey() {
        short paddedLen = (short)272;
        aesCipher.init(aesKeyData, Cipher.MODE_DECRYPT, aes_iv_data, (short)0, (short)16);
        short decLen = aesCipher.doFinal(rsa_private_encrypted, (short)0, paddedLen,
                                         decryptedPrivateKey, (short)0);

        byte pad = decryptedPrivateKey[(short)(decLen - 1)];
        if (pad < 1 || pad > 16) ISOException.throwIt(SW_DATA_INVALID);
    }

    private void restoreRSAPrivateKey() {
        rsaPrivateKey.setModulus(decryptedPrivateKey, (short)0,   (short)128);
        rsaPrivateKey.setExponent(decryptedPrivateKey, (short)128, (short)128);
    }

    private short createTransactionHash(int amount, byte txType, int timestamp) {
		sha256.reset(); // m bo sha256 ã c init vi ALG_SHA_256
		tempBuffer[0] = txType;
		intToBytes(amount,    tempBuffer, (short)1);
		intToBytes(timestamp, tempBuffer, (short)5);
		Util.arrayCopy(balance, (short)0, tempBuffer, (short)9, (short)4);
		
		// SHA-256 tr v 32 bytes
		return sha256.doFinal(tempBuffer, (short)0, (short)13, tempBuffer, (short)0);
	}

    private short signHash(byte[] hash, short hashOff, short hashLen,
                       byte[] sig, short sigOff) {
		// Header SHA-256 là 19 bytes
		short headerLen = (short) SHA256_HEADER.length; 
		short totalLen = (short) (headerLen + hashLen); // 19 + 32 = 51 bytes

		// --- Tránh ghi è buffer ---
		short safeOffset = (short) 100;

		// B1: Copy hash vào vùng an toàn
		Util.arrayCopy(hash, hashOff, tempBuffer, safeOffset, hashLen);

		// B2: Ghi header vào u tempBuffer
		Util.arrayCopy(SHA256_HEADER, (short) 0, tempBuffer, (short) 0, headerLen);

		// B3: Copy hash t vùng an toàn v sau header
		Util.arrayCopy(tempBuffer, safeOffset, tempBuffer, headerLen, hashLen);

		// B4: "Ký" bng RSA Cipher (mã hóa bng private key)
		rsaCipher.init(rsaPrivateKey, Cipher.MODE_ENCRYPT); // ENCRYPT = ký bng private key
		
		return rsaCipher.doFinal(tempBuffer, (short) 0, totalLen, sig, sigOff);
	}
    // ==================== PIN & TRNG THÁI ====================
    private void checkPin(APDU apdu, short len) {
        byte[] buffer = apdu.getBuffer();
        if (block_card) {
            buffer[0] = (byte)0x01;
            buffer[1] = 0;
            apdu.setOutgoingAndSend((short)0, (short)2);
            return;
        }

        sha256.reset();
        sha256.doFinal(buffer, ISO7816.OFFSET_CDATA, len, tempBuffer, (short)0);

        if (Util.arrayCompare(tempBuffer, (short)0, pin_hash, (short)0, (short)32) != 0) {
            pin_counter--;
            if (pin_counter <= 0) {
                block_card = true;
                pin_counter = 0;
            }
            buffer[0] = (byte)0x01;
            buffer[1] = pin_counter;
            apdu.setOutgoingAndSend((short)0, (short)2);
            return;
        }

        // PIN úng: derive key_from_pin & unwrap master_key
        deriveKeyFromPinHashToAesKeyFromPin();
        unwrapMasterKeyFromCurrentPin();

        pin_verified[0] = true;
        pin_counter = 3;
        buffer[0] = (byte)0x00;
        buffer[1] = 3;
        apdu.setOutgoingAndSend((short)0, (short)2);
    }

    private void checkCard(APDU apdu) {
        byte[] buffer = apdu.getBuffer();
        if (block_card) {
            buffer[0] = (byte)0x02;
        } else if (!initialized) {
            buffer[0] = (byte)0x01;
        } else {
            buffer[0] = (byte)0x00;
        }
        apdu.setOutgoingAndSend((short)0, (short)1);
    }

    private void getBalance(APDU apdu) {
        if (!pin_verified[0]) ISOException.throwIt(SW_PIN_VERIFICATION_REQUIRED);
        byte[] buffer = apdu.getBuffer();
        Util.arrayCopy(balance, (short)0, buffer, (short)0, (short)4);
        apdu.setOutgoingAndSend((short)0, (short)4);
    }

    private void changePin(APDU apdu, short len) {
        byte[] buffer = apdu.getBuffer();
        short off = ISO7816.OFFSET_CDATA;

        // parse "oldPin.newPin"
        short dot = -1;
        for (short i = 0; i < len; i++) {
            if (buffer[(short)(off + i)] == (byte)'.') {
                dot = i;
                break;
            }
        }
        if (dot <= 0 || dot > 32) ISOException.throwIt(ISO7816.SW_WRONG_DATA);

        short oldLen = dot;
        short newLen = (short)(len - dot - 1);
        if (newLen > 32) ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);

        if (block_card) {
            buffer[0] = (byte)0x01;
            buffer[1] = 0;
            apdu.setOutgoingAndSend((short)0, (short)2);
            return;
        }

        // check old PIN
        sha256.reset();
        sha256.doFinal(buffer, off, oldLen, tempBuffer, (short)0);
        if (Util.arrayCompare(tempBuffer, (short)0, pin_hash, (short)0, (short)32) != 0) {
            pin_counter--;
            if (pin_counter <= 0) {
                block_card = true;
                pin_counter = 0;
            }
            buffer[0] = (byte)0x01;
            buffer[1] = pin_counter;
            apdu.setOutgoingAndSend((short)0, (short)2);
            return;
        }

        // derive key_from_pin c & unwrap master_key
        deriveKeyFromPinHashToAesKeyFromPin();
        unwrapMasterKeyFromCurrentPin();

        // cp nht pin_hash = SHA256(new PIN)
        short newOff = (short)(off + dot + 1);
        sha256.reset();
        sha256.doFinal(buffer, newOff, newLen, pin_hash, (short)0);

        // derive key_from_pin mi & re-wrap master_key
        deriveKeyFromPinHashToAesKeyFromPin();
        rewrapMasterKeyWithNewPin();

        pin_counter     = 3;
        pin_verified[0] = true;
        buffer[0] = (byte)0x00;
        buffer[1] = 3;
        apdu.setOutgoingAndSend((short)0, (short)2);
    }

    // Nhn nh dng plaintext theo chunk, lu tm vào avatar_plain[]
	private void setAvatar(APDU apdu, short len) {
		if (!pin_verified[0]) {
			ISOException.throwIt(SW_PIN_VERIFICATION_REQUIRED);
		}

		byte[] buffer = apdu.getBuffer();

		// offset nh c: (P1<<8) | P2
		short offset = (short) (((buffer[ISO7816.OFFSET_P1] & 0xFF) << 8) |
								 (buffer[ISO7816.OFFSET_P2] & 0xFF));

		if ((short)(offset + len) > avatar_plain.length) {
			ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
		}

		// Ghi plaintext vào avatar_plain
		Util.arrayCopy(buffer, ISO7816.OFFSET_CDATA, avatar_plain, offset, len);

		short newLen = (short)(offset + len);
		if (newLen > len_avatar_plain) {
			len_avatar_plain = newLen;
		}
	}

	private void getAvatar(APDU apdu) {
		// 1. Kim tra trng thái c bn
		if (len_avatar == 0) {
			// Cha có avatar
			ISOException.throwIt(SW_REFERENCE_DATA_NOT_FOUND);
		}
		if (!pin_verified[0]) {
			ISOException.throwIt(SW_PIN_VERIFICATION_REQUIRED);
		}

		// 2. Ly offset t P1,P2
		byte[] buffer = apdu.getBuffer();
		short offset = (short) (
				((buffer[ISO7816.OFFSET_P1] & 0xFF) << 8) |
				 (buffer[ISO7816.OFFSET_P2] & 0xFF)
		);

		// 3. m bo master_key & aesKeyData sn sàng
		ensureMasterKeyReady();

		// 4. Kim tra ciphertext hp l
		short blockSize = 16;
		if ((short)(len_avatar % blockSize) != 0 || len_avatar < blockSize) {
			ISOException.throwIt(SW_DATA_INVALID);
		}

		try {
			// 5. Gii mã C avatar vào avatar_plain
			//    (ã có mng avatar_plain[6144])
			aesCipher.init(aesKeyData,
						   Cipher.MODE_DECRYPT,
						   aes_iv_avatar, (short) 0, (short) 16);

			short decLen = aesCipher.doFinal(
					avatar, (short) 0,
					len_avatar,
					avatar_plain, (short) 0
			);

			// decLen phi bng chiu dài ciphertext
			if (decLen != len_avatar) {
				ISOException.throwIt(SW_DATA_INVALID);
			}

			// 6. Kim tra padding PKCS7
			byte pad = avatar_plain[(short)(decLen - 1)];
			if (pad < 1 || pad > blockSize) {
				ISOException.throwIt(SW_DATA_INVALID);
			}

			// Chiu dài plaintext thc
			short plainLen = (short) (decLen - pad);

			// Có th kim tra khp vi len_avatar_plain (debug)
			if (plainLen != len_avatar_plain) {
				// Không nht thit phi throw, nhng nên  phát hin li
				ISOException.throwIt(SW_DATA_INVALID);
			}

			// 7. Kim tra offset yêu cu
			if (offset >= plainLen) {
				ISOException.throwIt(ISO7816.SW_WRONG_P1P2);
			}

			// 8. Tính s byte tr v cho APDU
			short le = apdu.setOutgoing();
			short remaining = (short) (plainLen - offset);

			if (le == 0 || le > remaining) {
				le = remaining;
			}
			if (le > (short) 255) {
				le = (short) 255;
			}

			apdu.setOutgoingLength(le);
			apdu.sendBytesLong(avatar_plain, offset, le);

		} catch (CryptoException ce) {
			// LI CRYPTO: tr 6Dxx  phân bit
			short reason = (short)(ce.getReason() & 0xFF);
			ISOException.throwIt((short)(0x6D00 | reason));
		} catch (ArrayIndexOutOfBoundsException aio) {
			// Li truy cp mng
			ISOException.throwIt((short) 0x6E00);
		}
		// *** QUAN TRNG ***
		// KHÔNG catch(Exception) na,  các ISOException (6300, 6984, 6A88...)
		// chy ra ngoài vi SW gc, không b chuyn thành 6F00.
	}

	private void ensureMasterKeyReady() {
		// BT BUC: ã verify PIN thì mi c ng ti master_key
		if (!pin_verified[0]) {
			ISOException.throwIt(SW_PIN_VERIFICATION_REQUIRED);
		}

		// Kim tra xem master_key có trong RAM cha
		boolean keyEmpty = true;
		for (short i = 0; i < 16; i++) {
			if (master_key[i] != 0) {
				keyEmpty = false;
				break;
			}
		}

		// Nu rng thì unwrap li t encrypted_master_key
		if (keyEmpty) {
			unwrapMasterKeyFromCurrentPin();
		}
	}


	// Sau khi gi xong toàn b nh, PC gi INS_COMMIT_AVATAR (0x27)
	private void commitAvatar(APDU apdu) {
		if (!pin_verified[0]) {
			ISOException.throwIt(SW_PIN_VERIFICATION_REQUIRED);
		}
		// Kim tra nu cha nhn c d liu nh nào t setAvatar
		if (len_avatar_plain == 0) {
			ISOException.throwIt(SW_REFERENCE_DATA_NOT_FOUND);
		}

		ensureMasterKeyReady();

		short blockSize = 16;
		short plainLen  = len_avatar_plain;

		// Tính padding PKCS7
		short pad = (short)(blockSize - (plainLen % blockSize));
		if (pad == 0) pad = blockSize;
		short paddedLen = (short)(plainLen + pad);

		// Kim tra kích thc
		if (paddedLen > (short) avatar.length) {
			ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
		}

		// Ghi padding trc tip vào cui mng avatar_plain
		Util.arrayFillNonAtomic(avatar_plain, plainLen, pad, (byte)pad);

		// Sinh IV mi
		random.generateData(aes_iv_avatar, (short)0, (short)16);

		try {
			// Mã hóa t avatar_plain sang avatar
			aesCipher.init(aesKeyData, Cipher.MODE_ENCRYPT,
						   aes_iv_avatar, (short)0, (short)16);
			aesCipher.doFinal(avatar_plain, (short)0, paddedLen, avatar, (short)0);
		} catch (CryptoException ce) {
			ISOException.throwIt((short)(0x6C00 | (short)(ce.getReason() & 0x00FF)));
		}

		// Cp nht  dài ciphertext
		len_avatar = paddedLen;

		// Xóa ni dung mng plaintext  bo mt (xóa hình nh gc dng thô)
		Util.arrayFillNonAtomic(avatar_plain, (short)0, paddedLen, (byte)0);

	}

	private void checkAvatarStatus(APDU apdu) {
		byte[] buffer = apdu.getBuffer();
		
		// byte 0-1: len_avatar_plain
		buffer[0] = (byte)(len_avatar_plain >> 8);
		buffer[1] = (byte)(len_avatar_plain);
		
		// byte 2-3: len_avatar (encrypted)
		buffer[2] = (byte)(len_avatar >> 8);
		buffer[3] = (byte)(len_avatar);
		
		// byte 4: initialized?
		buffer[4] = initialized ? (byte)0x01 : (byte)0x00;
		
		// byte 5: pin_verified?
		buffer[5] = pin_verified[0] ? (byte)0x01 : (byte)0x00;
		
		apdu.setOutgoingAndSend((short)0, (short)6);
	}
	
	private void getPublicKey(APDU apdu) {
        // Ch cho phép ly Key khi th ã khi to (có key ri)
        if (!initialized) {
            ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
        }

        byte[] buffer = apdu.getBuffer();
        
        // 1. Ly Modulus vào tempBuffer
        short modLen = rsaPublicKey.getModulus(tempBuffer, (short) 0);
        
        // 2. Ly Exponent vào tempBuffer (ngay sau Modulus)
        short expLen = rsaPublicKey.getExponent(tempBuffer, modLen);
        
        short offset = 0;
        
        // --- Cu trúc gi i: [LenMod_Hi][LenMod_Lo][Modulus...][LenExp_Hi][LenExp_Lo][Exponent...] ---

        // Ghi  dài Modulus (2 byte)
        buffer[offset++] = (byte)(modLen >> 8);
        buffer[offset++] = (byte)(modLen & 0xFF);
        
        // Copy Modulus t tempBuffer sang buffer gi i
        Util.arrayCopy(tempBuffer, (short)0, buffer, offset, modLen);
        offset += modLen;
        
        // Ghi  dài Exponent (2 byte)
        buffer[offset++] = (byte)(expLen >> 8);
        buffer[offset++] = (byte)(expLen & 0xFF);
        
        // Copy Exponent t tempBuffer sang buffer gi i
        Util.arrayCopy(tempBuffer, modLen, buffer, offset, expLen);
        offset += expLen;
        
        // Gi toàn b gói tin
        apdu.setOutgoingAndSend((short)0, offset);
    }

    private void clearCard(APDU apdu) {
        len_info_plain = 0;
        clen_info      = 0;
        len_avatar     = 0;
        len_avatar_plain  = 0;
        
        Util.arrayFillNonAtomic(avatar,       (short)0, (short)avatar.length,       (byte)0);
		Util.arrayFillNonAtomic(avatar_plain, (short)0, (short)avatar_plain.length, (byte)0);
		Util.arrayFillNonAtomic(aes_iv_avatar,(short)0, (short)aes_iv_avatar.length,(byte)0);

        Util.arrayFillNonAtomic(encrypted_info,      (short)0, (short)encrypted_info.length,      (byte)0);
        Util.arrayFillNonAtomic(balance,             (short)0, (short)balance.length,             (byte)0);
        Util.arrayFillNonAtomic(pin_hash,            (short)0, (short)pin_hash.length,            (byte)0);
        Util.arrayFillNonAtomic(encrypted_master_key,(short)0, (short)encrypted_master_key.length,(byte)0);

        byte[] defaultPin = { '1', '2', '3', '4' };
        sha256.doFinal(defaultPin, (short)0, (short)4, pin_hash, (short)0);

        random.generateData(pin_salt,      (short)0, (short)16);
        random.generateData(aes_iv_master, (short)0, (short)16);
        random.generateData(aes_iv_data,   (short)0, (short)16);

        deriveKeyFromPinHashToAesKeyFromPin();
        initMasterKeyForNewCard();

        initialized     = false;
        block_card      = false;
        pin_counter     = 3;
        pin_verified[0] = false;
    }

    private void unblockCard(APDU apdu) {
        block_card      = false;
        pin_counter     = 3;
        pin_verified[0] = false;
    }

    private int bytesToInt(byte[] arr, short offset) {
        return (((arr[offset] & 0xFF) << 24) |
                ((arr[(short)(offset + 1)] & 0xFF) << 16) |
                ((arr[(short)(offset + 2)] & 0xFF) << 8)  |
                 (arr[(short)(offset + 3)] & 0xFF));
    }

    private void intToBytes(int val, byte[] arr, short offset) {
        arr[offset]               = (byte)(val >>> 24);
        arr[(short)(offset + 1)]  = (byte)(val >>> 16);
        arr[(short)(offset + 2)]  = (byte)(val >>> 8);
        arr[(short)(offset + 3)]  = (byte) val;
    }
}
