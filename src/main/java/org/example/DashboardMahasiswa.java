package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;

public class DashboardMahasiswa {

    private static final String FILE_ABSEN = "absensi.txt";
    private static final String FILE_MHS   = "mahasiswa.txt";

    public static void show(String mahasiswaName){
        JFrame frame = new JFrame("Dashboard Mahasiswa - " + mahasiswaName);
        frame.setSize(900,550);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10,10));

        /* ================= HEADER ================= */
        JLabel lblHeader = new JLabel("Dashboard Mahasiswa - " + mahasiswaName, JLabel.CENTER);
        lblHeader.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        frame.add(lblHeader, BorderLayout.NORTH);

        /* ================= FILTER ================= */
        JPanel panelTop = new JPanel(new FlowLayout(FlowLayout.LEFT,10,10));

        JLabel lblMatkul = new JLabel("Pilih Mata Kuliah:");
        JComboBox<String> cbMatkul = new JComboBox<>();
        cbMatkul.setPreferredSize(new Dimension(200,25));

        panelTop.add(lblMatkul);
        panelTop.add(cbMatkul);
        frame.add(panelTop, BorderLayout.BEFORE_FIRST_LINE);

        /* ================= TABLE ================= */
        String[] kolom = {"Tanggal","Dosen","Mata Kuliah","Status"};
        DefaultTableModel model = new DefaultTableModel(kolom,0){
            @Override
            public boolean isCellEditable(int row,int col){
                return false;
            }
        };

        JTable table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        frame.add(scroll, BorderLayout.CENTER);

        /* ================= BOTTOM ================= */
        JPanel panelBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,10));
        JButton btnLogout = new JButton("Logout");
        panelBottom.add(btnLogout);
        frame.add(panelBottom, BorderLayout.SOUTH);

        /* ================= ACTION ================= */
        loadMatkul(mahasiswaName, cbMatkul);
        loadAbsensi(model, mahasiswaName, "Semua");

        cbMatkul.addActionListener(e ->
                loadAbsensi(model, mahasiswaName,
                        cbMatkul.getSelectedItem().toString())
        );

        btnLogout.addActionListener(e -> {
            frame.dispose();
            new LoginAbsensi();
        });

        frame.setVisible(true);
    }

    /* ================= HELPER ================= */
    private static void addEmptyRows(DefaultTableModel model,int total){
        for(int i=0;i<total;i++){
            model.addRow(new Object[]{"","","",""});
        }
    }

    /* ================= DATA ================= */
    private static void loadMatkul(String mahasiswaName,JComboBox<String> cb){
        cb.removeAllItems();
        cb.addItem("Semua");
        Set<String> set=new HashSet<>();

        try(BufferedReader br=new BufferedReader(new FileReader(FILE_MHS))){
            String line;
            while((line=br.readLine())!=null){
                String[] d=line.split("\\|");
                if(d.length==3 && d[0].equals(mahasiswaName)
                        && !d[2].equals("-")){
                    for(String m:d[2].split(",")){
                        set.add(m.trim());
                    }
                }
            }
        }catch(IOException ignored){}

        for(String m:set) cb.addItem(m);
    }

    private static void loadAbsensi(DefaultTableModel model,
                                    String mahasiswa,String matkul){
        model.setRowCount(0);
        boolean adaData=false;

        try(BufferedReader br=new BufferedReader(new FileReader(FILE_ABSEN))){
            String line;
            while((line=br.readLine())!=null){
                String[] d=line.split("\\|");
                if(d.length>=7 && d[3].equals(mahasiswa)){
                    boolean ok = matkul.equals("Semua")
                            || d[2].equals(matkul);
                    if(ok){
                        model.addRow(new Object[]{
                                d[0],   // tanggal
                                d[1],   // dosen
                                d[2],   // matkul
                                d[4]    // status (Hadir / Izin / Alpha)
                        });
                        adaData=true;
                    }
                }
            }
        }catch(IOException ignored){}

        if(!adaData){
            addEmptyRows(model,15);
        }
    }
}
