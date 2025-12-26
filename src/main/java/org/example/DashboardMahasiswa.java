package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.List;

public class DashboardMahasiswa {

    private static final String FILE_ABSEN = "absensi.txt";
    private static final String FILE_MHS   = "mahasiswa.txt";

    public static void show(String mahasiswaName){
        JFrame frame = new JFrame("Dashboard Mahasiswa - " + mahasiswaName);
        frame.setSize(900,550);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10,10));
        frame.getContentPane().setBackground(new Color(245,247,250));

        /* ================= HEADER ================= */
        JLabel lblHeader = new JLabel("Dashboard Mahasiswa - " + mahasiswaName, JLabel.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblHeader.setOpaque(true);
        lblHeader.setBackground(new Color(33,150,243));
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setBorder(BorderFactory.createEmptyBorder(15,10,15,10));
        frame.add(lblHeader, BorderLayout.NORTH);

        /* ================= FILTER ================= */
        JPanel panelTop = new JPanel(new FlowLayout(FlowLayout.LEFT,15,10));
        panelTop.setBackground(Color.WHITE);
        panelTop.setBorder(BorderFactory.createLineBorder(new Color(220,220,220)));

        JLabel lblMatkul = new JLabel("Pilih Mata Kuliah:");
        JComboBox<String> cbMatkul = new JComboBox<>();
        cbMatkul.setPreferredSize(new Dimension(220,30));

        panelTop.add(lblMatkul);
        panelTop.add(cbMatkul);
        frame.add(panelTop, BorderLayout.BEFORE_FIRST_LINE);

        /* ================= TABLE ================= */
        String[] kolom = {"Tanggal","Dosen","Mata Kuliah","Status"};
        DefaultTableModel model = new DefaultTableModel(kolom,0){
            @Override
            public boolean isCellEditable(int row,int col){
                if(col==3){
                    Boolean hadir=(Boolean)getValueAt(row,col);
                    return hadir==null || !hadir;
                }
                return false;
            }
            @Override
            public Class<?> getColumnClass(int col){
                if(col==3) return Boolean.class;
                return String.class;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI",Font.PLAIN,13));
        table.setGridColor(new Color(200,200,200));
        table.setSelectionBackground(new Color(200,230,255));

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setFont(new Font("Segoe UI",Font.BOLD,14));
        header.setBackground(new Color(240,240,240));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        frame.add(scroll, BorderLayout.CENTER);

        /* ================= BOTTOM ================= */
        JPanel panelBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT,15,10));
        panelBottom.setBackground(Color.WHITE);
        panelBottom.setBorder(BorderFactory.createMatteBorder(1,0,0,0,new Color(220,220,220)));

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(244,67,54));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setPreferredSize(new Dimension(110,35));

        panelBottom.add(btnLogout);
        frame.add(panelBottom, BorderLayout.SOUTH);

        /* ================= ACTION ================= */
        loadMatkul(mahasiswaName, cbMatkul);
        loadAbsensi(model, mahasiswaName, "Semua");

        cbMatkul.addActionListener(e ->
                loadAbsensi(model, mahasiswaName, cbMatkul.getSelectedItem().toString())
        );

        table.getModel().addTableModelListener(e->{
            int row=e.getFirstRow();
            int col=e.getColumn();
            if(col==3){
                Boolean hadir=(Boolean)model.getValueAt(row,col);
                if(hadir!=null && hadir){

                    String tanggal = model.getValueAt(row,0).toString();
                    String dosen   = model.getValueAt(row,1).toString();
                    String matkul  = model.getValueAt(row,2).toString();

                    // 🔒 VALIDASI TANGGAL & JAM
                    if(!validWaktuAbsensi(tanggal,dosen,matkul)){
                        JOptionPane.showMessageDialog(frame,
                                "Absensi belum dibuka atau sudah ditutup!");
                        loadAbsensi(model, mahasiswaName,
                                cbMatkul.getSelectedItem().toString());
                        return;
                    }

                    updateAbsenStatus(mahasiswaName,tanggal,dosen,matkul,"Hadir");
                    JOptionPane.showMessageDialog(frame,"Anda telah berhasil presensi!");
                    loadAbsensi(model, mahasiswaName, cbMatkul.getSelectedItem().toString());
                }
            }
        });

        btnLogout.addActionListener(e->{
            frame.dispose();
            new LoginAbsensi();
        });

        frame.setVisible(true);
    }

    /* ================= VALIDASI WAKTU ================= */
    private static boolean validWaktuAbsensi(String tanggal,String dosen,String matkul){
        LocalDate today = LocalDate.now();
        LocalTime now   = LocalTime.now();

        try(BufferedReader br=new BufferedReader(new FileReader(FILE_ABSEN))){
            String line;
            while((line=br.readLine())!=null){
                String[] d=line.split("\\|");
                if(d.length>=7 &&
                        d[0].equals(tanggal) &&
                        d[1].equals(dosen) &&
                        d[2].equals(matkul)){

                    LocalDate tglAbsen = LocalDate.parse(d[0]);
                    LocalTime start = LocalTime.parse(d[5]);
                    LocalTime end   = LocalTime.parse(d[6]);

                    return today.equals(tglAbsen)
                            && (now.equals(start) || now.isAfter(start))
                            && (now.equals(end)   || now.isBefore(end));
                }
            }
        }catch(Exception ignored){}
        return false;
    }

    /* ================= HELPER ================= */
    private static void addEmptyRows(DefaultTableModel model, int total){
        for(int i=0;i<total;i++){
            model.addRow(new Object[]{"", "", "", null});
        }
    }

    /* ================= METHOD ================= */
    private static void loadMatkul(String mahasiswaName, JComboBox<String> cb){
        cb.removeAllItems();
        cb.addItem("Semua");
        Set<String> set = new HashSet<>();
        try(BufferedReader br=new BufferedReader(new FileReader(FILE_MHS))){
            String line;
            while((line=br.readLine())!=null){
                String[] d=line.split("\\|");
                if(d.length==3 && d[0].equals(mahasiswaName) && !d[2].equals("-")){
                    for(String m:d[2].split(",")) set.add(m.trim());
                }
            }
        }catch(IOException ignored){}
        for(String m:set) cb.addItem(m);
    }

    private static void loadAbsensi(DefaultTableModel model,String mahasiswa,String matkul){
        model.setRowCount(0);
        boolean adaData = false;

        try(BufferedReader br=new BufferedReader(new FileReader(FILE_ABSEN))){
            String line;
            while((line=br.readLine())!=null){
                String[] d=line.split("\\|");
                if(d.length>=7 && d[3].equals(mahasiswa)){
                    boolean ok = matkul.equals("Semua") || d[2].equals(matkul);
                    if(ok){
                        boolean hadir = d[4].equals("Hadir");
                        model.addRow(new Object[]{d[0],d[1],d[2],hadir});
                        adaData = true;
                    }
                }
            }
        }catch(IOException ignored){}

        if(!adaData){
            addEmptyRows(model,15);
        }
    }

    private static void updateAbsenStatus(String mahasiswa,String tanggal,String dosen,String matkul,String status){
        List<String> list=new ArrayList<>();
        try(BufferedReader br=new BufferedReader(new FileReader(FILE_ABSEN))){
            String line;
            while((line=br.readLine())!=null){
                String[] d=line.split("\\|");
                if(d.length>=7 &&
                        d[0].equals(tanggal) &&
                        d[1].equals(dosen) &&
                        d[2].equals(matkul) &&
                        d[3].equals(mahasiswa)){
                    d[4]=status;
                }
                list.add(String.join("|",d));
            }
        }catch(IOException ignored){}
        try(PrintWriter pw=new PrintWriter(new FileWriter(FILE_ABSEN))){
            for(String s:list) pw.println(s);
        }catch(IOException ignored){}
    }
}
