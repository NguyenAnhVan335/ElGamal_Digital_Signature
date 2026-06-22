package controller;

import model.ElGamalModel;
import view.ElGamalView;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class ElGamalController {
    private ElGamalModel model;
    private ElGamalView view;

    private BigInteger lastSignedHash = null;
    private BigInteger lastSignedR    = null;
    private BigInteger lastSignedS    = null;

    public ElGamalController(ElGamalModel model, ElGamalView view) {
        this.model = model;
        this.view  = view;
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
                JOptionPane.showMessageDialog(view, "Sinh khóa thành công!");
            } catch (Exception ex) { showError("Lỗi khi sinh khóa: " + ex.getMessage()); }
        });

        // 2. KHÓA THỦ CÔNG
        view.getBtnManualKeys().addActionListener(e -> {
            try {
                String strP = view.getTxtP().trim();
                String strG = view.getTxtG().trim();
                String strX = view.getTxtX().trim();
                if (strP.isEmpty() || strG.isEmpty() || strX.isEmpty()) {
                    showError("Không được bỏ trống các trường Khóa (p, g, x)."); return;
                }
                model.setManualKeys(new BigInteger(strP), new BigInteger(strG), new BigInteger(strX));
                view.setTxtY(model.getY().toString());
                JOptionPane.showMessageDialog(view, "Xác nhận: Khóa thủ công hoàn toàn hợp lệ!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) { showError("LỖI NHẬP LIỆU:\np, g, x phải là số nguyên hợp lệ!"); }
            catch (Exception ex) { showError(ex.getMessage()); }
        });

        // LÀM MỚI TAB 1
        view.getBtnRefreshKeys().addActionListener(e -> {
            view.setTxtP(""); view.setTxtG(""); view.setTxtX(""); view.setTxtY("");
            JOptionPane.showMessageDialog(view, "Đã làm mới Tab Quản lý Khóa.");
        });

        // 3. CHỌN FILE ĐỂ KÝ
        view.getBtnChooseFileToSign().addActionListener(e -> {
            File file = chooseFile("Tài liệu, Excel & Ảnh (.txt, .docx, .xlsx, .pdf, .png, .jpg)",
                    "txt", "docx", "xlsx", "pdf", "png", "jpg", "jpeg");
            if (file != null) {
                view.setSignFilePath(file.getAbsolutePath());
                displayFileContent(file, false);
            }
        });

        // 4. LƯU TỆP (Hỗ trợ .txt, .docx, .xlsx)
        view.getBtnSaveFile().addActionListener(e -> {
            String path = view.getSignFilePath();
            if (path.isEmpty()) {
                showError("Không có tệp nào đang được thao tác để lưu chỉnh sửa!");
                return;
            }
            String name = path.toLowerCase();
            try {
                if (name.endsWith(".txt")) {
                    Files.write(new File(path).toPath(), view.getSignFileTextContent().getBytes(StandardCharsets.UTF_8));
                    JOptionPane.showMessageDialog(view, "Lưu nội dung tệp .txt thành công!");
                } else if (name.endsWith(".docx")) {
                    saveDocxFile(new File(path));
                } else if (name.endsWith(".xlsx") || name.endsWith(".xls")) {
                    saveXlsxFile(new File(path));
                } else {
                    showError("Định dạng tệp này không hỗ trợ lưu chỉnh sửa trực tiếp từ hệ thống!");
                }
            } catch (Exception ex) {
                showError("Lỗi khi thực hiện lưu dữ liệu: " + ex.getMessage());
            }
        });

        // LÀM MỚI TAB 2
        view.getBtnRefreshSign().addActionListener(e -> {
            view.setSignFilePath("");
            view.showSignTextContent("", false);
            view.setSignR(""); view.setSignS("");
            lastSignedHash = null; lastSignedR = null; lastSignedS = null;
            JOptionPane.showMessageDialog(view, "Đã làm mới Tab Ký số.");
        });

        // 5. THỰC HIỆN KÝ SỐ
        view.getBtnSign().addActionListener(e -> {
            if (view.getSignFilePath().isEmpty()) { showError("Vui lòng chọn file cần ký!"); return; }
            if (model.getP() == null) { showError("Vui lòng sinh khóa hoặc Xác thực khóa thủ công ở Tab Quản lý khóa trước."); return; }

            // Nếu người dùng đang sửa Grid/Bảng tính Excel, hãy đảm bảo dừng chế độ chỉnh sửa ô để lấy dữ liệu cuối cùng
            if (view.getTableXlsx().isEditing()) {
                view.getTableXlsx().getCellEditor().stopCellEditing();
            }

            try {
                BigInteger m = model.hashFile(new File(view.getSignFilePath()));
                BigInteger[] signature = model.signData(m);
                lastSignedHash = m; lastSignedR = signature[0]; lastSignedS = signature[1];
                view.setSignR(signature[0].toString());
                view.setSignS(signature[1].toString());
                JOptionPane.showMessageDialog(view, "Ký số thành công!");
            } catch (Exception ex) { showError("Lỗi khi ký số: " + ex.getMessage()); }
        });

        // 6. XUẤT FILE CHỮ KÝ & KHÓA
        view.getBtnSaveSignature().addActionListener(e -> {
            if (lastSignedR == null) { showError("Vui lòng ký một tệp trước khi xuất!"); return; }
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Nhập tên cơ sở để lưu bộ Khóa & Chữ ký (2 files)");
            if (fc.showSaveDialog(view) == JFileChooser.APPROVE_OPTION) {
                String basePath = fc.getSelectedFile().getAbsolutePath();
                if (basePath.endsWith(".sig") || basePath.endsWith(".key"))
                    basePath = basePath.substring(0, basePath.length() - 4);
                try {
                    Files.write(new File(basePath + "_Khoa.key").toPath(),
                            ("P=" + model.getP() + "\nG=" + model.getG() + "\nY=" + model.getY()).getBytes(StandardCharsets.UTF_8));
                    Files.write(new File(basePath + "_ChuKy.sig").toPath(),
                            ("R=" + lastSignedR + "\nS=" + lastSignedS).getBytes(StandardCharsets.UTF_8));
                    JOptionPane.showMessageDialog(view, "Đã xuất an toàn ra 2 file Khóa và Chữ ký:\n1. "
                            + new File(basePath + "_Khoa.key").getName() + "\n2. "
                            + new File(basePath + "_ChuKy.sig").getName());
                } catch (Exception ex) { showError("Lỗi khi lưu: " + ex.getMessage()); }
            }
        });

        // 7. CHỌN FILE KIỂM TRA
        view.getBtnChooseFileToVerify().addActionListener(e -> {
            File file = chooseFile("Tài liệu, Excel & Ảnh (.txt, .docx, .xlsx, .pdf, .png, .jpg)",
                    "txt", "docx", "xlsx", "pdf", "png", "jpg", "jpeg");
            if (file != null) {
                view.setVerifyFilePath(file.getAbsolutePath());
                displayFileContent(file, true);
            }
        });

        // 8. TẢI LÊN KHÓA (.KEY)
        view.getBtnLoadKey().addActionListener(e -> {
            File keyFile = chooseFile("Tệp Khóa (.key)", "key");
            if (keyFile != null) {
                try {
                    for (String line : Files.readAllLines(keyFile.toPath(), StandardCharsets.UTF_8)) {
                        if (line.startsWith("P=")) view.setVerifyP(line.substring(2).trim());
                        else if (line.startsWith("G=")) view.setVerifyG(line.substring(2).trim());
                        else if (line.startsWith("Y=")) view.setVerifyY(line.substring(2).trim());
                    }
                    JOptionPane.showMessageDialog(view, "Đã nạp Khóa thành công!");
                } catch (Exception ex) { showError("Lỗi đọc Khóa: " + ex.getMessage()); }
            }
        });

        // 9. TẢI LÊN CHỮ KÝ (.SIG)
        view.getBtnLoadSignature().addActionListener(e -> {
            File sigFile = chooseFile("Tệp Chữ Ký (.sig)", "sig");
            if (sigFile != null) {
                try {
                    for (String line : Files.readAllLines(sigFile.toPath(), StandardCharsets.UTF_8)) {
                        if (line.startsWith("R=")) view.setVerifyR(line.substring(2).trim());
                        else if (line.startsWith("S=")) view.setVerifyS(line.substring(2).trim());
                    }
                    JOptionPane.showMessageDialog(view, "Đã nạp Chữ ký thành công!");
                } catch (Exception ex) { showError("Lỗi đọc Chữ ký: " + ex.getMessage()); }
            }
        });

        // LÀM MỚI TAB 3
        view.getBtnRefreshVerify().addActionListener(e -> {
            view.setVerifyFilePath("");
            view.showVerifyTextContent("");
            view.setVerifyP(""); view.setVerifyG(""); view.setVerifyY("");
            view.setVerifyR(""); view.setVerifyS("");
            JOptionPane.showMessageDialog(view, "Đã làm mới Tab Xác thực.");
        });

        // 10. XÁC THỰC
        view.getBtnVerify().addActionListener(e -> {
            try {
                if (view.getVerifyFilePath().isEmpty()) throw new Exception("Vui lòng chọn file văn bản để kiểm tra!");
                BigInteger p = new BigInteger(view.getVerifyP().trim());
                BigInteger g = new BigInteger(view.getVerifyG().trim());
                BigInteger y = new BigInteger(view.getVerifyY().trim());
                BigInteger r = new BigInteger(view.getVerifyR().trim());
                BigInteger s = new BigInteger(view.getVerifyS().trim());

                model.validateVerifyInput(p, g, y, r, s);
                BigInteger m = model.hashFile(new File(view.getVerifyFilePath()));

                if (model.verifySignature(m, p, g, y, r, s)) {
                    JOptionPane.showMessageDialog(view,
                            "XÁC THỰC THÀNH CÔNG!\nDữ liệu hoàn toàn nguyên vẹn và chữ ký hợp lệ.",
                            "An toàn", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    if (lastSignedHash != null) {
                        boolean isFileMod = !m.equals(lastSignedHash);
                        boolean isSigMod  = !r.equals(lastSignedR) || !s.equals(lastSignedS);
                        if (isFileMod && isSigMod) showError("VĂN BẢN BỊ SỬA ĐỔI VÀ CHỮ KÝ CŨNG BỊ LÀM GIẢ!");
                        else if (isFileMod)         showError("VĂN BẢN BỊ SỬA ĐỔI:\nNội dung tệp đã bị chỉnh sửa sau khi ký!");
                        else if (isSigMod)          showError("CHỮ KÝ BỊ GIẢ MẠO:\nChữ ký đính kèm đã bị sửa đổi!");
                        else                        showError("XÁC THỰC THẤT BẠI: Khóa hoặc chữ ký không khớp.");
                    } else {
                        showError("XÁC THỰC THẤT BẠI:\nVăn bản đã bị sửa hoặc chữ ký bị giả mạo.");
                    }
                }
            } catch (Exception ex) { showError("Lỗi: " + ex.getMessage()); }
        });
    }

    // ===================== HIỂN THỊ FILE =====================

    private void displayFileContent(File file, boolean isVerifyTab) {
        String name = file.getName().toLowerCase();
        view.getBtnSaveFileComponent().setEnabled(!isVerifyTab); // Chỉ mở nút Lưu ở Tab Ký số

        try {
            if (name.endsWith(".txt")) {
                renderTxt(file, isVerifyTab);
            } else if (name.endsWith(".docx")) {
                if (isVerifyTab) {
                    renderDocxAsHtmlFallback(file); // Verify thì hiển thị HTML xem tĩnh
                } else {
                    renderDocxEditable(file);       // Ký số thì nạp dạng Rich-Text Editor
                }
            } else if (name.endsWith(".xlsx") || name.endsWith(".xls")) {
                if (isVerifyTab) {
                    renderXlsxAsHtmlFallback(file); // Verify thì hiển thị HTML xem tĩnh
                } else {
                    renderXlsxEditable(file);       // Ký số thì nạp vào JTable
                }
            } else if (name.endsWith(".pdf")) {
                view.getBtnSaveFileComponent().setEnabled(false);
                renderPdf(file, isVerifyTab);
            } else if (name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg")) {
                view.getBtnSaveFileComponent().setEnabled(false);
                renderImage(file, isVerifyTab);
            } else {
                view.getBtnSaveFileComponent().setEnabled(false);
                renderFallback(file, isVerifyTab);
            }
        } catch (Exception ex) {
            showError("Lỗi đọc file: " + ex.getMessage());
        }
    }

    // ---------- TXT ----------
    private void renderTxt(File file, boolean isVerifyTab) throws Exception {
        String content = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        if (isVerifyTab) view.showVerifyTextContent(content);
        else             view.showSignTextContent(content, true);
    }

    // ---------- DOCX SỬA ĐỔI ĐƯỢC (Tab Ký Số) ----------
    private void renderDocxEditable(File file) {
        try {
            Class<?> xwpfDocClass  = Class.forName("org.apache.poi.xwpf.usermodel.XWPFDocument");
            Class<?> xwpfParaClass = Class.forName("org.apache.poi.xwpf.usermodel.XWPFParagraph");
            Class<?> xwpfRunClass  = Class.forName("org.apache.poi.xwpf.usermodel.XWPFRun");

            java.io.InputStream fis = new java.io.FileInputStream(file);
            Object doc = xwpfDocClass.getConstructor(java.io.InputStream.class).newInstance(fis);

            DefaultStyledDocument styledDoc = new DefaultStyledDocument();

            @SuppressWarnings("unchecked")
            List<Object> paragraphs = (List<Object>) xwpfDocClass.getMethod("getParagraphs").invoke(doc);
            for (Object para : paragraphs) {
                @SuppressWarnings("unchecked")
                List<Object> runs = (List<Object>) xwpfParaClass.getMethod("getRuns").invoke(para);

                if (runs.isEmpty()) {
                    styledDoc.insertString(styledDoc.getLength(), "\n", null);
                    continue;
                }

                for (Object run : runs) {
                    String text = (String) xwpfRunClass.getMethod("getText", int.class).invoke(run, 0);
                    if (text == null) continue;

                    Boolean bold   = (Boolean) xwpfRunClass.getMethod("isBold").invoke(run);
                    Boolean italic = (Boolean) xwpfRunClass.getMethod("isItalic").invoke(run);
                    Integer size   = (Integer) xwpfRunClass.getMethod("getFontSize").invoke(run);

                    SimpleAttributeSet attrs = new SimpleAttributeSet();
                    if (Boolean.TRUE.equals(bold))   StyleConstants.setBold(attrs, true);
                    if (Boolean.TRUE.equals(italic)) StyleConstants.setItalic(attrs, true);
                    if (size != null && size > 0)    StyleConstants.setFontSize(attrs, size);
                    else                             StyleConstants.setFontSize(attrs, 12);

                    styledDoc.insertString(styledDoc.getLength(), text, attrs);
                }
                styledDoc.insertString(styledDoc.getLength(), "\n", null);
            }
            fis.close();
            view.showSignDocxContent(styledDoc);

        } catch (Exception e) {
            showError("Không thể nạp trình sửa đổi DOCX. Lỗi: " + e.getMessage());
        }
    }

    // ---------- LƯU PHIÊN BẢN DOCX BẰNG POI ----------
    private void saveDocxFile(File file) {
        try {
            Class<?> xwpfDocClass  = Class.forName("org.apache.poi.xwpf.usermodel.XWPFDocument");
            Class<?> xwpfParaClass = Class.forName("org.apache.poi.xwpf.usermodel.XWPFParagraph");
            Class<?> xwpfRunClass  = Class.forName("org.apache.poi.xwpf.usermodel.XWPFRun");

            Object doc = xwpfDocClass.getDeclaredConstructor().newInstance();
            StyledDocument styledDoc = view.getTextPaneDocx().getStyledDocument();

            int totalLen = styledDoc.getLength();
            int currentPos = 0;

            Object currentPara = xwpfDocClass.getMethod("createParagraph").invoke(doc);

            while (currentPos < totalLen) {
                Element element = styledDoc.getCharacterElement(currentPos);
                int endPos = element.getEndOffset();
                if (endPos > totalLen) endPos = totalLen;

                int lengthToRead = endPos - currentPos;
                String segmentText = styledDoc.getText(currentPos, lengthToRead);

                AttributeSet attrs = element.getAttributes();
                boolean isBold   = StyleConstants.isBold(attrs);
                boolean isItalic = StyleConstants.isItalic(attrs);
                int fontSize     = StyleConstants.getFontSize(attrs);

                // Cắt theo các dòng xuống hàng
                String[] parts = segmentText.split("\n", -1);
                for (int i = 0; i < parts.length; i++) {
                    if (!parts[i].isEmpty()) {
                        Object run = xwpfParaClass.getMethod("createRun").invoke(currentPara);
                        xwpfRunClass.getMethod("setText", String.class).invoke(run, parts[i]);
                        xwpfRunClass.getMethod("setBold", boolean.class).invoke(run, isBold);
                        xwpfRunClass.getMethod("setItalic", boolean.class).invoke(run, isItalic);
                        xwpfRunClass.getMethod("setFontSize", int.class).invoke(run, fontSize);
                    }
                    if (i < parts.length - 1) {
                        currentPara = xwpfDocClass.getMethod("createParagraph").invoke(doc);
                    }
                }
                currentPos = endPos;
            }

            FileOutputStream fos = new FileOutputStream(file);
            xwpfDocClass.getMethod("write", java.io.OutputStream.class).invoke(doc, fos);
            fos.close();
            xwpfDocClass.getMethod("close").invoke(doc);

            JOptionPane.showMessageDialog(view, "Đã lưu cập nhật thay đổi file thành công!");

        } catch (Exception ex) {
            showError("Thất bại khi lưu file Word: " + ex.getMessage());
        }
    }

    // ---------- XLSX SỬA ĐỔI ĐƯỢC (Tab Ký Số) ----------
    private void renderXlsxEditable(File file) {
        try {
            Class<?> wbFactClass = Class.forName("org.apache.poi.ss.usermodel.WorkbookFactory");
            Class<?> wbClass     = Class.forName("org.apache.poi.ss.usermodel.Workbook");
            Class<?> sheetClass  = Class.forName("org.apache.poi.ss.usermodel.Sheet");
            Class<?> rowClass    = Class.forName("org.apache.poi.ss.usermodel.Row");
            Class<?> cellClass   = Class.forName("org.apache.poi.ss.usermodel.Cell");
            Class<?> dataFormatterClass = Class.forName("org.apache.poi.ss.usermodel.DataFormatter");

            java.io.InputStream fis = new java.io.FileInputStream(file);
            Object wb = wbFactClass.getMethod("create", java.io.InputStream.class).invoke(null, fis);
            Object formatter = dataFormatterClass.getDeclaredConstructor().newInstance();

            int numSheets = (Integer) wbClass.getMethod("getNumberOfSheets").invoke(wb);
            if (numSheets == 0) { fis.close(); return; }

            Object sheet = wbClass.getMethod("getSheetAt", int.class).invoke(wb, 0);
            int lastRowIdx = (Integer) sheetClass.getMethod("getLastRowNum").invoke(sheet);

            // Tìm số cột tối đa để định cấu hình cho Grid Model
            int maxCols = 0;
            for (int r = 0; r <= lastRowIdx; r++) {
                Object row = sheetClass.getMethod("getRow", int.class).invoke(sheet, r);
                if (row != null) {
                    short lastCol = (Short) rowClass.getMethod("getLastCellNum").invoke(row);
                    if (lastCol > maxCols) maxCols = lastCol;
                }
            }
            if (maxCols == 0) maxCols = 5; // Dự phòng tối thiểu

            DefaultTableModel tableModel = new DefaultTableModel(lastRowIdx + 1, maxCols);

            for (int ri = 0; ri <= lastRowIdx; ri++) {
                Object row = sheetClass.getMethod("getRow", int.class).invoke(sheet, ri);
                if (row == null) continue;

                short lastCol = (Short) rowClass.getMethod("getLastCellNum").invoke(row);
                for (int ci = 0; ci < lastCol; ci++) {
                    Object cell = rowClass.getMethod("getCell", int.class).invoke(row, ci);
                    if (cell != null) {
                        String cellVal = (String) dataFormatterClass.getMethod("formatCellValue",
                                Class.forName("org.apache.poi.ss.usermodel.Cell")).invoke(formatter, cell);
                        tableModel.setValueAt(cellVal, ri, ci);
                    }
                }
            }
            fis.close();
            wbClass.getMethod("close").invoke(wb);

            view.showSignXlsxContent(tableModel);

        } catch (Exception e) {
            showError("Không thể nạp trình sửa đổi dạng bảng XLSX. Lỗi: " + e.getMessage());
        }
    }

    // ---------- LƯU PHIÊN BẢN XLSX BẰNG POI ----------
    private void saveXlsxFile(File file) {
        try {
            Class<?> xswbClass = Class.forName("org.apache.poi.xssf.usermodel.XSSFWorkbook");
            Class<?> wbClass   = Class.forName("org.apache.poi.ss.usermodel.Workbook");
            Class<?> sheetClass = Class.forName("org.apache.poi.ss.usermodel.Sheet");
            Class<?> rowClass   = Class.forName("org.apache.poi.ss.usermodel.Row");
            Class<?> cellClass  = Class.forName("org.apache.poi.ss.usermodel.Cell");

            Object wb = xswbClass.getDeclaredConstructor().newInstance();
            Object sheet = wbClass.getMethod("createSheet", String.class).invoke(wb, "Sheet1");

            DefaultTableModel tableModel = (DefaultTableModel) view.getTableXlsx().getModel();
            int rows = tableModel.getRowCount();
            int cols = tableModel.getColumnCount();

            for (int r = 0; r < rows; r++) {
                Object row = sheetClass.getMethod("createRow", int.class).invoke(sheet, r);
                for (int c = 0; c < cols; c++) {
                    Object value = tableModel.getValueAt(r, c);
                    if (value != null) {
                        Object cell = rowClass.getMethod("createCell", int.class).invoke(row, c);
                        cellClass.getMethod("setCellValue", String.class).invoke(cell, value.toString());
                    }
                }
            }

            FileOutputStream fos = new FileOutputStream(file);
            wbClass.getMethod("write", java.io.OutputStream.class).invoke(wb, fos);
            fos.close();
            wbClass.getMethod("close").invoke(wb);

            JOptionPane.showMessageDialog(view, "Đã lưu cập nhật thay đổi file thành công!");

        } catch (Exception ex) {
            showError("Thất bại khi lưu file Excel: " + ex.getMessage());
        }
    }

    // ---------- DOCX Render Xem Tĩnh (Tab Xác Thực) ----------
    private void renderDocxAsHtmlFallback(File file) throws Exception {
        Class<?> xwpfDocClass = Class.forName("org.apache.poi.xwpf.usermodel.XWPFDocument");
        Class<?> xwpfParaClass = Class.forName("org.apache.poi.xwpf.usermodel.XWPFParagraph");
        Class<?> xwpfTableCellClass = Class.forName("org.apache.poi.xwpf.usermodel.XWPFTableCell");

        java.io.InputStream fis = new java.io.FileInputStream(file);
        Object doc = xwpfDocClass.getConstructor(java.io.InputStream.class).newInstance(fis);

        StringBuilder html = new StringBuilder("<html><body>");
        @SuppressWarnings("unchecked")
        List<Object> paragraphs = (List<Object>) xwpfDocClass.getMethod("getParagraphs").invoke(doc);
        for (Object para : paragraphs) {
            String txt = (String) xwpfParaClass.getMethod("getText").invoke(para);
            if (txt != null) html.append("<p>").append(escapeHtml(txt)).append("</p>");
        }
        html.append("</body></html>");
        fis.close();
        view.showVerifyHtmlContent(html.toString());
    }

    // ---------- XLSX Render Xem Tĩnh (Tab Xác Thực) ----------
    private void renderXlsxAsHtmlFallback(File file) throws Exception {
        Class<?> wbFactClass = Class.forName("org.apache.poi.ss.usermodel.WorkbookFactory");
        Class<?> wbClass = Class.forName("org.apache.poi.ss.usermodel.Workbook");
        Class<?> sheetClass = Class.forName("org.apache.poi.ss.usermodel.Sheet");
        Class<?> rowClass   = Class.forName("org.apache.poi.ss.usermodel.Row");
        Class<?> dataFormatterClass = Class.forName("org.apache.poi.ss.usermodel.DataFormatter");

        java.io.InputStream fis = new java.io.FileInputStream(file);
        Object wb = wbFactClass.getMethod("create", java.io.InputStream.class).invoke(null, fis);
        Object formatter = dataFormatterClass.getDeclaredConstructor().newInstance();

        StringBuilder html = new StringBuilder("<html><body><table border='1'>");
        Object sheet = wbClass.getMethod("getSheetAt", int.class).invoke(wb, 0);
        int lastRow = (Integer) sheetClass.getMethod("getLastRowNum").invoke(sheet);

        for (int ri = 0; ri <= lastRow; ri++) {
            Object row = sheetClass.getMethod("getRow", int.class).invoke(sheet, ri);
            if (row == null) continue;
            html.append("<tr>");
            short lastCol = (Short) rowClass.getMethod("getLastCellNum").invoke(row);
            for (int ci = 0; ci < lastCol; ci++) {
                Object cell = rowClass.getMethod("getCell", int.class).invoke(row, ci);
                String cellVal = "";
                if (cell != null) {
                    cellVal = (String) dataFormatterClass.getMethod("formatCellValue",
                            Class.forName("org.apache.poi.ss.usermodel.Cell")).invoke(formatter, cell);
                }
                html.append("<td>").append(escapeHtml(cellVal)).append("</td>");
            }
            html.append("</tr>");
        }
        html.append("</table></body></html>");
        fis.close();
        view.showVerifyHtmlContent(html.toString());
    }

    // ---------- PDF ----------
    private void renderPdf(File file, boolean isVerifyTab) {
        try {
            Class<?> pdDocClass    = Class.forName("org.apache.pdfbox.pdmodel.PDDocument");
            Class<?> rendererClass = Class.forName("org.apache.pdfbox.rendering.PDFRenderer");

            Object pdDoc;
            try {
                Class<?> loaderClass = Class.forName("org.apache.pdfbox.Loader");
                pdDoc = loaderClass.getMethod("loadPDF", File.class).invoke(null, file);
            } catch (ClassNotFoundException ex2) {
                pdDoc = pdDocClass.getMethod("load", File.class).invoke(null, file);
            }

            Object renderer = rendererClass.getConstructor(pdDocClass).newInstance(pdDoc);
            int numPages = (Integer) pdDocClass.getMethod("getNumberOfPages").invoke(pdDoc);
            List<BufferedImage> pages = new ArrayList<>();

            for (int i = 0; i < numPages; i++) {
                BufferedImage img = (BufferedImage) rendererClass
                        .getMethod("renderImageWithDPI", int.class, float.class)
                        .invoke(renderer, i, 150f);
                pages.add(scaleImageToWidth(img, 880));
            }
            pdDocClass.getMethod("close").invoke(pdDoc);

            if (isVerifyTab) view.showVerifyPageImages(pages);
            else             view.showSignPageImages(pages);

        } catch (Exception e) {
            showError("Lỗi khi đọc PDF: " + e.getMessage());
            renderFallback(file, isVerifyTab);
        }
    }

    // ---------- Ảnh PNG/JPG ----------
    private void renderImage(File file, boolean isVerifyTab) {
        ImageIcon icon = new ImageIcon(file.getAbsolutePath());
        if (isVerifyTab) view.showVerifyImageContent(icon);
        else             view.showSignImageContent(icon);
    }

    // ---------- Fallback ----------
    private void renderFallback(File file, boolean isVerifyTab) {
        String ext = "";
        int dotIdx = file.getName().lastIndexOf(".");
        if (dotIdx >= 0) ext = file.getName().substring(dotIdx + 1).toUpperCase();

        BufferedImage img = new BufferedImage(600, 200, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(Color.WHITE); g2d.fillRect(0, 0, 600, 200);
        g2d.setColor(new Color(230, 230, 230)); g2d.fillRoundRect(20, 20, 560, 160, 20, 20);
        g2d.setColor(Color.GRAY); g2d.drawRoundRect(20, 20, 560, 160, 20, 20);
        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("Arial", Font.BOLD, 20));
        g2d.drawString("ĐỊNH DẠNG: " + ext, 40, 65);
        g2d.setFont(new Font("Arial", Font.PLAIN, 14));
        g2d.drawString("Không thể xem trực tiếp định dạng này.", 40, 100);
        g2d.drawString("(Thêm thư viện phù hợp vào classpath để mở rộng hỗ trợ.)", 40, 125);
        g2d.setColor(new Color(30, 130, 30));
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString("✓ Sẵn sàng để Ký số hoặc Xác thực!", 40, 165);
        g2d.dispose();

        ImageIcon icon = new ImageIcon(img);
        if (isVerifyTab) view.showVerifyImageContent(icon);
        else             view.showSignImageContent(icon);
    }

    // ===================== HELPERS =====================

    private BufferedImage scaleImageToWidth(BufferedImage src, int maxWidth) {
        if (src.getWidth() <= maxWidth) return src;
        double scale = (double) maxWidth / src.getWidth();
        int newH = (int)(src.getHeight() * scale);
        BufferedImage scaled = new BufferedImage(maxWidth, newH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = scaled.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, maxWidth, newH, null);
        g.dispose();
        return scaled;
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("\n", "<br/>");
    }

    private File chooseFile(String description, String... extensions) {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter(description, extensions));
        if (fc.showOpenDialog(view) == JFileChooser.APPROVE_OPTION) return fc.getSelectedFile();
        return null;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Lỗi / Cảnh Báo", JOptionPane.ERROR_MESSAGE);
    }
}