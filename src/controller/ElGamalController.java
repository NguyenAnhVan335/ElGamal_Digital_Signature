package controller;

import model.ElGamalModel;
import view.ElGamalView;

import javax.swing.*;
import java.io.File;
import java.math.BigInteger;

public class ElGamalController {
    private ElGamalModel model;
    private ElGamalView view;
    private BigInteger currentSignHash;
    private BigInteger currentVerifyHash;

    public ElGamalController(ElGamalModel model, ElGamalView view) {
        this.model = model;
        this.view = view;
        initController();
    }

    private void initController() {
        view.getBtnGenerateKeys().addActionListener(e -> {
            try {
                model.generateKeys(512); // Tối thiểu 512 bit
                view.setTxtP(model.getP().toString());
                view.setTxtG(model.getG().toString());
                view.setTxtX(model.getX().toString());
                view.setTxtY(model.getY().toString());
                JOptionPane.showMessageDialog(view, "Sinh khóa thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                showError("Lỗi khi sinh khóa: " + ex.getMessage());
            }
        });

        view.getBtnChooseFileToSign().addActionListener(e -> {
            File selectedFile = chooseFile();
            if (selectedFile != null) {
                view.setSignFilePath(selectedFile.getAbsolutePath());
                try {
                    currentSignHash = model.hashFile(selectedFile);
                    view.setSignHash(currentSignHash.toString());
                } catch (Exception ex) {
                    showError("Lỗi đọc file: " + ex.getMessage());
                }
            }
        });

        view.getBtnSign().addActionListener(e -> {
            if (currentSignHash == null) {
                showError("Vui lòng chọn file cần ký trước!");
                return;
            }
            try {
                BigInteger[] signature = model.signData(currentSignHash);
                view.setSignR(signature[0].toString());
                view.setSignS(signature[1].toString());
                JOptionPane.showMessageDialog(view, "Ký số thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                showError("Lỗi khi ký số: " + ex.getMessage());
            }
        });

        view.getBtnChooseFileToVerify().addActionListener(e -> {
            File selectedFile = chooseFile();
            if (selectedFile != null) {
                view.setVerifyFilePath(selectedFile.getAbsolutePath());
                try {
                    currentVerifyHash = model.hashFile(selectedFile);
                    view.setVerifyHash(currentVerifyHash.toString());
                } catch (Exception ex) {
                    showError("Lỗi đọc file: " + ex.getMessage());
                }
            }
        });

        view.getBtnVerify().addActionListener(e -> {
            try {
                if (currentVerifyHash == null) throw new Exception("Vui lòng chọn file để kiểm tra!");
                
                BigInteger p = new BigInteger(view.getVerifyP());
                BigInteger g = new BigInteger(view.getVerifyG());
                BigInteger y = new BigInteger(view.getVerifyY());
                BigInteger r = new BigInteger(view.getVerifyR());
                BigInteger s = new BigInteger(view.getVerifyS());

                boolean isValid = model.verifySignature(currentVerifyHash, p, g, y, r, s);
                
                if (isValid) {
                    JOptionPane.showMessageDialog(view, 
                        "XÁC THỰC THÀNH CÔNG: Dữ liệu nguyên vẹn và hợp lệ!", 
                        "An toàn", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(view, 
                        "CẢNH BÁO: Chữ ký không hợp lệ. Dữ liệu có thể đã bị chỉnh sửa hoặc giả mạo!", 
                        "Lỗi Xác Thực", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                showError("Vui lòng nhập đúng định dạng số nguyên cho các trường Khóa và Chữ ký!");
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });
    }

    private File chooseFile() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(view);
        if (result == JFileChooser.APPROVE_OPTION) {
            return fileChooser.getSelectedFile();
        }
        return null;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}