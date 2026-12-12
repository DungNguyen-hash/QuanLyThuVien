package QuanLyThuVien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class QuanLyDocGiaPanel extends JPanel {
    private JTextField txtMaDG, txtHoTen, txtLop, txtSDT, txtTim;
    private JTable table;
    private DefaultTableModel model;

    public QuanLyDocGiaPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(241, 245, 249));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel pnlTop = new JPanel(new BorderLayout(10, 15));
        pnlTop.setBackground(Color.WHITE);
        pnlTop.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTitle = new JLabel("QUẢN LÝ HỒ SƠ ĐỘC GIẢ");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(30, 41, 59));
        pnlTop.add(lblTitle, BorderLayout.NORTH);

        JPanel pnlInput = new JPanel(new GridLayout(3, 4, 12, 10));
        pnlInput.setBackground(Color.WHITE);
        txtMaDG = new JTextField();
        txtHoTen = new JTextField();
        txtLop = new JTextField();
        txtSDT = new JTextField();
        txtTim = new JTextField();

        pnlInput.add(createLabel("Mã Độc Giả:")); pnlInput.add(txtMaDG);
        pnlInput.add(createLabel("Họ Tên:")); pnlInput.add(txtHoTen);
        pnlInput.add(createLabel("Lớp:")); pnlInput.add(txtLop);
        pnlInput.add(createLabel("Số Điện Thoại:")); pnlInput.add(txtSDT);
        pnlInput.add(createLabel("Tìm Họ Tên:")); pnlInput.add(txtTim);
        pnlInput.add(new JLabel("")); pnlInput.add(new JLabel(""));
        pnlTop.add(pnlInput, BorderLayout.CENTER);

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        pnlBtn.setBackground(Color.WHITE);
        JButton btnThem = QuanLySachPanel.createStyledButton("Thêm ĐG", new Color(37, 99, 235));
        JButton btnSua = QuanLySachPanel.createStyledButton("Cập Nhật", new Color(16, 185, 129));
        JButton btnXoa = QuanLySachPanel.createStyledButton("Xóa ĐG", new Color(239, 68, 68));
        JButton btnTim = QuanLySachPanel.createStyledButton("Tìm Kiếm", new Color(245, 158, 11));
        JButton btnLamMoi = QuanLySachPanel.createStyledButton("Làm Mới", new Color(100, 116, 139));
        pnlBtn.add(btnThem); pnlBtn.add(btnSua); pnlBtn.add(btnXoa); pnlBtn.add(btnTim); pnlBtn.add(btnLamMoi);
        pnlTop.add(pnlBtn, BorderLayout.SOUTH);

        add(pnlTop, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Mã ĐG", "Họ Tên", "Lớp", "Số Điện Thoại"}, 0);
        table = new JTable(model);
        ThongKePanel.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadData("");

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int r = table.getSelectedRow();
                if (r >= 0) {
                    txtMaDG.setText(model.getValueAt(r, 0).toString());
                    txtHoTen.setText(model.getValueAt(r, 1).toString());
                    txtLop.setText(model.getValueAt(r, 2).toString());
                    txtSDT.setText(model.getValueAt(r, 3).toString());
                }
            }
        });

        btnThem.addActionListener(e -> executeSQL("INSERT INTO DocGia VALUES (?, ?, ?, ?)", true));
        btnSua.addActionListener(e -> executeSQL("UPDATE DocGia SET HoTen=?, Lop=?, SoDienThoai=? WHERE MaDG=?", false));
        btnXoa.addActionListener(e -> deleteDG());
        btnTim.addActionListener(e -> loadData(txtTim.getText().trim()));
        btnLamMoi.addActionListener(e -> {
            txtMaDG.setText(""); txtHoTen.setText(""); txtLop.setText(""); txtSDT.setText(""); txtTim.setText("");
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
             PreparedStatement ps = c.prepareStatement("SELECT * FROM DocGia WHERE HoTen LIKE ?")) {
            ps.setNString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getString(1), rs.getNString(2), rs.getString(3), rs.getString(4)});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
        }
    }

    private void executeSQL(String sql, boolean isInsert) {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (isInsert) {
                ps.setString(1, txtMaDG.getText().trim());
                ps.setNString(2, txtHoTen.getText().trim());
                ps.setString(3, txtLop.getText().trim());
                ps.setString(4, txtSDT.getText().trim());
            } else {
                ps.setNString(1, txtHoTen.getText().trim());
                ps.setString(2, txtLop.getText().trim());
                ps.setString(3, txtSDT.getText().trim());
                ps.setString(4, txtMaDG.getText().trim());
            }
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Thao tác thành công!");
            loadData("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
        }
    }

    private void deleteDG() {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM DocGia WHERE MaDG=?")) {
            ps.setString(1, txtMaDG.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Đã xóa độc giả!");
            loadData("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể xóa (độc giả đang có phiếu mượn): " + ex.getMessage());
        }
    }
}