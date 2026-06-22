package model;

import java.io.File;
import java.io.FileInputStream;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.SecureRandom;

public class ElGamalModel {
    private BigInteger p, g, x, y;
    private final SecureRandom random = new SecureRandom();

    // 1. Sinh khóa (Tự động)
    public void generateKeys(int bitLength) {
        p = BigInteger.probablePrime(bitLength, random);
        BigInteger pMinus1 = p.subtract(BigInteger.ONE);
        do { g = new BigInteger(bitLength, random); } while (g.compareTo(BigInteger.ONE) <= 0 || g.compareTo(pMinus1) >= 0);
        do { x = new BigInteger(bitLength, random); } while (x.compareTo(BigInteger.ONE) <= 0 || x.compareTo(pMinus1) >= 0);
        y = g.modPow(x, p);
    }

    // Nạp khóa thủ công
    public void setManualKeys(BigInteger p, BigInteger g, BigInteger x) throws Exception {
        if (!p.isProbablePrime(100)) throw new Exception("LỖI TOÁN HỌC:\nSố p (" + p + ") không phải là số nguyên tố!");
        if (p.compareTo(new BigInteger("3")) < 0) throw new Exception("LỖI TOÁN HỌC:\nSố nguyên tố p phải lớn hơn 2!");
        BigInteger pMinus1 = p.subtract(BigInteger.ONE);
        if (g.compareTo(BigInteger.ONE) <= 0 || g.compareTo(pMinus1) >= 0) throw new Exception("LỖI TOÁN HỌC:\nPhần tử (g) phải nằm trong khoảng (1, p-1)!");
        if (x.compareTo(BigInteger.ONE) <= 0 || x.compareTo(pMinus1) >= 0) throw new Exception("LỖI TOÁN HỌC:\nKhóa bí mật (x) phải nằm trong khoảng (1, p-1)!");
        this.p = p; this.g = g; this.x = x;
        this.y = g.modPow(x, p);
    }

    // Bắt lỗi khi nhập xác thực
    public void validateVerifyInput(BigInteger p, BigInteger g, BigInteger y, BigInteger r, BigInteger s) throws Exception {
        if (!p.isProbablePrime(100)) throw new Exception("LỖI KHÓA CÔNG KHAI:\nSố p không phải là số nguyên tố!");
        BigInteger pMinus1 = p.subtract(BigInteger.ONE);
        if (g.compareTo(BigInteger.ONE) <= 0 || g.compareTo(pMinus1) >= 0) throw new Exception("LỖI KHÓA CÔNG KHAI:\nPhần tử (g) phải nằm trong khoảng (1, p-1)!");
        if (y.compareTo(BigInteger.ZERO) <= 0 || y.compareTo(p) >= 0) throw new Exception("LỖI KHÓA CÔNG KHAI:\nKhóa (y) phải nằm trong khoảng (0, p)!");
        if (r.compareTo(BigInteger.ZERO) <= 0 || r.compareTo(p) >= 0) throw new Exception("LỖI ĐỊNH DẠNG CHỮ KÝ:\nThành phần (r) không hợp lệ!");
        if (s.compareTo(BigInteger.ZERO) <= 0 || s.compareTo(pMinus1) >= 0) throw new Exception("LỖI ĐỊNH DẠNG CHỮ KÝ:\nThành phần (s) không hợp lệ!");
    }

    // 2. Hàm băm file SHA-256 (Xử lý toàn bộ các loại file)
    public BigInteger hashFile(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] byteArray = new byte[1024];
            int bytesCount;
            while ((bytesCount = fis.read(byteArray)) != -1) digest.update(byteArray, 0, bytesCount);
        }
        return new BigInteger(1, digest.digest());
    }

    // 3. Ký số (Signing)
    public BigInteger[] signData(BigInteger m) throws Exception {
        if (p == null || x == null) throw new Exception("Khóa chưa được thiết lập hợp lệ!");
        BigInteger pMinus1 = p.subtract(BigInteger.ONE);
        BigInteger k;
        do { k = new BigInteger(p.bitLength(), random); } while (k.compareTo(BigInteger.ONE) <= 0 || k.compareTo(pMinus1) >= 0 || !k.gcd(pMinus1).equals(BigInteger.ONE));
        BigInteger r = g.modPow(k, p);
        BigInteger s = m.subtract(x.multiply(r)).mod(pMinus1).multiply(k.modInverse(pMinus1)).mod(pMinus1);
        return new BigInteger[]{r, s};
    }

    // 4. Xác thực (Verification)
    public boolean verifySignature(BigInteger m, BigInteger pubP, BigInteger pubG, BigInteger pubY, BigInteger r, BigInteger s) {
        BigInteger v1 = pubG.modPow(m, pubP);
        BigInteger v2 = pubY.modPow(r, pubP).multiply(r.modPow(s, pubP)).mod(pubP);
        return v1.equals(v2);
    }

    public BigInteger getP() { return p; }
    public BigInteger getG() { return g; }
    public BigInteger getX() { return x; }
    public BigInteger getY() { return y; }
}