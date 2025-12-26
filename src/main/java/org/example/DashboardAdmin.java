package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;

public class DashboardAdmin {

    private static final String FILE_ADMIN = "admin.txt";
    private static final String FILE_DOSEN = "dosen.txt";
    private static final String FILE_MHS   = "mahasiswa.txt";
    private static final String FILE_ABSEN = "absensi.txt";

    public static void show(String adminName) {
        JFrame frame = new JFrame("Dashboard Admin - " + adminName);
        frame.setSize(1300, 600);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        /* ===== HEADER ===== */
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        header.add(new JLabel("Dashboard Admin - " + adminName), BorderLayout.WEST);
        frame.add(header, BorderLayout.NORTH);

        /* ===== FOOTER ===== */
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnLogout = new JButton("Logout");
        footer.add(btnLogout);
        frame.add(footer, BorderLayout.SOUTH);

        /* ===== TAB ===== */
        JTabbedPane tabPane = new JTabbedPane();

        /* ===== TAB MANAJEMEN USER ===== */
        JPanel panelUser = new JPanel(new BorderLayout(10, 10));
        panelUser.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] kolomUser = {"Username", "Password", "Role", "Matkul"};
        DefaultTableModel modelUser = new DefaultTableModel(kolomUser, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tableUser = new JTable(modelUser);
        panelUser.add(new JScrollPane(tableUser), BorderLayout.CENTER);

        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Tambah");
        JButton btnEdit   = new JButton("Edit");
        JButton btnHapus  = new JButton("Hapus");

        panelBtn.add(btnTambah);
        panelBtn.add(btnEdit);
        panelBtn.add(btnHapus);

        panelUser.add(panelBtn, BorderLayout.SOUTH);
        tabPane.add("Manajemen User", panelUser);

        /* ===== TAB REKAP ABSENSI ===== */
        JPanel panelAbsen = new JPanel(new BorderLayout(10, 10));
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JComboBox<String> cbDosen  = new JComboBox<>();
        JComboBox<String> cbMatkul = new JComboBox<>();
        JButton btnFilter = new JButton("Tampilkan");
        JButton btnHapusRekapan = new JButton("Hapus Rekapan");

        filterPanel.add(new JLabel("Dosen:"));
        filterPanel.add(cbDosen);
        filterPanel.add(new JLabel("Matkul:"));
        filterPanel.add(cbMatkul);
        filterPanel.add(btnFilter);
        filterPanel.add(btnHapusRekapan);

        panelAbsen.add(filterPanel, BorderLayout.NORTH);

        String[] kolomAbsen = {
                "Tanggal","Dosen","Matkul",
                "Mahasiswa","Status","Jam Mulai","Jam Selesai"
        };

        DefaultTableModel modelAbsen = new DefaultTableModel(kolomAbsen, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tableAbsen = new JTable(modelAbsen);
        panelAbsen.add(new JScrollPane(tableAbsen), BorderLayout.CENTER);

        tabPane.add("Rekap Absensi", panelAbsen);
        frame.add(tabPane, BorderLayout.CENTER);

        /* ===== LOAD DATA ===== */
        loadAllUser(modelUser);
        loadDosen(cbDosen);
        loadMatkul(cbMatkul);

        cbDosen.addActionListener(e ->
                loadMatkulByDosen(cbMatkul, (String) cbDosen.getSelectedItem()));

        btnFilter.addActionListener(e ->
                loadAbsensi(modelAbsen,
                        (String) cbDosen.getSelectedItem(),
                        (String) cbMatkul.getSelectedItem()));

        /* ===== ACTION USER ===== */
        btnTambah.addActionListener(e -> tambahUser(frame, modelUser));
        btnEdit.addActionListener(e -> editUser(frame, tableUser, modelUser));

        btnHapus.addActionListener(e -> {
            int row = tableUser.getSelectedRow();
            if (row == -1) return;

            String user = (String) modelUser.getValueAt(row, 0);
            String role = (String) modelUser.getValueAt(row, 2);

            File file = new File(getFileByRole(role));
            List<String> list = new ArrayList<>();

            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (!line.startsWith(user + "|")) list.add(line);
                }
            } catch (IOException ignored) {}

            try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
                for (String s : list) pw.println(s);
            } catch (IOException ignored) {}

            loadAllUser(modelUser);
            loadDosen(cbDosen);
            loadMatkul(cbMatkul);
        });

        btnLogout.addActionListener(e -> {
            frame.dispose();
            new LoginAbsensi();
        });

        frame.setVisible(true);
    }

    /* ================= DATA ================= */

    private static void loadAllUser(DefaultTableModel model) {
        model.setRowCount(0);
        loadUserWithMatkul(FILE_ADMIN, "admin", model);
        loadUserWithMatkul(FILE_DOSEN, "dosen", model);
        loadUserWithMatkul(FILE_MHS,   "mahasiswa", model);
    }

    private static void loadUserWithMatkul(String file, String role, DefaultTableModel model) {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split("\\|");
                String matkul = d.length == 3 ? d[2] : "-";
                model.addRow(new Object[]{d[0], d[1], role, matkul});
            }
        } catch (IOException ignored) {}
    }

    private static void loadDosen(JComboBox<String> cb) {
        cb.removeAllItems();
        cb.addItem("Semua");
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_DOSEN))) {
            String line;
            while ((line = br.readLine()) != null) {
                cb.addItem(line.split("\\|")[0]);
            }
        } catch (IOException ignored) {}
    }

    private static void loadMatkul(JComboBox<String> cb) {
        cb.removeAllItems();
        cb.addItem("Semua");
        Set<String> set = new LinkedHashSet<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_DOSEN))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split("\\|");
                if (d.length == 3 && !d[2].equals("-")) {
                    for (String m : d[2].split(",")) set.add(m.trim());
                }
            }
        } catch (IOException ignored) {}
        for (String m : set) cb.addItem(m);
    }

    private static void loadMatkulByDosen(JComboBox<String> cb, String dosen) {
        cb.removeAllItems();
        if (dosen == null || dosen.equals("Semua")) {
            loadMatkul(cb);
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_DOSEN))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split("\\|");
                if (d[0].equals(dosen) && d.length == 3) {
                    for (String m : d[2].split(",")) cb.addItem(m.trim());
                }
            }
        } catch (IOException ignored) {}
    }

    private static void loadAbsensi(DefaultTableModel model, String dosen, String matkul) {
        model.setRowCount(0);
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_ABSEN))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split("\\|");
                if (d.length >= 7) {
                    boolean okD = dosen.equals("Semua") || d[1].equals(dosen);
                    boolean okM = matkul.equals("Semua") || d[2].equals(matkul);
                    if (okD && okM) {
                        model.addRow(new Object[]{
                                d[0], d[1], d[2],
                                d[3], d[4], d[5], d[6]
                        });
                    }
                }
            }
        } catch (IOException ignored) {}
    }

    /* ================= CRUD USER ================= */

    private static String getFileByRole(String role) {
        return role.equals("admin") ? FILE_ADMIN :
                role.equals("dosen") ? FILE_DOSEN : FILE_MHS;
    }

    private static void tambahUser(JFrame frame, DefaultTableModel model) {
        JTextField tfUser = new JTextField();
        JTextField tfPass = new JTextField();
        JComboBox<String> cbRole = new JComboBox<>(new String[]{"admin","dosen","mahasiswa"});

        Object[] form = {
                "Username:", tfUser,
                "Password:", tfPass,
                "Role:", cbRole
        };

        if (JOptionPane.showConfirmDialog(
                frame, form, "Tambah User",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        try (PrintWriter pw = new PrintWriter(new FileWriter(
                getFileByRole(cbRole.getSelectedItem().toString()), true))) {

            if (!cbRole.getSelectedItem().equals("admin"))
                pw.println(tfUser.getText()+"|"+tfPass.getText()+"|-");
            else
                pw.println(tfUser.getText()+"|"+tfPass.getText());

        } catch (IOException ignored) {}

        loadAllUser(model);
    }

    private static void editUser(JFrame frame, JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) return;

        String oldUser = (String) model.getValueAt(row, 0);
        String role    = (String) model.getValueAt(row, 2);

        JTextField tfUser = new JTextField(oldUser);
        JTextField tfPass = new JTextField((String) model.getValueAt(row, 1));

        Object[] form = {"Username:", tfUser, "Password:", tfPass};
        if (JOptionPane.showConfirmDialog(
                frame, form, "Edit User",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        File file = new File(getFileByRole(role));
        List<String> list = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith(oldUser + "|")) {
                    if (!role.equals("admin")) {
                        String[] d = line.split("\\|");
                        list.add(tfUser.getText()+"|"+tfPass.getText()+"|"+d[2]);
                    } else {
                        list.add(tfUser.getText()+"|"+tfPass.getText());
                    }
                } else list.add(line);
            }
        } catch (IOException ignored) {}

        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            for (String s : list) pw.println(s);
        } catch (IOException ignored) {}

        loadAllUser(model);
    }
}
