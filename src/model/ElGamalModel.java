package model;

import java.io.File;
import java.io.FileInputStream;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.SecureRandom;

public class ElGamalModel {
    private BigInteger p, g, x, y;
    private final SecureRandom random = new SecureRandom();

    public void generateKeys(int bitLength) {
        p = BigInteger.probablePrime(bitLength, random);
        BigInteger pMinus1 = p.subtract(BigInteger.ONE);
        
        do {
            g = new BigInteger(bitLength, random);
        } while (g.compareTo(BigInteger.ONE) <= 0 || g.compareTo(pMinus1) >= 0);

        do {
            x = new BigInteger(bitLength, random);
        } while (x.compareTo(BigInteger.ONE) <= 0 || x.compareTo(pMinus1) >= 0);

        y = g.modPow(x, p);
    }

    public BigInteger hashFile(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] byteArray = new byte[1024];
            int bytesCount;
            while ((bytesCount = fis.read(byteArray)) != -1) {
                digest.update(byteArray, 0, bytesCount);
            }
        }
        byte[] hashBytes = digest.digest();
        return new BigInteger(1, hashBytes); 
    }

    public BigInteger[] signData(BigInteger m) throws Exception {
        if (p == null || x == null) {
            throw new Exception("Vui lòng sinh khóa trước khi ký!");
        }

        BigInteger pMinus1 = p.subtract(BigInteger.ONE);
        BigInteger k;

        do {
            k = new BigInteger(p.bitLength(), random);
        } while (k.compareTo(BigInteger.ONE) <= 0 || k.compareTo(pMinus1) >= 0 || !k.gcd(pMinus1).equals(BigInteger.ONE));

        BigInteger r = g.modPow(k, p);

        BigInteger kInv = k.modInverse(pMinus1);
        BigInteger xr = x.multiply(r);
        BigInteger s = m.subtract(xr).mod(pMinus1).multiply(kInv).mod(pMinus1);

        return new BigInteger[]{r, s};
    }

    public boolean verifySignature(BigInteger m, BigInteger pubP, BigInteger pubG, BigInteger pubY, BigInteger r, BigInteger s) {
        if (r.compareTo(BigInteger.ZERO) <= 0 || r.compareTo(pubP) >= 0) return false;
        if (s.compareTo(BigInteger.ZERO) <= 0 || s.compareTo(pubP.subtract(BigInteger.ONE)) >= 0) return false;

        BigInteger v1 = pubG.modPow(m, pubP);

        BigInteger yr = pubY.modPow(r, pubP);
        BigInteger rs = r.modPow(s, pubP);
        BigInteger v2 = yr.multiply(rs).mod(pubP);

        return v1.equals(v2);
    }

    public BigInteger getP() { return p; }
    public BigInteger getG() { return g; }
    public BigInteger getX() { return x; }
    public BigInteger getY() { return y; }
}