package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DashboardDosen {

    private static final String FILE_ABSEN = "absensi.txt";
    private static final String FILE_MHS   = "mahasiswa.txt";
    private static final String FILE_DOSEN = "dosen.txt";

    public static void show(String dosenName) {
        JFrame frame = new JFrame("Dashboard Dosen - " + dosenName);
        frame.setSize(900, 550);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        /* ===== HEADER ===== */
        JLabel lblHeader = new JLabel("Dashboard Dosen - " + dosenName, JLabel.CENTER);
        lblHeader.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        frame.add(lblHeader, BorderLayout.NORTH);

        JPanel panelCenter = new JPanel(new BorderLayout(10, 10));

        /* ===== FORM (TANPA LOGIKA BUAT ABSENSI) ===== */
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Informasi Absensi"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panelForm.add(new JLabel("Pilih Matkul:"), gbc);

        gbc.gridx = 1;
        JComboBox<String> cbMatkul = new JComboBox<>();
        for (String m : getMatkulDosen(dosenName)) cbMatkul.addItem(m);
        panelForm.add(cbMatkul, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panelForm.add(new JLabel("Tanggal:"), gbc);

        gbc.gridx = 1;
        JTextField tfTanggal = new JTextField(LocalDate.now().toString(), 10);
        tfTanggal.setEnabled(false);
        panelForm.add(tfTanggal, gbc);

        panelCenter.add(panelForm, BorderLayout.NORTH);

        /* ===== TABEL ===== */
        String[] kolom = {"Tanggal","Matkul","Mahasiswa","Status","Start","End"};
        DefaultTableModel model = new DefaultTableModel(kolom,0){
            @Override public boolean isCellEditable(int r,int c){return false;}
        };

        JTable table = new JTable(model);
        panelCenter.add(new JScrollPane(table), BorderLayout.CENTER);

        frame.add(panelCenter, BorderLayout.CENTER);

        /* ===== BOTTOM ===== */
        JPanel panelBottom = new JPanel(new BorderLayout(10,10));
        panelBottom.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));

        JButton btnLogout = new JButton("Logout");
        panelBottom.add(btnLogout, BorderLayout.EAST);
        frame.add(panelBottom, BorderLayout.SOUTH);

        /* ===== LOAD AWAL ===== */
        if (cbMatkul.getItemCount() > 0)
            loadAbsensi(model, dosenName, cbMatkul.getItemAt(0));

        /* ===== ACTION ===== */
        cbMatkul.addActionListener(e ->
                loadAbsensi(model, dosenName,
                        (String) cbMatkul.getSelectedItem()));

        btnLogout.addActionListener(e -> {
            frame.dispose();
            new LoginAbsensi();
        });

        frame.setVisible(true);
    }

    /* ===== DATA ===== */

    private static List<String> getMatkulDosen(String dosen){
        List<String> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_DOSEN))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split("\\|");
                if (d[0].equals(dosen) && d.length == 3 && !d[2].equals("-")) {
                    for (String m : d[2].split(",")) list.add(m.trim());
                }
            }
        } catch (IOException ignored) {}
        return list;
    }

    private static void loadAbsensi(DefaultTableModel model,
                                    String dosen,String matkul){
        model.setRowCount(0);
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_ABSEN))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split("\\|");
                if (d.length >= 7 && d[1].equals(dosen)
                        && d[2].equals(matkul)
                        && isMahasiswaMengikuti(d[3], matkul)) {
                    model.addRow(new Object[]{
                            d[0], d[2], d[3], d[4], d[5], d[6]
                    });
                }
            }
        } catch (IOException ignored) {}
    }

    private static boolean isMahasiswaMengikuti(String mhs,String matkul){
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_MHS))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split("\\|");
                if (d[0].equals(mhs) && d.length == 3 && !d[2].equals("-")) {
                    for (String m : d[2].split(",")) {
                        if (m.trim().equals(matkul)) return true;
                    }
                }
            }
        } catch (IOException ignored) {}
        return false;
    }
}
