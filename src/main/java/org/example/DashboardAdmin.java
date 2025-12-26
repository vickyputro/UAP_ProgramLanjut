package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;

public class DashboardAdmin {

    private static final String FILE_ADMIN = "admin.txt";
    private static final String FILE_DOSEN = "dosen.txt";
    private static final String FILE_MHS = "mahasiswa.txt";
    private static final String FILE_ABSEN = "absensi.txt";

    public static void show(String adminName) {
        JFrame frame = new JFrame("Dashboard Admin");
        frame.setSize(1300, 600);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        Font fontDefault = new Font("Segoe UI", Font.PLAIN, 13);
        Font fontBold = new Font("Segoe UI", Font.BOLD, 14);

        // ===== HEADER =====
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(45, 118, 232));
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel lblHeader = new JLabel("Dashboard Admin - " + adminName);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(Color.WHITE);
        header.add(lblHeader, BorderLayout.WEST);
        frame.add(header, BorderLayout.NORTH);

        // ===== FOOTER =====
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));

        JButton btnLogout = new JButton("Logout");
        styleButton(btnLogout, new Color(220, 53, 69));
        footer.add(btnLogout);
        frame.add(footer, BorderLayout.SOUTH);

        // ===== TAB =====
        JTabbedPane tabPane = new JTabbedPane();
        tabPane.setFont(fontBold);

        // ===== TAB 1 MANAGEMENT USER =====
        JPanel panelUser = new JPanel(new BorderLayout(10, 10));
        panelUser.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] kolomUser = {"Username", "Password", "Role", "Matkul"};
        DefaultTableModel modelUser = new DefaultTableModel(kolomUser, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tableUser = new JTable(modelUser);
        styleTable(tableUser);
        panelUser.add(new JScrollPane(tableUser), BorderLayout.CENTER);

        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton btnTambah = new JButton("Tambah");
        JButton btnEdit = new JButton("Edit");
        JButton btnHapus = new JButton("Hapus");
        JButton btnEditMatkulDosen = new JButton("Edit Matkul Dosen");
        JButton btnEditMatkulMhs = new JButton("Edit Matkul Mahasiswa");

        styleButton(btnTambah, new Color(40, 167, 69));
        styleButton(btnEdit, new Color(23, 162, 184));
        styleButton(btnHapus, new Color(220, 53, 69));
        styleButton(btnEditMatkulDosen, new Color(23, 162, 184));
        styleButton(btnEditMatkulMhs, new Color(23, 162, 184));

        for (JButton b : new JButton[]{
                btnTambah, btnEdit, btnHapus,
                btnEditMatkulDosen, btnEditMatkulMhs
        }) {
            b.setFont(fontDefault);
            b.setPreferredSize(new Dimension(180, 32));
            panelBtn.add(b);
        }

        panelUser.add(panelBtn, BorderLayout.SOUTH);
        tabPane.add("Manajemen User", panelUser);

        // ===== TAB 2 ABSENSI =====
        JPanel panelAbsen = new JPanel(new BorderLayout(10, 10));
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JComboBox<String> cbDosen = new JComboBox<>();
        JComboBox<String> cbMatkul = new JComboBox<>();
        JButton btnFilter = new JButton("Tampilkan");
        JButton btnHapusRekapan = new JButton("Hapus Rekapan");

        styleButton(btnFilter, new Color(40, 167, 69));
        styleButton(btnHapusRekapan, new Color(220, 53, 69));

        cbDosen.setPreferredSize(new Dimension(180, 30));
        cbMatkul.setPreferredSize(new Dimension(180, 30));

        filterPanel.add(new JLabel("Dosen:"));
        filterPanel.add(cbDosen);
        filterPanel.add(new JLabel("Matkul:"));
        filterPanel.add(cbMatkul);
        filterPanel.add(btnFilter);
        filterPanel.add(btnHapusRekapan);

        panelAbsen.add(filterPanel, BorderLayout.NORTH);

        String[] kolomAbsen = {"Tanggal","Dosen","Matkul","Mahasiswa","Status","Jam Mulai","Jam Selesai"};
        DefaultTableModel modelAbsen = new DefaultTableModel(kolomAbsen,0){
            @Override public boolean isCellEditable(int r,int c){return false;}
        };

        JTable tableAbsen = new JTable(modelAbsen);
        styleTable(tableAbsen);
        panelAbsen.add(new JScrollPane(tableAbsen), BorderLayout.CENTER);
        tabPane.add("Rekap Absensi", panelAbsen);

        frame.add(tabPane, BorderLayout.CENTER);

        // ===== LOAD DATA =====
        loadAllUser(modelUser);
        loadDosen(cbDosen);
        loadMatkul(cbMatkul);

        cbDosen.addActionListener(e -> loadMatkulByDosen(cbMatkul, (String) cbDosen.getSelectedItem()));
        btnFilter.addActionListener(e -> loadAbsensi(modelAbsen,
                (String) cbDosen.getSelectedItem(),
                (String) cbMatkul.getSelectedItem()));

        // ===== ACTION USER =====
        btnTambah.addActionListener(e -> tambahUser(frame, modelUser));
        btnEdit.addActionListener(e -> editUser(frame, tableUser, modelUser));

        btnHapus.addActionListener(e -> {
            int row = tableUser.getSelectedRow(); if(row==-1) return;
            String user = (String) modelUser.getValueAt(row,0);
            String role = (String) modelUser.getValueAt(row,2);

            // Jika dosen, simpan dulu semua matkul dosen sebelum dihapus
            List<String> matkulDosen = new ArrayList<>();
            if(role.equals("dosen")){
                try(BufferedReader br=new BufferedReader(new FileReader(FILE_DOSEN))){
                    String line;
                    while((line=br.readLine())!=null){
                        String[] d=line.split("\\|");
                        if(d[0].equals(user) && d.length==3 && !d[2].equals("-")){
                            for(String m:d[2].split(",")) matkulDosen.add(m.trim());
                        }
                    }
                }catch(IOException ignored){}
            }
            // Hapus user
            File file = new File(getFileByRole(role));
            List<String> list = new ArrayList<>();
            try(BufferedReader br=new BufferedReader(new FileReader(file))){
                String line;
                while((line=br.readLine())!=null){
                    if(!line.startsWith(user+"|")) list.add(line);
                }
            }catch(IOException ignored){}
            try(PrintWriter pw=new PrintWriter(new FileWriter(file))){for(String s:list) pw.println(s);}catch(IOException ignored){}

            // Jika dosen, hapus matkul terkait mahasiswa
            if(role.equals("dosen") && !matkulDosen.isEmpty()){
                List<String> mhsList = new ArrayList<>();
                try(BufferedReader br=new BufferedReader(new FileReader(FILE_MHS))){
                    String line;
                    while((line=br.readLine())!=null){
                        String[] d = line.split("\\|");
                        if(d.length==3){
                            String[] matkulMhs = d[2].split(",");
                            List<String> newMatkul = new ArrayList<>();
                            for(String mm:matkulMhs){
                                if(!matkulDosen.contains(mm.trim())) newMatkul.add(mm.trim());
                            }
                            d[2] = newMatkul.isEmpty()?"-":String.join(",",newMatkul);
                        }
                        mhsList.add(String.join("|",d));
                    }
                }catch(IOException ignored){}
                try(PrintWriter pw=new PrintWriter(new FileWriter(FILE_MHS))){for(String s:mhsList) pw.println(s);}catch(IOException ignored){}
            }

            // Refresh tabel
            loadAllUser(modelUser);
            loadDosen(cbDosen);
            loadMatkul(cbMatkul);
        });

        btnEditMatkulDosen.addActionListener(e -> {
            int row = tableUser.getSelectedRow();
            if(row==-1){JOptionPane.showMessageDialog(frame,"Pilih dosen!");return;}
            if(!modelUser.getValueAt(row,2).equals("dosen")){JOptionPane.showMessageDialog(frame,"Hanya untuk dosen!");return;}
            editMatkulDosen(frame,(String) modelUser.getValueAt(row,0));
            loadAllUser(modelUser);
            loadDosen(cbDosen);
            loadMatkul(cbMatkul);
        });

        btnEditMatkulMhs.addActionListener(e -> {
            int row = tableUser.getSelectedRow();
            if(row==-1){JOptionPane.showMessageDialog(frame,"Pilih mahasiswa!");return;}
            if(!modelUser.getValueAt(row,2).equals("mahasiswa")){JOptionPane.showMessageDialog(frame,"Hanya untuk mahasiswa!");return;}
            editMatkulMahasiswa(frame,(String) modelUser.getValueAt(row,0));
            loadAllUser(modelUser);
        });

        // ===== HAPUS REKAPAN =====
        btnHapusRekapan.addActionListener(e -> {
            if(modelAbsen.getRowCount()==0){
                JOptionPane.showMessageDialog(frame,"Tidak ada rekapan untuk dihapus!");
                return;
            }
            int konfirmasi = JOptionPane.showConfirmDialog(frame,"Yakin ingin menghapus rekapan ini?","Konfirmasi",JOptionPane.YES_NO_OPTION);
            if(konfirmasi!=JOptionPane.YES_OPTION) return;

            String dosenTerpilih = (String) cbDosen.getSelectedItem();
            String matkulTerpilih = (String) cbMatkul.getSelectedItem();

            List<String> list = new ArrayList<>();
            try(BufferedReader br = new BufferedReader(new FileReader(FILE_ABSEN))){
                String line;
                while((line=br.readLine())!=null){
                    String[] d = line.split("\\|");
                    boolean okDosen = dosenTerpilih.equals("Semua") || d[1].equals(dosenTerpilih);
                    boolean okMatkul = matkulTerpilih.equals("Semua") || d[2].equals(matkulTerpilih);
                    if(!(okDosen && okMatkul)) list.add(line); // simpan yang tidak sesuai filter
                }
            }catch(IOException ignored){}

            try(PrintWriter pw = new PrintWriter(new FileWriter(FILE_ABSEN))){
                for(String s:list) pw.println(s);
            }catch(IOException ignored){}

            loadAbsensi(modelAbsen, dosenTerpilih, matkulTerpilih);
            JOptionPane.showMessageDialog(frame,"Rekapan berhasil dihapus!");
        });

        btnLogout.addActionListener(e -> {frame.dispose(); new LoginAbsensi();});
        frame.setVisible(true);
    }
    // ===== STYLE BUTTON =====
    private static void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // ===== STYLE TABLE =====
    private static void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setGridColor(new Color(220, 220, 220));
        table.setShowVerticalLines(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(240, 240, 240));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(center);
        }
    }

    // ===== USER =====
    private static void loadAllUser(DefaultTableModel model){
        model.setRowCount(0);
        loadUserWithMatkul(FILE_ADMIN,"admin",model);
        loadUserWithMatkul(FILE_DOSEN,"dosen",model);
        loadUserWithMatkul(FILE_MHS,"mahasiswa",model);
    }

    private static void loadUserWithMatkul(String file,String role,DefaultTableModel model){
        try(BufferedReader br=new BufferedReader(new FileReader(file))){
            String line;
            while((line=br.readLine())!=null){
                String[] d=line.split("\\|");
                String matkul="-";
                if((role.equals("dosen") || role.equals("mahasiswa")) && d.length==3 && !d[2].equals("-")) matkul=d[2];
                if(role.equals("dosen") || role.equals("mahasiswa")) model.addRow(new Object[]{d[0],d[1],role,matkul});
                else model.addRow(new Object[]{d[0],d[1],role,"-"});
            }
        }catch(IOException ignored){}
    }

    // ===== DOSEN & MATKUL =====
    private static void loadDosen(JComboBox<String> cb){
        cb.removeAllItems(); cb.addItem("Semua");
        try(BufferedReader br=new BufferedReader(new FileReader(FILE_DOSEN))){
            String line; while((line=br.readLine())!=null) cb.addItem(line.split("\\|")[0]);
        }catch(IOException ignored){}
    }

    private static void loadMatkul(JComboBox<String> cb){
        cb.removeAllItems(); cb.addItem("Semua");
        Set<String> set=new HashSet<>();
        try(BufferedReader br=new BufferedReader(new FileReader(FILE_DOSEN))){
            String line; while((line=br.readLine())!=null){
                String[] d=line.split("\\|");
                if(d.length==3 && !d[2].equals("-")) for(String m:d[2].split(",")) set.add(m.trim());
            }
        }catch(IOException ignored){}
        for(String m:set) cb.addItem(m);
    }

    private static void loadMatkulByDosen(JComboBox<String> cb,String dosen){
        cb.removeAllItems();
        if(dosen==null||dosen.equals("Semua")) { loadMatkul(cb); return; }
        try(BufferedReader br=new BufferedReader(new FileReader(FILE_DOSEN))){
            String line; while((line=br.readLine())!=null){
                String[] d=line.split("\\|");
                if(d[0].equals(dosen) && d.length==3 && !d[2].equals("-")) for(String m:d[2].split(",")) cb.addItem(m.trim());
            }
        }catch(IOException ignored){}
    }

    private static void loadAbsensi(DefaultTableModel model,String dosen,String matkul){
        model.setRowCount(0);
        try(BufferedReader br=new BufferedReader(new FileReader(FILE_ABSEN))){
            String line; while((line=br.readLine())!=null){
                String[] d=line.split("\\|");
                if(d.length>=7){
                    boolean okDosen=dosen.equals("Semua")||d[1].equals(dosen);
                    boolean okMatkul=matkul.equals("Semua")||d[2].equals(matkul);
                    if(okDosen && okMatkul) model.addRow(new Object[]{d[0],d[1],d[2],d[3],d[4],d[5],d[6]});
                }
            }
        }catch(IOException e){JOptionPane.showMessageDialog(null,"File absensi tidak ditemukan: "+e.getMessage());}
    }

    // ===== CRUD USER =====
    private static String getFileByRole(String role){return role.equals("admin")?FILE_ADMIN:role.equals("dosen")?FILE_DOSEN:FILE_MHS;}

    private static void tambahUser(JFrame frame,DefaultTableModel model){
        JTextField tfUser=new JTextField(); JTextField tfPass=new JTextField();
        JComboBox<String> cbRole=new JComboBox<>(new String[]{"admin","dosen","mahasiswa"});
        Object[] form={"Username:",tfUser,"Password:",tfPass,"Role:",cbRole};
        if(JOptionPane.showConfirmDialog(frame,form,"Tambah User",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;

        try(PrintWriter pw=new PrintWriter(new FileWriter(getFileByRole(cbRole.getSelectedItem().toString()),true))){
            if(cbRole.getSelectedItem().equals("dosen") || cbRole.getSelectedItem().equals("mahasiswa")) pw.println(tfUser.getText()+"|"+tfPass.getText()+"|-");
            else pw.println(tfUser.getText()+"|"+tfPass.getText());
        }catch(IOException ignored){}
        loadAllUser(model);
    }

    private static void editUser(JFrame frame,JTable table,DefaultTableModel model){
        int row=table.getSelectedRow(); if(row==-1) return;
        String oldUser=(String) model.getValueAt(row,0); String role=(String) model.getValueAt(row,2);
        JTextField tfUser=new JTextField(oldUser);
        JTextField tfPass=new JTextField((String) model.getValueAt(row,1));
        Object[] form={"Username:",tfUser,"Password:",tfPass};
        if(JOptionPane.showConfirmDialog(frame,form,"Edit User",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;

        File file=new File(getFileByRole(role)); List<String> list=new ArrayList<>();
        try(BufferedReader br=new BufferedReader(new FileReader(file))){
            String line; while((line=br.readLine())!=null){
                if(line.startsWith(oldUser+"|")){
                    if(role.equals("dosen")||role.equals("mahasiswa")){
                        String[] d=line.split("\\|"); String matkul=d.length==3?d[2]:"-";
                        list.add(tfUser.getText()+"|"+tfPass.getText()+"|"+matkul);
                    }else list.add(tfUser.getText()+"|"+tfPass.getText());
                }else list.add(line);
            }
        }catch(IOException ignored){}
        try(PrintWriter pw=new PrintWriter(new FileWriter(file))){for(String s:list) pw.println(s);}catch(IOException ignored){}
        loadAllUser(model);
    }

    // ===== EDIT MATKUL DOSEN =====
    private static void editMatkulDosen(JFrame frame,String dosen){
        Set<String> allMatkul = new HashSet<>();
        try(BufferedReader br = new BufferedReader(new FileReader(FILE_DOSEN))){
            String line; while((line=br.readLine())!=null){
                String[] d=line.split("\\|");
                if(d.length==3 && !d[2].equals("-")) for(String m:d[2].split(",")) allMatkul.add(m.trim());
            }
        }catch(IOException ignored){}

        JComboBox<String> cbMatkul = new JComboBox<>(allMatkul.toArray(new String[0]));
        JTextField tfMatkulBaru = new JTextField();

        Object[] form = {
                "Nama Dosen:", dosen,
                "Pilih Matkul yang ada:", cbMatkul,
                "Atau tulis matkul baru:", tfMatkulBaru
        };
        if(JOptionPane.showConfirmDialog(frame, form,"Tambah Matkul Dosen",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;

        String matkulDipilih = (String) cbMatkul.getSelectedItem();
        String matkulTambahan = tfMatkulBaru.getText().trim();
        String matkulFinal = !matkulTambahan.isEmpty() ? matkulTambahan : matkulDipilih;

        List<String> list = new ArrayList<>();
        try(BufferedReader br = new BufferedReader(new FileReader(FILE_DOSEN))){
            String line; while((line=br.readLine())!=null){
                String[] d=line.split("\\|");
                if(d[0].equals(dosen)){
                    if(d.length<3||d[2].equals("-")) d=new String[]{d[0],d[1],matkulFinal};
                    else d[2]+=","+matkulFinal;
                    list.add(String.join("|",d));
                }else list.add(line);
            }
        }catch(IOException ignored){}
        try(PrintWriter pw = new PrintWriter(new FileWriter(FILE_DOSEN))){for(String s:list) pw.println(s);}catch(IOException ignored){}
        JOptionPane.showMessageDialog(frame,"Matkul dosen berhasil diperbarui");
    }

    // ===== EDIT MATKUL MAHASISWA =====
    private static void editMatkulMahasiswa(JFrame frame, String mhs) {

        // 1. Ambil semua matkul dari dosen
        Map<String, String> matkulDosenMap = new LinkedHashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_DOSEN))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split("\\|");
                if (d.length == 3 && !d[2].equals("-")) {
                    String dosen = d[0];
                    for (String m : d[2].split(",")) {
                        matkulDosenMap.put(m.trim(), dosen);
                    }
                }
            }
        } catch (IOException ignored) {}

        if (matkulDosenMap.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Belum ada matkul tersedia");
            return;
        }

        // 2. Ambil matkul yang diikuti mahasiswa
        List<String> currentMatkul = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_MHS))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split("\\|");
                if (d[0].equals(mhs) && d.length == 3 && !d[2].equals("-")) {
                    currentMatkul.addAll(Arrays.asList(d[2].split(",")));
                }
            }
        } catch (IOException ignored) {}

        // 3. ComboBox
        JComboBox<String> cbTambah = new JComboBox<>();
        for (Map.Entry<String, String> e : matkulDosenMap.entrySet()) {
            cbTambah.addItem(e.getKey() + " - " + e.getValue());
        }
        JComboBox<String> cbHapus = new JComboBox<>(
                currentMatkul.isEmpty()
                        ? new String[]{"-"}
                        : currentMatkul.toArray(new String[0])
        );

        Object[] form = {
                "Nama Mahasiswa:", mhs,
                "Tambah Matkul:", cbTambah,
                "Hapus Matkul:", cbHapus
        };

        if (JOptionPane.showConfirmDialog(
                frame,
                form,
                "Edit Matkul Mahasiswa",
                JOptionPane.OK_CANCEL_OPTION
        ) != JOptionPane.OK_OPTION) return;

        String tambahItem = (String) cbTambah.getSelectedItem();
        String tambah = tambahItem != null
                ? tambahItem.split(" - ")[0]
                : null;
        String hapus = (String) cbHapus.getSelectedItem();

        // 4. Proses add / remove (LOGIKA TIDAK DIUBAH)
        Set<String> finalMatkul = new LinkedHashSet<>(currentMatkul);

        if (tambah != null && !finalMatkul.contains(tambah)) {
            finalMatkul.add(tambah);
        }

        if (hapus != null && !hapus.equals("-")) {
            finalMatkul.remove(hapus);
        }

        // 5. Simpan ke file
        List<String> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_MHS))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split("\\|");
                if (d[0].equals(mhs)) {
                    String matkul = finalMatkul.isEmpty()
                            ? "-"
                            : String.join(",", finalMatkul);
                    list.add(d[0] + "|" + d[1] + "|" + matkul);
                } else {
                    list.add(line);
                }
            }
        } catch (IOException ignored) {}

        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_MHS))) {
            for (String s : list) pw.println(s);
        } catch (IOException ignored) {}

        JOptionPane.showMessageDialog(frame, "Matkul mahasiswa berhasil diperbarui");
    }
}
