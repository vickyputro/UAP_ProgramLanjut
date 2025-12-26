package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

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

        JLabel lblHeader = new JLabel("Dashboard Dosen - " + dosenName, JLabel.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 18));
        lblHeader.setOpaque(true);
        lblHeader.setBackground(new Color(0, 120, 215));
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        frame.add(lblHeader, BorderLayout.NORTH);

        JPanel panelCenter = new JPanel(new BorderLayout(10, 10));

        /* ================= FORM ABSENSI ================= */
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Buat Absensi"));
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
        panelForm.add(new JLabel("Tanggal (yyyy-mm-dd):"), gbc);

        gbc.gridx = 1;
        JTextField tfTanggal = new JTextField(LocalDate.now().toString(), 10);
        panelForm.add(tfTanggal, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panelForm.add(new JLabel("Jam Mulai (HH:mm):"), gbc);

        gbc.gridx = 1;
        JTextField tfStart = new JTextField("08:00", 10);
        panelForm.add(tfStart, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panelForm.add(new JLabel("Jam Selesai (HH:mm):"), gbc);

        gbc.gridx = 1;
        JTextField tfEnd = new JTextField("10:00", 10);
        panelForm.add(tfEnd, gbc);

        gbc.gridx = 0; gbc.gridy++;
        gbc.gridwidth = 2;
        JButton btnBuatAbsen = new JButton("Buat Absensi");
        btnBuatAbsen.setBackground(new Color(40, 167, 69));
        btnBuatAbsen.setForeground(Color.WHITE);
        btnBuatAbsen.setFocusPainted(false);
        btnBuatAbsen.setPreferredSize(new Dimension(150, 35));
        panelForm.add(btnBuatAbsen, gbc);

        panelCenter.add(panelForm, BorderLayout.NORTH);

        /* ================= TABEL ================= */
        String[] kolom = {"Tanggal","Matkul","Mahasiswa","Status","Start","End"};
        DefaultTableModel model = new DefaultTableModel(kolom,0){
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        Map<String, Color> warnaTanggal = new HashMap<>();
        Color[] palet = {
                new Color(235, 245, 255), // biru muda
                new Color(235, 255, 240), // hijau muda
                new Color(255, 245, 235), // oranye muda
                new Color(245, 235, 255), // ungu muda
                new Color(255, 235, 245)  // pink muda
        };

        JTable table = new JTable(model);
        panelCenter.add(new JScrollPane(table), BorderLayout.CENTER);
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                String tanggal = table.getValueAt(row, 0).toString();
                String status = table.getValueAt(row, 3).toString(); // kolom Status
                if (!warnaTanggal.containsKey(tanggal)) {
                    warnaTanggal.put(
                            tanggal,
                            palet[warnaTanggal.size() % palet.length]
                    );
                }
                if (!isSelected) {
                    if (status.equalsIgnoreCase("Hadir")) {
                        c.setBackground(new Color(200, 255, 200)); // hijau
                    } else if (status.equalsIgnoreCase("Izin")) {
                        c.setBackground(new Color(255, 255, 180)); // kuning
                    } else if (status.equalsIgnoreCase("Alpha")) {
                        c.setBackground(new Color(255, 200, 200)); // merah
                    } else {
                        c.setBackground(warnaTanggal.get(tanggal));
                    }
                }

                return c;
            }
        });

        frame.add(panelCenter, BorderLayout.CENTER);

        /* ================= BOTTOM ================= */
        JPanel panelBottom = new JPanel(new BorderLayout(10,10));
        panelBottom.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));

        JButton btnEdit = new JButton("Edit Status");
        btnEdit.setBackground(new Color(23, 162, 184));
        btnEdit.setForeground(Color.WHITE);
        btnEdit.setFocusPainted(false);
        btnEdit.setPreferredSize(new Dimension(140, 35));

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(244, 67, 54));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setPreferredSize(new Dimension(120, 35));

        panelBottom.add(btnEdit, BorderLayout.WEST);
        panelBottom.add(btnLogout, BorderLayout.EAST);

        frame.add(panelBottom, BorderLayout.SOUTH);

        /* ================= LOAD AWAL ================= */
        if(cbMatkul.getItemCount()>0)
            loadAbsensi(model, dosenName, cbMatkul.getItemAt(0));

        /* ================= ACTION ================= */
        btnBuatAbsen.addActionListener(e -> {
            String tanggal = tfTanggal.getText().trim();
            String start   = tfStart.getText().trim();
            String end     = tfEnd.getText().trim();
            String matkul  = (String) cbMatkul.getSelectedItem();

            if(matkul==null){
                JOptionPane.showMessageDialog(frame,"Pilih matkul!");
                return;
            }

            if(!validJam(start,end)){
                JOptionPane.showMessageDialog(frame,
                        "Format jam salah atau jam selesai < jam mulai");
                return;
            }

            buatAbsensi(dosenName, matkul, tanggal, start, end);
            loadAbsensi(model, dosenName, matkul);
            JOptionPane.showMessageDialog(frame,"Absensi berhasil dibuat!");
        });

        cbMatkul.addActionListener(e ->
                loadAbsensi(model, dosenName,(String)cbMatkul.getSelectedItem()));

        /* ================= EDIT STATUS ================= */
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row==-1){
                JOptionPane.showMessageDialog(frame,"Pilih data terlebih dahulu!");
                return;
            }

            String[] opsi = {"Hadir","Izin","Alpha"};
            String statusBaru = (String) JOptionPane.showInputDialog(
                    frame,"Pilih Status","Edit Absensi",
                    JOptionPane.PLAIN_MESSAGE,null,opsi,opsi[0]);

            if(statusBaru!=null){
                updateStatus(
                        model.getValueAt(row,0).toString(),
                        dosenName,
                        model.getValueAt(row,1).toString(),
                        model.getValueAt(row,2).toString(),
                        statusBaru
                );
                loadAbsensi(model, dosenName,(String)cbMatkul.getSelectedItem());
            }
        });

        btnLogout.addActionListener(e -> {
            frame.dispose();
            new LoginAbsensi();
        });

        frame.setVisible(true);
    }

    /* ================= VALIDASI JAM ================= */
    private static boolean validJam(String start,String end){
        try{
            LocalTime s = LocalTime.parse(start);
            LocalTime e = LocalTime.parse(end);
            return !e.isBefore(s);
        }catch(Exception ex){
            return false;
        }
    }

    /* ================= UPDATE STATUS ================= */
    private static void updateStatus(String tgl,String dosen,String matkul,String mhs,String status){
        List<String> list = new ArrayList<>();
        try(BufferedReader br=new BufferedReader(new FileReader(FILE_ABSEN))){
            String line;
            while((line=br.readLine())!=null){
                String[] d=line.split("\\|");
                if(d.length>=7 && d[0].equals(tgl) && d[1].equals(dosen)
                        && d[2].equals(matkul) && d[3].equals(mhs)){
                    d[4]=status;
                    line=String.join("|",d);
                }
                list.add(line);
            }
        }catch(IOException ignored){}

        try(PrintWriter pw=new PrintWriter(new FileWriter(FILE_ABSEN))){
            for(String s:list) pw.println(s);
        }catch(IOException ignored){}
    }

    /* ================= METHOD ================= */
    private static List<String> getMatkulDosen(String dosen){
        List<String> list=new ArrayList<>();
        try(BufferedReader br=new BufferedReader(new FileReader(FILE_DOSEN))){
            String line;
            while((line=br.readLine())!=null){
                String[] d=line.split("\\|");
                if(d[0].equals(dosen)&&d.length==3&&!d[2].equals("-"))
                    for(String m:d[2].split(",")) list.add(m.trim());
            }
        }catch(IOException ignored){}
        return list;
    }

    private static void loadAbsensi(DefaultTableModel model,String dosen,String matkul){
        model.setRowCount(0);
        try(BufferedReader br=new BufferedReader(new FileReader(FILE_ABSEN))){
            String line;
            while((line=br.readLine())!=null){
                String[] d=line.split("\\|");
                if(d.length>=7 && d[1].equals(dosen) && d[2].equals(matkul)
                        && isMahasiswaMengikuti(d[3],matkul)){
                    model.addRow(new Object[]{d[0],d[2],d[3],d[4],d[5],d[6]});
                }
            }
        }catch(IOException ignored){}
    }

    private static boolean isMahasiswaMengikuti(String mhs,String matkul){
        try(BufferedReader br=new BufferedReader(new FileReader(FILE_MHS))){
            String line;
            while((line=br.readLine())!=null){
                String[] d=line.split("\\|");
                if(d[0].equals(mhs)&&d.length==3&&!d[2].equals("-"))
                    for(String m:d[2].split(",")) if(m.trim().equals(matkul)) return true;
            }
        }catch(IOException ignored){}
        return false;
    }

    private static void buatAbsensi(String dosen,String matkul,String tanggal,String start,String end){
        List<String> list=new ArrayList<>();
        try(BufferedReader br=new BufferedReader(new FileReader(FILE_MHS))){
            String line;
            while((line=br.readLine())!=null){
                String mhs=line.split("\\|")[0];
                if(isMahasiswaMengikuti(mhs,matkul))
                    list.add(tanggal+"|"+dosen+"|"+matkul+"|"+mhs+"|Belum Hadir|"+start+"|"+end);
            }
        }catch(IOException ignored){}
        try(PrintWriter pw=new PrintWriter(new FileWriter(FILE_ABSEN,true))){
            for(String s:list) pw.println(s);
        }catch(IOException ignored){}
    }
}
