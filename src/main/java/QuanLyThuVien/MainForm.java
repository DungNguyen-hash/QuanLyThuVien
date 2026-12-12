package QuanLyThuVien;

import javax.swing.*;
import java.awt.*;

public class MainForm extends JFrame {
    private JPanel pnlContent;
    private CardLayout cardLayout;
    private ThongKePanel thongKePanel;

    public MainForm() {
        setTitle("HỆ THỐNG QUẢN LÝ THƯ VIỆN - LỚP TH30.12");
        setSize(1080, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(new Color(30, 41, 59));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel lblBrand = new JLabel("THƯ VIỆN HUBT");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblBrand);

        JLabel lblSub = new JLabel("Hệ thống quản trị");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(148, 163, 184));
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblSub);
        sidebar.add(Box.createRigidArea(new Dimension(0, 30)));

        cardLayout = new CardLayout();
        pnlContent = new JPanel(cardLayout);

        thongKePanel = new ThongKePanel();
        pnlContent.add(thongKePanel, "THONGKE");
        pnlContent.add(new QuanLySachPanel(), "SACH");
        pnlContent.add(new QuanLyDocGiaPanel(), "DOCGIA");
        pnlContent.add(new QuanLyMuonTraPanel(), "MUONTRA");

        addMenuButton(sidebar, "Tổng Quan & Thống Kê", "THONGKE");
        addMenuButton(sidebar, "Quản Lý Sách", "SACH");
        addMenuButton(sidebar, "Quản Lý Độc Giả", "DOCGIA");
        addMenuButton(sidebar, "Quản Lý Mượn Trả", "MUONTRA");

        sidebar.add(Box.createVerticalGlue());

        JButton btnLogout = new JButton("Đăng Xuất");
        btnLogout.setMaximumSize(new Dimension(200, 40));
        btnLogout.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogout.setBackground(new Color(220, 38, 38));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> {
            new LoginForm().setVisible(true);
            this.dispose();
        });
        sidebar.add(btnLogout);

        add(sidebar, BorderLayout.WEST);
        add(pnlContent, BorderLayout.CENTER);
    }

    private void addMenuButton(JPanel sidebar, String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(200, 44));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBackground(new Color(51, 65, 85));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            if (cardName.equals("THONGKE")) thongKePanel.loadStats();
            cardLayout.show(pnlContent, cardName);
        });

        sidebar.add(btn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}