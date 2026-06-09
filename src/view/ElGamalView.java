package view;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ElGamalView extends JFrame {
    // --- Tab 1: Key Management ---
    private JTextArea txtP, txtG, txtX, txtY;
    private JButton btnGenerateKeys;

    // --- Tab 2: Signing ---
    private JTextField txtSignFilePath;
    private JButton btnChooseFileToSign, btnSign, btnSaveSignature;
    private JTextArea txtFileContent, txtSignR, txtSignS;

    // --- Tab 3: Verification ---
    private JTextField txtVerifyFilePath;
    private JButton btnChooseFileToVerify, btnVerify, btnLoadSignature;
    private JTextArea txtVerifyFileContent;
    private JTextField txtVerifyP, txtVerifyG, txtVerifyY, txtVerifyR, txtVerifyS;

    public ElGamalView() {
        setTitle("Phần mềm chữ ký số Elgamal");
        setSize(950, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
            ImageIcon icon = new ImageIcon("img/logo.png");
            setIconImage(icon.getImage());
        } catch (Exception e) {
            System.err.println("Không tìm thấy tệp img/logo.png");
        }

        // Màu sắc gốc
        Color bgColor = new Color(240, 240, 240);
        Color textColor = new Color(50, 50, 50);
        UIManager.put("Panel.background", bgColor);
        UIManager.put("Label.foreground", textColor);

        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));

        tabbedPane.addTab("Quản lý khóa", createKeyPanel());
        tabbedPane.addTab("Ký số dữ liệu", createSignPanel());
        tabbedPane.addTab("Xác thực dữ liệu", createVerifyPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createKeyPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        btnGenerateKeys = new JButton("Sinh bộ khóa ngẫu nhiên (512 bit)");
        styleButton(btnGenerateKeys);
        panel.add(btnGenerateKeys, BorderLayout.NORTH);

        JPanel keysDetailPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        txtP = createEditableTextArea(); keysDetailPanel.add(createLabeledScrollPane("Số nguyên tố (p) - Tự nhập hoặc Sinh ngẫu nhiên:", txtP));
        txtG = createEditableTextArea(); keysDetailPanel.add(createLabeledScrollPane("Phần tử nguyên thủy (g):", txtG));
        txtX = createEditableTextArea(); keysDetailPanel.add(createLabeledScrollPane("Khóa bí mật (x):", txtX));
        txtY = createEditableTextArea(); keysDetailPanel.add(createLabeledScrollPane("Khóa công khai (y):", txtY));

        panel.add(keysDetailPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSignPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel filePanel = new JPanel(new BorderLayout(10, 10));
        btnChooseFileToSign = new JButton("Chọn tệp cần ký...");
        styleButton(btnChooseFileToSign);
        txtSignFilePath = new JTextField();
        txtSignFilePath.setEditable(false);
        styleTextField(txtSignFilePath);
        filePanel.add(btnChooseFileToSign, BorderLayout.WEST);
        filePanel.add(txtSignFilePath, BorderLayout.CENTER);

        // Bổ sung nút Lưu chữ ký kế bên nút Ký số
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnSign = new JButton("Lưu & Thực hiện Ký số");
        btnSaveSignature = new JButton("Lưu Chữ Ký");
        styleButton(btnSign);
        styleButton(btnSaveSignature);
        actionPanel.add(btnSign);
        actionPanel.add(btnSaveSignature);
        filePanel.add(actionPanel, BorderLayout.EAST);

        panel.add(filePanel, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        txtFileContent = createEditableTextArea();
        infoPanel.add(createLabeledScrollPane("Nội dung tệp (Cho phép xem và chỉnh sửa trực tiếp):", txtFileContent));
        txtSignR = createReadOnlyTextArea(); infoPanel.add(createLabeledScrollPane("Chữ ký thành phần (r):", txtSignR));
        txtSignS = createReadOnlyTextArea(); infoPanel.add(createLabeledScrollPane("Chữ ký thành phần (s):", txtSignS));

        panel.add(infoPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createVerifyPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        btnChooseFileToVerify = new JButton("Chọn tệp để kiểm tra...");
        styleButton(btnChooseFileToVerify);
        txtVerifyFilePath = new JTextField();
        txtVerifyFilePath.setEditable(false);
        styleTextField(txtVerifyFilePath);
        topPanel.add(btnChooseFileToVerify, BorderLayout.WEST);
        topPanel.add(txtVerifyFilePath, BorderLayout.CENTER);

        txtVerifyFileContent = createReadOnlyTextArea(); // Chỉ xem, không sửa ở tab Xác thực
        topPanel.add(createLabeledScrollPane("Nội dung tệp đang kiểm tra:", txtVerifyFileContent), BorderLayout.SOUTH);
        panel.add(topPanel, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new BorderLayout(10, 10));
        btnLoadSignature = new JButton("Tải Lên Chữ Ký (.sig)...");
        styleButton(btnLoadSignature);
        centerWrapper.add(btnLoadSignature, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        inputPanel.add(new JLabel("Khóa công khai (p):")); txtVerifyP = new JTextField(); styleTextField(txtVerifyP); inputPanel.add(txtVerifyP);
        inputPanel.add(new JLabel("Khóa công khai (g):")); txtVerifyG = new JTextField(); styleTextField(txtVerifyG); inputPanel.add(txtVerifyG);
        inputPanel.add(new JLabel("Khóa công khai (y):")); txtVerifyY = new JTextField(); styleTextField(txtVerifyY); inputPanel.add(txtVerifyY);
        inputPanel.add(new JLabel("Chữ ký (r):")); txtVerifyR = new JTextField(); styleTextField(txtVerifyR); inputPanel.add(txtVerifyR);
        inputPanel.add(new JLabel("Chữ ký (s):")); txtVerifyS = new JTextField(); styleTextField(txtVerifyS); inputPanel.add(txtVerifyS);
        centerWrapper.add(inputPanel, BorderLayout.CENTER);
        panel.add(centerWrapper, BorderLayout.CENTER);

        btnVerify = new JButton("Xác Thực Tính Toàn Vẹn");
        btnVerify.setFont(new Font("Arial", Font.BOLD, 16));
        styleButton(btnVerify);
        panel.add(btnVerify, BorderLayout.SOUTH);

        return panel;
    }

    // --- Helpers (Bo tròn góc và Tạo UI) ---
    private void styleButton(JButton btn) {
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(8),
                new EmptyBorder(6, 15, 6, 15)
        ));
    }

    private void styleTextField(JTextField txt) {
        txt.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(6),
                new EmptyBorder(4, 8, 4, 8)
        ));
    }

    private JTextArea createReadOnlyTextArea() {
        JTextArea area = new JTextArea();
        area.setLineWrap(true);
        area.setEditable(false);
        area.setBorder(new EmptyBorder(4, 8, 4, 8));
        return area;
    }

    private JTextArea createEditableTextArea() {
        JTextArea area = new JTextArea();
        area.setLineWrap(true);
        area.setEditable(true);
        area.setBorder(new EmptyBorder(4, 8, 4, 8));
        return area;
    }

    private JPanel createLabeledScrollPane(String labelText, JTextArea textArea) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.add(new JLabel(labelText), BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(new RoundedBorder(8));
        p.add(scrollPane, BorderLayout.CENTER);
        return p;
    }

    private static class RoundedBorder implements Border {
        private int radius;
        RoundedBorder(int radius) { this.radius = radius; }
        public Insets getBorderInsets(Component c) { return new Insets(radius / 2, radius / 2 + 2, radius / 2, radius / 2 + 2); }
        public boolean isBorderOpaque() { return false; }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
        }
    }

    // --- Getters for Buttons ---
    public JButton getBtnGenerateKeys() { return btnGenerateKeys; }
    public JButton getBtnChooseFileToSign() { return btnChooseFileToSign; }
    public JButton getBtnSign() { return btnSign; }
    public JButton getBtnSaveSignature() { return btnSaveSignature; } // Nút mới
    public JButton getBtnChooseFileToVerify() { return btnChooseFileToVerify; }
    public JButton getBtnVerify() { return btnVerify; }
    public JButton getBtnLoadSignature() { return btnLoadSignature; } // Nút mới

    // --- Getters/Setters ---
    public String getTxtP() { return txtP.getText(); }
    public String getTxtG() { return txtG.getText(); }
    public String getTxtX() { return txtX.getText(); }

    public void setTxtP(String text) { txtP.setText(text); }
    public void setTxtG(String text) { txtG.setText(text); }
    public void setTxtX(String text) { txtX.setText(text); }
    public void setTxtY(String text) { txtY.setText(text); }

    public String getSignFilePath() { return txtSignFilePath.getText(); }
    public void setSignFilePath(String path) { txtSignFilePath.setText(path); }

    public String getFileContent() { return txtFileContent.getText(); }
    public void setFileContent(String text) { txtFileContent.setText(text); }
    public void setFileContentEditable(boolean isEditable) { txtFileContent.setEditable(isEditable); }
    public boolean getFileContentEditable() { return txtFileContent.isEditable(); }

    public void setSignR(String r) { txtSignR.setText(r); }
    public void setSignS(String s) { txtSignS.setText(s); }

    public String getVerifyFilePath() { return txtVerifyFilePath.getText(); }
    public void setVerifyFilePath(String path) { txtVerifyFilePath.setText(path); }
    public void setVerifyFileContent(String text) { txtVerifyFileContent.setText(text); } // Mới

    public String getVerifyP() { return txtVerifyP.getText(); }
    public String getVerifyG() { return txtVerifyG.getText(); }
    public String getVerifyY() { return txtVerifyY.getText(); }
    public String getVerifyR() { return txtVerifyR.getText(); }
    public String getVerifyS() { return txtVerifyS.getText(); }

    public void setVerifyP(String text) { txtVerifyP.setText(text); } // Mới
    public void setVerifyG(String text) { txtVerifyG.setText(text); } // Mới
    public void setVerifyY(String text) { txtVerifyY.setText(text); } // Mới
    public void setVerifyR(String text) { txtVerifyR.setText(text); } // Mới
    public void setVerifyS(String text) { txtVerifyS.setText(text); } // Mới
}