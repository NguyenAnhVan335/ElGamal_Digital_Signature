package view;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.text.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class ElGamalView extends JFrame {
    // --- Tab 1: Key Management ---
    private JTextArea txtP, txtG, txtX, txtY;
    private JButton btnGenerateKeys, btnManualKeys, btnRefreshKeys;

    // --- Tab 2: Signing ---
    private JTextField txtSignFilePath;
    private JButton btnChooseFileToSign, btnSaveFile, btnSign, btnSaveSignature, btnRefreshSign;

    private JPanel signContentCards;
    private JTextArea txtSignFileContent;       // TXT thô
    private JLabel lblSignImageContent;         // Ảnh / placeholder
    private JEditorPane editorSignContent;      // HTML render cũ (dùng cho fallback hoặc verify)
    private JPanel signImageListPanel;          // PDF pages

    // Thành phần sửa đổi mới cho DOCX và XLSX (Tab Ký số)
    private JTextPane textPaneDocx;
    private JToolBar docxToolBar;
    private JTable tableXlsx;

    private JTextArea txtSignR, txtSignS;

    // --- Tab 3: Verification ---
    private JTextField txtVerifyFilePath;
    private JButton btnChooseFileToVerify, btnLoadKey, btnLoadSignature, btnVerify, btnRefreshVerify;

    private JPanel verifyContentCards;
    private JTextArea txtVerifyFileContent;
    private JLabel lblVerifyImageContent;
    private JEditorPane editorVerifyContent;
    private JPanel verifyImageListPanel;

    private JTextField txtVerifyP, txtVerifyG, txtVerifyY, txtVerifyR, txtVerifyS;

    // Card names
    public static final String CARD_TEXT   = "TEXT";
    public static final String CARD_IMAGE  = "IMAGE";
    public static final String CARD_EDITOR = "EDITOR";
    public static final String CARD_PAGES  = "PAGES";
    public static final String CARD_DOCX   = "DOCX";
    public static final String CARD_XLSX   = "XLSX";

    public ElGamalView() {
        setTitle("Phần mềm chữ ký số Elgamal");
        setSize(950, 780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try { setIconImage(new ImageIcon("img/logo.png").getImage()); } catch (Exception e) {}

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

    // ===================== TAB 1: QUẢN LÝ KHÓA =====================
    private JPanel createKeyPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel topButtonPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        btnGenerateKeys = new JButton("Sinh bộ khóa ngẫu nhiên (512 bit)");
        btnManualKeys   = new JButton("Xác thực Khóa thủ công");
        btnRefreshKeys  = new JButton("Làm mới");
        styleButton(btnGenerateKeys); styleButton(btnManualKeys); styleButton(btnRefreshKeys);
        topButtonPanel.add(btnGenerateKeys);
        topButtonPanel.add(btnManualKeys);
        topButtonPanel.add(btnRefreshKeys);
        panel.add(topButtonPanel, BorderLayout.NORTH);

        JPanel keysDetailPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        txtP = createEditableTextArea(); keysDetailPanel.add(createLabeledScrollPane("Số nguyên tố (p):", txtP));
        txtG = createEditableTextArea(); keysDetailPanel.add(createLabeledScrollPane("Phần tử nguyên thủy (g):", txtG));
        txtX = createEditableTextArea(); keysDetailPanel.add(createLabeledScrollPane("Khóa bí mật (x):", txtX));
        txtY = createReadOnlyTextArea(); keysDetailPanel.add(createLabeledScrollPane("Khóa công khai (y):", txtY));

        panel.add(keysDetailPanel, BorderLayout.CENTER);
        return panel;
    }

    // ===================== TAB 2: KÝ SỐ =====================
    private JPanel createSignPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel filePanel = new JPanel(new BorderLayout(10, 10));
        btnChooseFileToSign = new JButton("Chọn tệp..."); styleButton(btnChooseFileToSign);
        txtSignFilePath = new JTextField(); txtSignFilePath.setEditable(false); styleTextField(txtSignFilePath);
        filePanel.add(btnChooseFileToSign, BorderLayout.WEST);
        filePanel.add(txtSignFilePath, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        btnRefreshSign   = new JButton("Làm mới");
        btnSaveFile      = new JButton("Lưu Tệp");
        btnSign          = new JButton("Thực hiện Ký số");
        btnSaveSignature = new JButton("Lưu Chữ Ký");
        styleButton(btnRefreshSign); styleButton(btnSaveFile); styleButton(btnSign); styleButton(btnSaveSignature);
        actionPanel.add(btnRefreshSign); actionPanel.add(btnSaveFile); actionPanel.add(btnSign); actionPanel.add(btnSaveSignature);
        filePanel.add(actionPanel, BorderLayout.SOUTH);
        panel.add(filePanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        signContentCards = new JPanel(new CardLayout());

        // Card TEXT – TXT thô
        txtSignFileContent = createEditableTextArea();
        JScrollPane textScroll = new JScrollPane(txtSignFileContent);
        textScroll.setBorder(new RoundedBorder(8));
        signContentCards.add(textScroll, CARD_TEXT);

        // Card IMAGE – Ảnh đơn
        lblSignImageContent = new JLabel("", SwingConstants.CENTER);
        JScrollPane imageScroll = new JScrollPane(lblSignImageContent);
        imageScroll.setBorder(new RoundedBorder(8));
        imageScroll.getViewport().setBackground(Color.WHITE);
        signContentCards.add(imageScroll, CARD_IMAGE);

        // Card EDITOR – HTML render (fallback cũ)
        editorSignContent = new JEditorPane();
        editorSignContent.setEditable(false);
        editorSignContent.setContentType("text/html");
        JScrollPane editorScroll = new JScrollPane(editorSignContent);
        editorScroll.setBorder(new RoundedBorder(8));
        signContentCards.add(editorScroll, CARD_EDITOR);

        // Card PAGES – PDF render nhiều trang
        signImageListPanel = new JPanel();
        signImageListPanel.setLayout(new BoxLayout(signImageListPanel, BoxLayout.Y_AXIS));
        signImageListPanel.setBackground(Color.DARK_GRAY);
        JScrollPane pagesScroll = new JScrollPane(signImageListPanel);
        pagesScroll.setBorder(new RoundedBorder(8));
        pagesScroll.getViewport().setBackground(Color.DARK_GRAY);
        signContentCards.add(pagesScroll, CARD_PAGES);

        // Card DOCX – Trình soạn thảo văn bản phong phú
        JPanel docxPanel = new JPanel(new BorderLayout());
        docxToolBar = new JToolBar();
        docxToolBar.setFloatable(false);
        setupDocxToolBar(docxToolBar);
        textPaneDocx = new JTextPane();
        textPaneDocx.setEditorKit(new StyledEditorKit());
        JScrollPane docxScroll = new JScrollPane(textPaneDocx);
        docxScroll.setBorder(new RoundedBorder(8));
        docxPanel.add(docxToolBar, BorderLayout.NORTH);
        docxPanel.add(docxScroll, BorderLayout.CENTER);
        signContentCards.add(docxPanel, CARD_DOCX);

        // Card XLSX – Sửa đổi bảng ô dữ liệu trực tiếp
        tableXlsx = new JTable();
        tableXlsx.setFillsViewportHeight(true);
        JScrollPane xlsxScroll = new JScrollPane(tableXlsx);
        xlsxScroll.setBorder(new RoundedBorder(8));
        signContentCards.add(xlsxScroll, CARD_XLSX);

        JPanel wrapperContent = new JPanel(new BorderLayout(0, 3));
        wrapperContent.add(new JLabel("Nội dung tệp:"), BorderLayout.NORTH);
        wrapperContent.add(signContentCards, BorderLayout.CENTER);
        centerPanel.add(wrapperContent, BorderLayout.CENTER);

        JPanel sigPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        sigPanel.setPreferredSize(new Dimension(0, 60));
        txtSignR = createReadOnlyTextArea(); sigPanel.add(createLabeledScrollPane("Chữ ký (r):", txtSignR));
        txtSignS = createReadOnlyTextArea(); sigPanel.add(createLabeledScrollPane("Chữ ký (s):", txtSignS));
        centerPanel.add(sigPanel, BorderLayout.SOUTH);

        panel.add(centerPanel, BorderLayout.CENTER);
        return panel;
    }

    private void setupDocxToolBar(JToolBar toolBar) {
        JButton btnBold = new JButton(new StyledEditorKit.BoldAction());
        btnBold.setText("B"); btnBold.setFont(new Font("Arial", Font.BOLD, 12));
        JButton btnItalic = new JButton(new StyledEditorKit.ItalicAction());
        btnItalic.setText("I"); btnItalic.setFont(new Font("Arial", Font.ITALIC, 12));
        JButton btnUnderline = new JButton(new StyledEditorKit.UnderlineAction());
        btnUnderline.setText("U"); btnUnderline.setFont(new Font("Arial", Font.CENTER_BASELINE, 12));

        JComboBox<String> comboSize = new JComboBox<>(new String[]{"10", "12", "14", "16", "18", "20", "24"});
        comboSize.setSelectedItem("12");
        comboSize.setMaximumSize(new Dimension(50, 25));
        comboSize.addActionListener(e -> {
            String sizeStr = (String) comboSize.getSelectedItem();
            if (sizeStr != null) {
                new StyledEditorKit.FontSizeAction("size", Integer.parseInt(sizeStr)).actionPerformed(e);
            }
        });

        toolBar.add(btnBold); toolBar.add(btnItalic); toolBar.add(btnUnderline);
        toolBar.addSeparator();
        toolBar.add(new JLabel(" Cỡ chữ: ")); toolBar.add(comboSize);
    }

    // ===================== TAB 3: XÁC THỰC =====================
    private JPanel createVerifyPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        JPanel fileRow = new JPanel(new BorderLayout(10, 0));
        btnChooseFileToVerify = new JButton("Chọn tệp kiểm tra"); styleButton(btnChooseFileToVerify);
        txtVerifyFilePath = new JTextField(); txtVerifyFilePath.setEditable(false); styleTextField(txtVerifyFilePath);
        fileRow.add(btnChooseFileToVerify, BorderLayout.WEST);
        fileRow.add(txtVerifyFilePath, BorderLayout.CENTER);
        topPanel.add(fileRow, BorderLayout.NORTH);

        verifyContentCards = new JPanel(new CardLayout());

        txtVerifyFileContent = createReadOnlyTextArea();
        JScrollPane vTextScroll = new JScrollPane(txtVerifyFileContent);
        vTextScroll.setBorder(new RoundedBorder(8));
        verifyContentCards.add(vTextScroll, CARD_TEXT);

        lblVerifyImageContent = new JLabel("", SwingConstants.CENTER);
        JScrollPane vImageScroll = new JScrollPane(lblVerifyImageContent);
        vImageScroll.setBorder(new RoundedBorder(8));
        vImageScroll.getViewport().setBackground(Color.WHITE);
        verifyContentCards.add(vImageScroll, CARD_IMAGE);

        editorVerifyContent = new JEditorPane();
        editorVerifyContent.setEditable(false);
        editorVerifyContent.setContentType("text/html");
        JScrollPane vEditorScroll = new JScrollPane(editorVerifyContent);
        vEditorScroll.setBorder(new RoundedBorder(8));
        verifyContentCards.add(vEditorScroll, CARD_EDITOR);

        verifyImageListPanel = new JPanel();
        verifyImageListPanel.setLayout(new BoxLayout(verifyImageListPanel, BoxLayout.Y_AXIS));
        verifyImageListPanel.setBackground(Color.DARK_GRAY);
        JScrollPane vPagesScroll = new JScrollPane(verifyImageListPanel);
        vPagesScroll.setBorder(new RoundedBorder(8));
        vPagesScroll.getViewport().setBackground(Color.DARK_GRAY);
        verifyContentCards.add(vPagesScroll, CARD_PAGES);

        JPanel wrapperContent = new JPanel(new BorderLayout(0, 3));
        wrapperContent.add(new JLabel("Nội dung tệp đang kiểm tra:"), BorderLayout.NORTH);
        wrapperContent.add(verifyContentCards, BorderLayout.CENTER);
        wrapperContent.setPreferredSize(new Dimension(0, 220));
        topPanel.add(wrapperContent, BorderLayout.SOUTH);
        panel.add(topPanel, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new BorderLayout(10, 10));

        JPanel loadButtonPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        btnLoadKey       = new JButton("Tải lên Khóa");
        btnLoadSignature = new JButton("Tải lên Chữ ký");
        btnRefreshVerify = new JButton("Làm mới");
        styleButton(btnLoadKey); styleButton(btnLoadSignature); styleButton(btnRefreshVerify);
        loadButtonPanel.add(btnLoadKey); loadButtonPanel.add(btnLoadSignature); loadButtonPanel.add(btnRefreshVerify);
        centerWrapper.add(loadButtonPanel, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new GridLayout(5, 1, 0, 5));
        txtVerifyP = new JTextField(); inputPanel.add(createHorizontalField("Khóa công khai (p):", txtVerifyP));
        txtVerifyG = new JTextField(); inputPanel.add(createHorizontalField("Khóa công khai (g):", txtVerifyG));
        txtVerifyY = new JTextField(); inputPanel.add(createHorizontalField("Khóa công khai (y):", txtVerifyY));
        txtVerifyR = new JTextField(); inputPanel.add(createHorizontalField("Chữ ký (r):", txtVerifyR));
        txtVerifyS = new JTextField(); inputPanel.add(createHorizontalField("Chữ ký (s):", txtVerifyS));
        centerWrapper.add(inputPanel, BorderLayout.CENTER);
        panel.add(centerWrapper, BorderLayout.CENTER);

        btnVerify = new JButton("Xác Thực Tính Toàn Vẹn");
        styleButton(btnVerify);
        panel.add(btnVerify, BorderLayout.SOUTH);

        return panel;
    }

    // ===================== CardLayout CONTROL =====================

    public void showSignTextContent(String text, boolean editable) {
        CardLayout cl = (CardLayout)(signContentCards.getLayout());
        cl.show(signContentCards, CARD_TEXT);
        txtSignFileContent.setText(text);
        txtSignFileContent.setCaretPosition(0);
        txtSignFileContent.setEditable(editable);
    }

    public void showSignImageContent(Icon imageIcon) {
        CardLayout cl = (CardLayout)(signContentCards.getLayout());
        cl.show(signContentCards, CARD_IMAGE);
        lblSignImageContent.setIcon(imageIcon);
    }

    public void showSignHtmlContent(String html) {
        CardLayout cl = (CardLayout)(signContentCards.getLayout());
        cl.show(signContentCards, CARD_EDITOR);
        editorSignContent.setText(html);
        editorSignContent.setCaretPosition(0);
    }

    public void showSignPageImages(java.util.List<BufferedImage> pages) {
        CardLayout cl = (CardLayout)(signContentCards.getLayout());
        signImageListPanel.removeAll();
        for (BufferedImage img : pages) {
            JLabel lbl = new JLabel(new ImageIcon(img));
            lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            lbl.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            signImageListPanel.add(lbl);
        }
        signImageListPanel.revalidate();
        signImageListPanel.repaint();
        cl.show(signContentCards, CARD_PAGES);
    }

    public void showSignDocxContent(StyledDocument doc) {
        CardLayout cl = (CardLayout)(signContentCards.getLayout());
        cl.show(signContentCards, CARD_DOCX);
        if (doc != null) {
            textPaneDocx.setStyledDocument(doc);
        } else {
            textPaneDocx.setDocument(textPaneDocx.getEditorKit().createDefaultDocument());
        }
        textPaneDocx.setCaretPosition(0);
    }

    public void showSignXlsxContent(javax.swing.table.DefaultTableModel tableModel) {
        CardLayout cl = (CardLayout)(signContentCards.getLayout());
        cl.show(signContentCards, CARD_XLSX);
        tableXlsx.setModel(tableModel);
    }

    public void showVerifyTextContent(String text) {
        CardLayout cl = (CardLayout)(verifyContentCards.getLayout());
        cl.show(verifyContentCards, CARD_TEXT);
        txtVerifyFileContent.setText(text);
        txtVerifyFileContent.setCaretPosition(0);
    }

    public void showVerifyImageContent(Icon imageIcon) {
        CardLayout cl = (CardLayout)(verifyContentCards.getLayout());
        cl.show(verifyContentCards, CARD_IMAGE);
        lblVerifyImageContent.setIcon(imageIcon);
    }

    public void showVerifyHtmlContent(String html) {
        CardLayout cl = (CardLayout)(verifyContentCards.getLayout());
        cl.show(verifyContentCards, CARD_EDITOR);
        editorVerifyContent.setText(html);
        editorVerifyContent.setCaretPosition(0);
    }

    public void showVerifyPageImages(java.util.List<BufferedImage> pages) {
        CardLayout cl = (CardLayout)(verifyContentCards.getLayout());
        verifyImageListPanel.removeAll();
        for (BufferedImage img : pages) {
            JLabel lbl = new JLabel(new ImageIcon(img));
            lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            lbl.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            verifyImageListPanel.add(lbl);
        }
        verifyImageListPanel.revalidate();
        verifyImageListPanel.repaint();
        cl.show(verifyContentCards, CARD_PAGES);
    }

    // ===================== HELPERS =====================
    private JPanel createHorizontalField(String labelText, JTextField textField) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        JLabel label = new JLabel(labelText);
        label.setPreferredSize(new Dimension(130, 25));
        p.add(label, BorderLayout.WEST);
        styleTextField(textField);
        p.add(textField, BorderLayout.CENTER);
        return p;
    }
    private void styleButton(JButton btn) {
        btn.setFocusPainted(false); btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(8), new EmptyBorder(6, 15, 6, 15)));
    }
    private void styleTextField(JTextField txt) {
        txt.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(6), new EmptyBorder(4, 8, 4, 8)));
    }
    private JTextArea createReadOnlyTextArea() {
        JTextArea area = new JTextArea(); area.setLineWrap(true); area.setEditable(false); area.setBorder(new EmptyBorder(4, 8, 4, 8)); return area;
    }
    private JTextArea createEditableTextArea() {
        JTextArea area = new JTextArea(); area.setLineWrap(true); area.setEditable(true); area.setBorder(new EmptyBorder(4, 8, 4, 8)); return area;
    }
    private JPanel createLabeledScrollPane(String labelText, JTextArea textArea) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.add(new JLabel(labelText), BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(textArea); scrollPane.setBorder(new RoundedBorder(8));
        p.add(scrollPane, BorderLayout.CENTER);
        return p;
    }

    private static class RoundedBorder implements Border {
        private int radius;
        RoundedBorder(int radius) { this.radius = radius; }
        public Insets getBorderInsets(Component c) { return new Insets(radius/2, radius/2+2, radius/2, radius/2+2); }
        public boolean isBorderOpaque() { return false; }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.LIGHT_GRAY); g2.drawRoundRect(x, y, width-1, height-1, radius, radius);
        }
    }

    // ===================== GETTERS =====================
    public JButton getBtnGenerateKeys()       { return btnGenerateKeys; }
    public JButton getBtnManualKeys()         { return btnManualKeys; }
    public JButton getBtnRefreshKeys()        { return btnRefreshKeys; }
    public JButton getBtnChooseFileToSign()   { return btnChooseFileToSign; }
    public JButton getBtnSaveFile()           { return btnSaveFile; }
    public JButton getBtnSign()               { return btnSign; }
    public JButton getBtnSaveSignature()      { return btnSaveSignature; }
    public JButton getBtnRefreshSign()        { return btnRefreshSign; }
    public JButton getBtnChooseFileToVerify() { return btnChooseFileToVerify; }
    public JButton getBtnLoadKey()            { return btnLoadKey; }
    public JButton getBtnLoadSignature()      { return btnLoadSignature; }
    public JButton getBtnVerify()             { return btnVerify; }
    public JButton getBtnRefreshVerify()      { return btnRefreshVerify; }

    public String getTxtP() { return txtP.getText(); }
    public String getTxtG() { return txtG.getText(); }
    public String getTxtX() { return txtX.getText(); }
    public void setTxtP(String text) { txtP.setText(text); }
    public void setTxtG(String text) { txtG.setText(text); }
    public void setTxtX(String text) { txtX.setText(text); }
    public void setTxtY(String text) { txtY.setText(text); }

    public String getSignFilePath()         { return txtSignFilePath.getText(); }
    public void   setSignFilePath(String p) { txtSignFilePath.setText(p); }
    public String getSignFileTextContent()  { return txtSignFileContent.getText(); }
    public boolean isSignFileTextEditable() { return txtSignFileContent.isEditable(); }
    public void setSignR(String r) { txtSignR.setText(r); }
    public void setSignS(String s) { txtSignS.setText(s); }

    public JTextPane getTextPaneDocx()      { return textPaneDocx; }
    public JTable getTableXlsx()            { return tableXlsx; }
    public JButton getBtnSaveFileComponent(){ return btnSaveFile; }

    public String getVerifyFilePath()         { return txtVerifyFilePath.getText(); }
    public void   setVerifyFilePath(String p) { txtVerifyFilePath.setText(p); }

    public String getVerifyP() { return txtVerifyP.getText(); }
    public String getVerifyG() { return txtVerifyG.getText(); }
    public String getVerifyY() { return txtVerifyY.getText(); }
    public String getVerifyR() { return txtVerifyR.getText(); }
    public String getVerifyS() { return txtVerifyS.getText(); }
    public void setVerifyP(String text) { txtVerifyP.setText(text); }
    public void setVerifyG(String text) { txtVerifyG.setText(text); }
    public void setVerifyY(String text) { txtVerifyY.setText(text); }
    public void setVerifyR(String text) { txtVerifyR.setText(text); }
    public void setVerifyS(String text) { txtVerifyS.setText(text); }
}