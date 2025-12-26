package org.example;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;

public class LoginAbsensi {

    private static final String FILE_ADMIN = "admin.txt";
    private static final String FILE_DOSEN = "dosen.txt";
    private static final String FILE_MHS   = "mahasiswa.txt";

    public LoginAbsensi() {
        createFilesIfNotExist();

        JFrame frame = new JFrame("Login Sistem Absensi");
        frame.setSize(420, 320);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(new Color(245, 247, 250));
        frame.setLayout(new GridBagLayout());

        /* ================= CARD PANEL ================= */
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220,220,220)),
                new EmptyBorder(20, 25, 20, 25)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        /* ================= TITLE ================= */
        JLabel title = new JLabel("LOGIN ABSENSI", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(33, 150, 243));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(title, gbc);

        gbc.gridwidth = 1;

        /* ================= USERNAME ================= */
        gbc.gridx = 0;
        gbc.gridy = 1;
        card.add(new JLabel("Username"), gbc);

        JTextField txtUser = new JTextField();
        txtUser.setPreferredSize(new Dimension(200, 30));
        gbc.gridx = 1;
        card.add(txtUser, gbc);

        /* ================= PASSWORD ================= */
        gbc.gridx = 0;
        gbc.gridy = 2;
        card.add(new JLabel("Password"), gbc);

        JPasswordField txtPass = new JPasswordField();
        txtPass.setPreferredSize(new Dimension(200, 30));
        gbc.gridx = 1;
        card.add(txtPass, gbc);

        /* ================= BUTTON LOGIN ================= */
        JButton btnLogin = new JButton("Login");
        btnLogin.setBackground(new Color(33, 150, 243));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setPreferredSize(new Dimension(100, 35));

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 8, 8, 8);
        card.add(btnLogin, gbc);

        frame.add(card);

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
        createFileWithDefault(FILE_DOSEN, "dosen|dosen123|-\\nbaba|baba123|-");
        createFileWithDefault(FILE_MHS, "mahasiswa|mahasiswa123\\nbudi|budi123");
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

    // ================= Method =================
    private String cekLogin(String username, String password) {
        if (cekFile(FILE_ADMIN, username, password)) return "admin";
        if (cekFile(FILE_DOSEN, username, password)) return "dosen";
        if (cekFile(FILE_MHS, username, password)) return "mahasiswa";
        return "gagal";
    }

    private boolean cekFile(String fileName, String username, String password) {
        username = username.trim();
        password = password.trim();

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split("\\|");
                if (data.length >= 2) {
                    String fileUser = data[0].trim();
                    String filePass = data[1].trim();
                    if (fileUser.equals(username) && filePass.equals(password)) {
                        return true;
                    }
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
