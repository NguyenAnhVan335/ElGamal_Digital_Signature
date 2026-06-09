package controller;

import model.ElGamalModel;
import view.ElGamalView;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.math.BigInteger;
import java.util.List;

public class ElGamalController {
    private ElGamalModel model;
    private ElGamalView view;

    private BigInteger lastSignedHash = null;
    private BigInteger lastSignedR = null;
    private BigInteger lastSignedS = null;

    public ElGamalController(ElGamalModel model, ElGamalView view) {
        this.model = model;
        this.view = view;
        initController();
    }

    private void initController() {
        // 1. SINH KHÓA NGẪU NHIÊN
        view.getBtnGenerateKeys().addActionListener(e -> {
            try {
                model.generateKeys(512);
                view.setTxtP(model.getP().toString());
                view.setTxtG(model.getG().toString());
                view.setTxtX(model.getX().toString());
                view.setTxtY(model.getY().toString());
                JOptionPane.showMessageDialog(view, "Sinh khóa thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                showError("Lỗi khi sinh khóa: " + ex.getMessage());
            }
        });

        // 2. CHỌN FILE ĐỂ KÝ
        view.getBtnChooseFileToSign().addActionListener(e -> {
            File selectedFile = chooseFile("Tài liệu & Excel (.txt, .xlsx, .pdf, .docx)", "txt", "xlsx", "pdf", "docx");
            if (selectedFile != null) {
                view.setSignFilePath(selectedFile.getAbsolutePath());
                String fileName = selectedFile.getName().toLowerCase();
                try {
                    if (fileName.endsWith(".txt")) {
                        String content = new String(Files.readAllBytes(selectedFile.toPath()), StandardCharsets.UTF_8);
                        view.setFileContent(content);
                        view.setFileContentEditable(true);
                    } else {
                        view.setFileContent("[THÔNG BÁO HỆ THỐNG]: Tệp " + fileName + " là định dạng nhị phân (Excel/PDF/Word).\nHệ thống KHÔNG hiển thị và chỉnh sửa trực tiếp tại đây để tránh hỏng cấu trúc tệp.\nTuy nhiên, bạn VẪN CÓ THỂ ấn 'Thực hiện Ký số' để ký nguyên bản tệp này!");
                        view.setFileContentEditable(false);
                    }
                } catch (Exception ex) {
                    showError("Lỗi đọc file: " + ex.getMessage());
                }
            }
        });

        // 3. THỰC HIỆN KÝ SỐ
        view.getBtnSign().addActionListener(e -> {
            if (view.getSignFilePath().isEmpty()) {
                showError("Vui lòng chọn file cần ký trước!");
                return;
            }

            //  Kiểm tra LỖI ĐỊNH DẠNG khi tự nhập khóa
            BigInteger p, g, x;
            try {
                String strP = view.getTxtP().trim();
                String strG = view.getTxtG().trim();
                String strX = view.getTxtX().trim();

                if (strP.isEmpty() || strG.isEmpty() || strX.isEmpty()) {
                    showError("LỖI NHẬP LIỆU:\nKhông được bỏ trống các trường Khóa (p, g, x).");
                    return;
                }

                p = new BigInteger(strP);
                g = new BigInteger(strG);
                x = new BigInteger(strX);
            } catch (NumberFormatException ex) {
                showError("LỖI NHẬP LIỆU:\nKhóa p, g, x phải là các con số nguyên hợp lệ, không chứa khoảng trắng, chữ cái hay ký tự đặc biệt!");
                return;
            }

            //  Kiểm tra LỖI TOÁN HỌC của bộ khóa
            try {
                model.setManualKeys(p, g, x);
                view.setTxtY(model.getY().toString());
            } catch (Exception ex) {
                showError(ex.getMessage());
                return;
            }

            File file = new File(view.getSignFilePath());
            try {
                if (file.getName().toLowerCase().endsWith(".txt") && view.getFileContentEditable()) {
                    Files.write(file.toPath(), view.getFileContent().getBytes(StandardCharsets.UTF_8));
                }
            } catch (Exception ex) {
                showError("Lỗi khi lưu văn bản: " + ex.getMessage());
                return;
            }

            try {
                BigInteger m = model.hashFile(file);
                BigInteger[] signature = model.signData(m);

                lastSignedHash = m;
                lastSignedR = signature[0];
                lastSignedS = signature[1];

                view.setSignR(signature[0].toString());
                view.setSignS(signature[1].toString());
                JOptionPane.showMessageDialog(view, "Ký số thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                showError("Lỗi khi ký số: " + ex.getMessage());
            }
        });

        // 4. LƯU CHỮ KÝ XUỐNG MÁY
        view.getBtnSaveSignature().addActionListener(e -> {
            if (lastSignedR == null || lastSignedS == null) {
                showError("Bạn chưa thực hiện ký số. Vui lòng ký một tệp trước khi lưu!");
                return;
            }
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Lưu file chữ ký");
            fileChooser.setFileFilter(new FileNameExtensionFilter("Tệp chữ ký số (.sig)", "sig"));
            int result = fileChooser.showSaveDialog(view);
            if (result == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                if (!fileToSave.getName().toLowerCase().endsWith(".sig")) {
                    fileToSave = new File(fileToSave.getAbsolutePath() + ".sig");
                }
                try {
                    StringBuilder sb = new StringBuilder();
                    sb.append("P=").append(model.getP()).append("\n");
                    sb.append("G=").append(model.getG()).append("\n");
                    sb.append("Y=").append(model.getY()).append("\n");
                    sb.append("R=").append(lastSignedR).append("\n");
                    sb.append("S=").append(lastSignedS).append("\n");
                    Files.write(fileToSave.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
                    JOptionPane.showMessageDialog(view, "Lưu chữ ký thành công tại:\n" + fileToSave.getAbsolutePath(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    showError("Lỗi khi lưu file chữ ký: " + ex.getMessage());
                }
            }
        });

        // 5. CHỌN FILE ĐỂ KIỂM TRA
        view.getBtnChooseFileToVerify().addActionListener(e -> {
            File selectedFile = chooseFile("Tài liệu & Excel (.txt, .xlsx, .pdf, .docx)", "txt", "xlsx", "pdf", "docx");
            if (selectedFile != null) {
                view.setVerifyFilePath(selectedFile.getAbsolutePath());
                String fileName = selectedFile.getName().toLowerCase();
                try {
                    if (fileName.endsWith(".txt")) {
                        String content = new String(Files.readAllBytes(selectedFile.toPath()), StandardCharsets.UTF_8);
                        view.setVerifyFileContent(content);
                    } else {
                        view.setVerifyFileContent("[THÔNG BÁO HỆ THỐNG]: Tệp " + fileName + " là định dạng nhị phân.\nBạn không thể xem nội dung tệp tại đây, nhưng vẫn có thể tiến hành xác thực.");
                    }
                } catch (Exception ex) {
                    showError("Lỗi đọc file: " + ex.getMessage());
                }
            }
        });

        // 6. TẢI LÊN CHỮ KÝ
        view.getBtnLoadSignature().addActionListener(e -> {
            File sigFile = chooseFile("Tệp chữ ký số (.sig)", "sig");
            if (sigFile != null) {
                try {
                    List<String> lines = Files.readAllLines(sigFile.toPath(), StandardCharsets.UTF_8);
                    boolean hasP = false, hasG = false, hasY = false, hasR = false, hasS = false;

                    for (String line : lines) {
                        if (line.startsWith("P=")) { view.setVerifyP(line.substring(2).trim()); hasP = true; }
                        else if (line.startsWith("G=")) { view.setVerifyG(line.substring(2).trim()); hasG = true; }
                        else if (line.startsWith("Y=")) { view.setVerifyY(line.substring(2).trim()); hasY = true; }
                        else if (line.startsWith("R=")) { view.setVerifyR(line.substring(2).trim()); hasR = true; }
                        else if (line.startsWith("S=")) { view.setVerifyS(line.substring(2).trim()); hasS = true; }
                    }

                    if (!hasP || !hasG || !hasY || !hasR || !hasS) {
                        throw new Exception("Tệp chữ ký thiếu thông tin hoặc bị hỏng cấu trúc!");
                    }
                    JOptionPane.showMessageDialog(view, "Đã tải bộ Khóa và Chữ ký thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    showError("LỖI ĐỌC CHỮ KÝ:\nTệp không hợp lệ hoặc không đúng định dạng phần mềm.\nChi tiết: " + ex.getMessage());
                }
            }
        });

        // 7. XÁC THỰC TÍNH TOÀN VẸN
        view.getBtnVerify().addActionListener(e -> {
            try {
                if (view.getVerifyFilePath().isEmpty()) throw new Exception("Vui lòng chọn file văn bản để kiểm tra!");

                BigInteger p, g, y, r, s;
                try {
                    String strP = view.getVerifyP().trim();
                    String strG = view.getVerifyG().trim();
                    String strY = view.getVerifyY().trim();
                    String strR = view.getVerifyR().trim();
                    String strS = view.getVerifyS().trim();

                    if (strP.isEmpty() || strG.isEmpty() || strY.isEmpty() || strR.isEmpty() || strS.isEmpty()) {
                        showError("LỖI NHẬP LIỆU:\nCác trường thông tin Khóa công khai và Chữ ký không được để trống!");
                        return;
                    }

                    p = new BigInteger(strP);
                    g = new BigInteger(strG);
                    y = new BigInteger(strY);
                    r = new BigInteger(strR);
                    s = new BigInteger(strS);
                } catch (NumberFormatException ex) {
                    showError("LỖI NHẬP LIỆU:\nVui lòng chỉ nhập các chữ số nguyên hợp lệ, không chứa ký tự chữ cái hay khoảng trắng vào các ô Khóa và Chữ ký!");
                    return;
                }

                // Kiểm tra ràng buộc toán học của dữ liệu vừa nhập
                model.validateVerifyInput(p, g, y, r, s);

                // Nếu dữ liệu hợp lệ, tiến hành xác thực
                BigInteger m = model.hashFile(new File(view.getVerifyFilePath()));
                boolean isValid = model.verifySignature(m, p, g, y, r, s);

                if (isValid) {
                    JOptionPane.showMessageDialog(view, "XÁC THỰC THÀNH CÔNG!\nDữ liệu hoàn toàn nguyên vẹn và chữ ký hợp lệ.", "An toàn", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    if (lastSignedHash != null) {
                        boolean isFileModified = !m.equals(lastSignedHash);
                        boolean isSigModified = !r.equals(lastSignedR) || !s.equals(lastSignedS);

                        if (isFileModified && isSigModified) {
                            showError("PHÁT HIỆN GIẢ MẠO:\n- Văn bản đã bị can thiệp sửa đổi nội dung.\n- ĐỒNG THỜI bộ Chữ ký cũng bị giả mạo!");
                        } else if (isFileModified) {
                            showError("VĂN BẢN BỊ SỬA ĐỔI:\nChữ ký không khớp vì nội dung của tệp đã bị chỉnh sửa sau khi ký!");
                        } else if (isSigModified) {
                            showError("CHỮ KÝ BỊ GIẢ MẠO:\nVăn bản giữ nguyên trạng nhưng Chữ ký  đã bị thay đổi trái phép!");
                        } else {
                            showError("XÁC THỰC THẤT BẠI:\nChữ ký không khớp với bộ khóa hoặc văn bản này.");
                        }
                    } else {
                        showError("XÁC THỰC THẤT BẠI:\nVăn bản đã bị sửa đổi hoặc chữ ký đã bị giả mạo.");
                    }
                }
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });
    }

    private File chooseFile(String description, String... extensions) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter(description, extensions));
        int result = fileChooser.showOpenDialog(view);
        if (result == JFileChooser.APPROVE_OPTION) {
            return fileChooser.getSelectedFile();
        }
        return null;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Lỗi / Cảnh Báo", JOptionPane.ERROR_MESSAGE);
    }
}