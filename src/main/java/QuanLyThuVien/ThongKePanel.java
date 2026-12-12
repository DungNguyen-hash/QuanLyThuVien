package QuanLyThuVien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ThongKePanel extends JPanel {
    private JLabel lblTongDauSach, lblTongBanSach, lblTongDocGia, lblDangMuon;
    private DefaultTableModel model;

    public ThongKePanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(241, 245, 249));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel pnlCards = new JPanel(new GridLayout(1, 4, 15, 0));
        pnlCards.setOpaque(false);

        lblTongDauSach = createStatCard(pnlCards, "TỔNG ĐẦU SÁCH", new Color(37, 99, 235));
        lblTongBanSach = createStatCard(pnlCards, "TỔNG SÁCH TRONG KHO", new Color(16, 185, 129));
        lblTongDocGia = createStatCard(pnlCards, "TỔNG ĐỘC GIẢ", new Color(245, 158, 11));
        lblDangMuon = createStatCard(pnlCards, "PHIẾU ĐANG MƯỢN", new Color(239, 68, 68));

        add(pnlCards, BorderLayout.NORTH);

        JPanel pnlCenter = new JPanel(new BorderLayout(10, 10));
        pnlCenter.setBackground(Color.WHITE);
        pnlCenter.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(Color.WHITE);
        JLabel lblSub = new JLabel("DANH SÁCH CHI TIẾT ĐỘC GIẢ ĐANG MƯỢN SÁCH");
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSub.setForeground(new Color(30, 41, 59));

        JButton btnRefresh = new JButton("Làm mới số liệu");
        btnRefresh.setBackground(new Color(37, 99, 235));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(e -> loadStats());

        pnlHeader.add(lblSub, BorderLayout.WEST);
        pnlHeader.add(btnRefresh, BorderLayout.EAST);
        pnlCenter.add(pnlHeader, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Mã Phiếu", "Tên Độc Giả", "Lớp", "Tên Sách Mượn", "Ngày Mượn", "Hẹn Trả"}, 0);
        JTable table = new JTable(model);
        styleTable(table);
        pnlCenter.add(new JScrollPane(table), BorderLayout.CENTER);

        add(pnlCenter, BorderLayout.CENTER);
        loadStats();
    }

    private JLabel createStatCard(JPanel parent, String title, Color bg) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(bg);
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(new Color(255, 255, 255, 220));

        JLabel lblVal = new JLabel("0");
        lblVal.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblVal.setForeground(Color.WHITE);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblVal, BorderLayout.CENTER);
        parent.add(card);
        return lblVal;
    }

    public void loadStats() {
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement()) {
            ResultSet rs1 = st.executeQuery("SELECT COUNT(*), ISNULL(SUM(SoLuong),0) FROM Sach");
            if (rs1.next()) {
                lblTongDauSach.setText(String.valueOf(rs1.getInt(1)));
                lblTongBanSach.setText(String.valueOf(rs1.getInt(2)));
            }
            ResultSet rs2 = st.executeQuery("SELECT COUNT(*) FROM DocGia");
            if (rs2.next()) lblTongDocGia.setText(String.valueOf(rs2.getInt(1)));

            ResultSet rs3 = st.executeQuery("SELECT COUNT(*) FROM PhieuMuon WHERE TrangThai = N'Đang mượn'");
            if (rs3.next()) lblDangMuon.setText(String.valueOf(rs3.getInt(1)));

            model.setRowCount(0);
            String sqlJoin = "SELECT pm.MaPhieu, dg.HoTen, dg.Lop, s.TenSach, pm.NgayMuon, pm.NgayHenTra " +
                             "FROM PhieuMuon pm JOIN DocGia dg ON pm.MaDG = dg.MaDG JOIN Sach s ON pm.MaSach = s.MaSach " +
                             "WHERE pm.TrangThai = N'Đang mượn'";
            ResultSet rs4 = st.executeQuery(sqlJoin);
            while (rs4.next()) {
                model.addRow(new Object[]{rs4.getString(1), rs4.getNString(2), rs4.getString(3), rs4.getNString(4), rs4.getDate(5), rs4.getDate(6)});
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(226, 232, 240));
        table.getTableHeader().setForeground(new Color(30, 41, 59));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(Color.BLACK);
    }
}