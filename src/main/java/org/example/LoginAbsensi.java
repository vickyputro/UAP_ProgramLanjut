package org.example;

import javax.swing.*;
import java.awt.*;
import java.io.*;

public class LoginAbsensi {

    private static final String FILE_ADMIN = "admin.txt";
    private static final String FILE_DOSEN = "dosen.txt";
    private static final String FILE_MHS   = "mahasiswa.txt";

    public LoginAbsensi() {
        createFilesIfNotExist();

        JFrame frame = new JFrame("Login Sistem Absensi");
        frame.setSize(420, 300);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        /* ================= TITLE ================= */
        JLabel title = new JLabel("LOGIN ABSENSI", JLabel.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        frame.add(title, gbc);

        gbc.gridwidth = 1;

        /* ================= USERNAME ================= */
        gbc.gridx = 0;
        gbc.gridy = 1;
        frame.add(new JLabel("Username"), gbc);

        JTextField txtUser = new JTextField();
        gbc.gridx = 1;
        frame.add(txtUser, gbc);

        /* ================= PASSWORD ================= */
        gbc.gridx = 0;
        gbc.gridy = 2;
        frame.add(new JLabel("Password"), gbc);

        JPasswordField txtPass = new JPasswordField();
        gbc.gridx = 1;
        frame.add(txtPass, gbc);

        /* ================= BUTTON LOGIN ================= */
        JButton btnLogin = new JButton("Login");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 8, 8, 8);
        frame.add(btnLogin, gbc);

        /* ================= ACTION LOGIN ================= */
        btnLogin.addActionListener(e -> {
            String username = txtUser.getText().trim();
            String password = new String(txtPass.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(frame,
                        "Username dan Password wajib diisi!");
                return;
            }

            String role = cekLogin(username, password);

            switch (role) {
                case "admin":
                    frame.dispose();
                    DashboardAdmin.show(username);
                    break;
                case "dosen":
                    frame.dispose();
                    DashboardDosen.show(username);
                    break;
                case "mahasiswa":
                    frame.dispose();
                    DashboardMahasiswa.show(username);
                    break;
                default:
                    JOptionPane.showMessageDialog(frame,
                            "Login gagal! Username atau password salah",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
            }
        });

        frame.setVisible(true);
    }

    /* ================= Buat file jika belum ada ================= */
    private void createFilesIfNotExist() {
        createFileWithDefault(FILE_ADMIN, "admin|admin123");
        createFileWithDefault(FILE_DOSEN, "dosen|dosen123|-\nbaba|baba123|-");
        createFileWithDefault(FILE_MHS, "mahasiswa|mahasiswa123\nbudi|budi123");
    }

    private void createFileWithDefault(String fileName, String defaultContent) {
        File file = new File(fileName);
        if (!file.exists()) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
                for (String line : defaultContent.split("\\n")) {
                    pw.println(line.trim());
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "Gagal membuat file " + fileName);
            }
        }
    }

    /* ================= Method Login ================= */
    private String cekLogin(String username, String password) {
        if (cekFile(FILE_ADMIN, username, password)) return "admin";
        if (cekFile(FILE_DOSEN, username, password)) return "dosen";
        if (cekFile(FILE_MHS, username, password)) return "mahasiswa";
        return "gagal";
    }

    private boolean cekFile(String fileName, String username, String password) {
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split("\\|");
                if (data.length >= 2 &&
                        data[0].trim().equals(username) &&
                        data[1].trim().equals(password)) {
                    return true;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginAbsensi::new);
    }
}
