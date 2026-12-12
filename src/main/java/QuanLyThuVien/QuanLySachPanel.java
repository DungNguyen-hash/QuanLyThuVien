package QuanLyThuVien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class QuanLySachPanel extends JPanel {
    private JTextField txtMa, txtTen, txtTacGia, txtTheLoai, txtSoLuong, txtTim;
    private JTable table;
    private DefaultTableModel model;

    public QuanLySachPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(241, 245, 249));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel pnlTop = new JPanel(new BorderLayout(10, 15));
        pnlTop.setBackground(Color.WHITE);
        pnlTop.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTitle = new JLabel("QUẢN LÝ DANH MỤC SÁCH");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(30, 41, 59));
        pnlTop.add(lblTitle, BorderLayout.NORTH);

        JPanel pnlInput = new JPanel(new GridLayout(3, 4, 12, 10));
        pnlInput.setBackground(Color.WHITE);
        txtMa = new JTextField();
        txtTen = new JTextField();
        txtTacGia = new JTextField();
        txtTheLoai = new JTextField();
        txtSoLuong = new JTextField();
        txtTim = new JTextField();

        pnlInput.add(createLabel("Mã Sách:")); pnlInput.add(txtMa);
        pnlInput.add(createLabel("Tên Sách:")); pnlInput.add(txtTen);
        pnlInput.add(createLabel("Tác Giả:")); pnlInput.add(txtTacGia);
        pnlInput.add(createLabel("Thể Loại:")); pnlInput.add(txtTheLoai);
        pnlInput.add(createLabel("Số Lượng:")); pnlInput.add(txtSoLuong);
        pnlInput.add(createLabel("Tìm Tên Sách:")); pnlInput.add(txtTim);
        pnlTop.add(pnlInput, BorderLayout.CENTER);

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        pnlBtn.setBackground(Color.WHITE);
        JButton btnThem = createStyledButton("Thêm Sách", new Color(37, 99, 235));
        JButton btnSua = createStyledButton("Cập Nhật", new Color(16, 185, 129));
        JButton btnXoa = createStyledButton("Xóa Sách", new Color(239, 68, 68));
        JButton btnTim = createStyledButton("Tìm Kiếm", new Color(245, 158, 11));
        JButton btnLamMoi = createStyledButton("Làm Mới", new Color(100, 116, 139));
        pnlBtn.add(btnThem); pnlBtn.add(btnSua); pnlBtn.add(btnXoa); pnlBtn.add(btnTim); pnlBtn.add(btnLamMoi);
        pnlTop.add(pnlBtn, BorderLayout.SOUTH);

        add(pnlTop, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Mã Sách", "Tên Sách", "Tác Giả", "Thể Loại", "Số Lượng"}, 0);
        table = new JTable(model);
        ThongKePanel.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadData("");

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int r = table.getSelectedRow();
                if (r >= 0) {
                    txtMa.setText(model.getValueAt(r, 0).toString());
                    txtTen.setText(model.getValueAt(r, 1).toString());
                    txtTacGia.setText(model.getValueAt(r, 2).toString());
                    txtTheLoai.setText(model.getValueAt(r, 3).toString());
                    txtSoLuong.setText(model.getValueAt(r, 4).toString());
                }
            }
        });

        btnThem.addActionListener(e -> executeSQL("INSERT INTO Sach VALUES (?, ?, ?, ?, ?)", true));
        btnSua.addActionListener(e -> executeSQL("UPDATE Sach SET TenSach=?, TacGia=?, TheLoai=?, SoLuong=? WHERE MaSach=?", false));
        btnXoa.addActionListener(e -> deleteSach());
        btnTim.addActionListener(e -> loadData(txtTim.getText().trim()));
        btnLamMoi.addActionListener(e -> {
            txtMa.setText(""); txtTen.setText(""); txtTacGia.setText("");
            txtTheLoai.setText(""); txtSoLuong.setText(""); txtTim.setText("");
            loadData("");
        });
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(51, 65, 85));
        return lbl;
    }

    public static JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(115, 34));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void loadData(String keyword) {
        model.setRowCount(0);
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Sach WHERE TenSach LIKE ?")) {
            ps.setNString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getString(1), rs.getNString(2), rs.getNString(3), rs.getNString(4), rs.getInt(5)});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + ex.getMessage());
        }
    }

    private void executeSQL(String sql, boolean isInsert) {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (isInsert) {
                ps.setString(1, txtMa.getText().trim());
                ps.setNString(2, txtTen.getText().trim());
                ps.setNString(3, txtTacGia.getText().trim());
                ps.setNString(4, txtTheLoai.getText().trim());
                ps.setInt(5, Integer.parseInt(txtSoLuong.getText().trim()));
            } else {
                ps.setNString(1, txtTen.getText().trim());
                ps.setNString(2, txtTacGia.getText().trim());
                ps.setNString(3, txtTheLoai.getText().trim());
                ps.setInt(4, Integer.parseInt(txtSoLuong.getText().trim()));
                ps.setString(5, txtMa.getText().trim());
            }
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Thao tác thành công!");
            loadData("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
        }
    }

    private void deleteSach() {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Sach WHERE MaSach=?")) {
            ps.setString(1, txtMa.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Đã xóa sách!");
            loadData("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể xóa (sách đang có trong phiếu mượn): " + ex.getMessage());
        }
    }
}