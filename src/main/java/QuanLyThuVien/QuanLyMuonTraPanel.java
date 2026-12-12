package QuanLyThuVien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class QuanLyMuonTraPanel extends JPanel {
    private JTextField txtMaPhieu, txtMaDG, txtMaSach, txtNgayMuon, txtNgayHenTra, txtTim;
    private JComboBox<String> cboTrangThai;
    private JTable table;
    private DefaultTableModel model;

    public QuanLyMuonTraPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(241, 245, 249));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel pnlTop = new JPanel(new BorderLayout(10, 15));
        pnlTop.setBackground(Color.WHITE);
        pnlTop.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTitle = new JLabel("QUẢN LÝ PHIẾU MƯỢN - TRẢ SÁCH");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(30, 41, 59));
        pnlTop.add(lblTitle, BorderLayout.NORTH);

        JPanel pnlInput = new JPanel(new GridLayout(4, 4, 12, 10));
        pnlInput.setBackground(Color.WHITE);
        txtMaPhieu = new JTextField();
        txtMaDG = new JTextField();
        txtMaSach = new JTextField();
        txtNgayMuon = new JTextField("2026-12-12");
        txtNgayHenTra = new JTextField("2026-12-26");
        cboTrangThai = new JComboBox<>(new String[]{"Đang mượn", "Đã trả"});
        txtTim = new JTextField();

        pnlInput.add(createLabel("Mã Phiếu:")); pnlInput.add(txtMaPhieu);
        pnlInput.add(createLabel("Mã Độc Giả:")); pnlInput.add(txtMaDG);
        pnlInput.add(createLabel("Mã Sách:")); pnlInput.add(txtMaSach);
        pnlInput.add(createLabel("Ngày Mượn (YYYY-MM-DD):")); pnlInput.add(txtNgayMuon);
        pnlInput.add(createLabel("Ngày Hẹn Trả (YYYY-MM-DD):")); pnlInput.add(txtNgayHenTra);
        pnlInput.add(createLabel("Trạng Thái:")); pnlInput.add(cboTrangThai);
        pnlInput.add(createLabel("Tìm theo Mã ĐG:")); pnlInput.add(txtTim);
        pnlInput.add(new JLabel("")); pnlInput.add(new JLabel(""));
        pnlTop.add(pnlInput, BorderLayout.CENTER);

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        pnlBtn.setBackground(Color.WHITE);
        JButton btnThem = QuanLySachPanel.createStyledButton("Lập Phiếu", new Color(37, 99, 235));
        JButton btnSua = QuanLySachPanel.createStyledButton("Trả / Cập Nhật", new Color(16, 185, 129));
        JButton btnXoa = QuanLySachPanel.createStyledButton("Xóa Phiếu", new Color(239, 68, 68));
        JButton btnTim = QuanLySachPanel.createStyledButton("Tìm Kiếm", new Color(245, 158, 11));
        JButton btnLamMoi = QuanLySachPanel.createStyledButton("Làm Mới", new Color(100, 116, 139));
        pnlBtn.add(btnThem); pnlBtn.add(btnSua); pnlBtn.add(btnXoa); pnlBtn.add(btnTim); pnlBtn.add(btnLamMoi);
        pnlTop.add(pnlBtn, BorderLayout.SOUTH);

        add(pnlTop, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Mã Phiếu", "Mã ĐG", "Mã Sách", "Ngày Mượn", "Ngày Hẹn Trả", "Trạng Thái"}, 0);
        table = new JTable(model);
        ThongKePanel.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadData("");

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int r = table.getSelectedRow();
                if (r >= 0) {
                    txtMaPhieu.setText(model.getValueAt(r, 0).toString());
                    txtMaDG.setText(model.getValueAt(r, 1).toString());
                    txtMaSach.setText(model.getValueAt(r, 2).toString());
                    txtNgayMuon.setText(model.getValueAt(r, 3).toString());
                    txtNgayHenTra.setText(model.getValueAt(r, 4).toString());
                    cboTrangThai.setSelectedItem(model.getValueAt(r, 5).toString());
                }
            }
        });

        btnThem.addActionListener(e -> executeSQL("INSERT INTO PhieuMuon VALUES (?, ?, ?, ?, ?, ?)", true));
        btnSua.addActionListener(e -> executeSQL("UPDATE PhieuMuon SET MaDG=?, MaSach=?, NgayMuon=?, NgayHenTra=?, TrangThai=? WHERE MaPhieu=?", false));
        btnXoa.addActionListener(e -> deletePhieu());
        btnTim.addActionListener(e -> loadData(txtTim.getText().trim()));
        btnLamMoi.addActionListener(e -> {
            txtMaPhieu.setText(""); txtMaDG.setText(""); txtMaSach.setText(""); txtTim.setText("");
            loadData("");
        });
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(51, 65, 85));
        return lbl;
    }

    private void loadData(String keyword) {
        model.setRowCount(0);
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM PhieuMuon WHERE MaDG LIKE ?")) {
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getDate(4), rs.getDate(5), rs.getNString(6)});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
        }
    }

    private void executeSQL(String sql, boolean isInsert) {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (isInsert) {
                ps.setString(1, txtMaPhieu.getText().trim());
                ps.setString(2, txtMaDG.getText().trim());
                ps.setString(3, txtMaSach.getText().trim());
                ps.setDate(4, Date.valueOf(txtNgayMuon.getText().trim()));
                ps.setDate(5, Date.valueOf(txtNgayHenTra.getText().trim()));
                ps.setNString(6, cboTrangThai.getSelectedItem().toString());
            } else {
                ps.setString(1, txtMaDG.getText().trim());
                ps.setString(2, txtMaSach.getText().trim());
                ps.setDate(3, Date.valueOf(txtNgayMuon.getText().trim()));
                ps.setDate(4, Date.valueOf(txtNgayHenTra.getText().trim()));
                ps.setNString(5, cboTrangThai.getSelectedItem().toString());
                ps.setString(6, txtMaPhieu.getText().trim());
            }
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Thao tác thành công!");
            loadData("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi (Kiểm tra lại Mã ĐG / Mã Sách có tồn tại không): " + ex.getMessage());
        }
    }

    private void deletePhieu() {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM PhieuMuon WHERE MaPhieu=?")) {
            ps.setString(1, txtMaPhieu.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Đã xóa phiếu mượn!");
            loadData("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
        }
    }
}