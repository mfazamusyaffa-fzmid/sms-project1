import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.geom.*;
import java.util.Date;
import java.text.SimpleDateFormat;
import dao.AbsensiDAO;
import dao.TugasDAO;
import dao.PengumumanDAO;
import dao.PengumpulanDAO;
import model.Absensi;
import model.Tugas;
import model.Pengumuman;
import java.util.List;       
import java.util.ArrayList; 

public class DashboardGuru extends JFrame {

    private JPanel content;
    private JPanel sidebar;
    private String namaGuru = "Guru Pengajar";
    
    
    private int pX, pY;

    
    private Color gradStart = new Color(15, 23, 42);    // Navy Dark
    private Color gradEnd = new Color(30, 58, 138);     // Blue Deep
    private Color accentColor = new Color(59, 130, 246); // Electric Blue
    private Color successColor = new Color(34, 197, 94); // Emerald Green
    private Color dangerColor = new Color(239, 68, 68);  // Soft Red
    private Color textColor = new Color(15, 23, 42);
    private Color mutedText = new Color(100, 116, 139);

    public DashboardGuru() {
        setUndecorated(true);
        setTitle("SMS - Sistem Portal Guru");
        setSize(1200, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setShape(new RoundRectangle2D.Double(0, 0, 1200, 800, 50, 50));

        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, gradStart, getWidth(), getHeight(), gradEnd);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 15));
                g2.fillOval(getWidth() - 300, -100, 500, 500);
                g2.fillOval(-150, getHeight() - 300, 400, 400);
                g2.dispose();
            }
        };
        
        root.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent me) {
                pX = me.getX(); pY = me.getY();
            }
        });
        root.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent me) {
                setLocation(getLocation().x + me.getX() - pX, getLocation().y + me.getY() - pY);
            }
        });
        
        setContentPane(root);

        sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(260, 800));
        sidebar.setOpaque(false);
        sidebar.setLayout(null);

        JLabel logo = new JLabel("SMS - GURU");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Inter", Font.BOLD, 24));
        logo.setBounds(30, 40, 200, 40);
        sidebar.add(logo);

        sidebar.add(navBtn("⌂  Beranda", 140, () -> home()));
        sidebar.add(navBtn("📝 Buat Tugas", 200, () -> tugas()));
        sidebar.add(navBtn("📋 Absensi", 260, () -> absensi()));
        sidebar.add(navBtn("📢 Pengumuman", 320, () -> pengumuman()));
        sidebar.add(navBtn("📊 Input Nilai", 380, () -> nilai()));
        
        JButton logoutBtn = navBtn("🚪 Log Out", 680, () -> logout());
        logoutBtn.setForeground(new Color(255, 100, 100));
        sidebar.add(logoutBtn);

        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setOpaque(false);
        mainArea.setBorder(new EmptyBorder(30, 0, 30, 30));

        content = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 50, 50);
                g2.dispose();
            }
        };
        content.setLayout(new BorderLayout());
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(40, 50, 40, 50));

        JButton closeBtn = new JButton("✕");
        closeBtn.setBounds(860, 5, 40, 40);
        closeBtn.setFont(new Font("Inter", Font.BOLD, 14)); 
        closeBtn.setForeground(new Color(180, 180, 180));
        closeBtn.setContentAreaFilled(false);
        closeBtn.setBorder(null);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> System.exit(0));
        
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        headerPanel.setOpaque(false);
        headerPanel.add(closeBtn);
        
        mainArea.add(headerPanel, BorderLayout.NORTH);
        mainArea.add(content, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(mainArea, BorderLayout.CENTER);

        home();
        setVisible(true);
    }

    private JButton navBtn(String text, int y, Runnable action) {
        JButton b = new JButton(text);
        b.setBounds(20, y, 220, 45);
        b.setFont(new Font("Inter", Font.PLAIN, 16));
        b.setForeground(new Color(200, 210, 230));
        b.setContentAreaFilled(false);
        b.setBorder(null);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        return b;
    }

    void home() {
        content.removeAll();
        JPanel p = new JPanel(null);
        p.setOpaque(false);

        JLabel h = new JLabel("Dashboard Utama");
        h.setFont(new Font("Inter", Font.BOLD, 32));
        h.setBounds(0, 0, 500, 40);
        p.add(h);

        JLabel sub = new JLabel("Selamat datang kembali di Panel Kendali Guru.");
        sub.setFont(new Font("Inter", Font.PLAIN, 16));
        sub.setForeground(mutedText);
        sub.setBounds(0, 45, 500, 25);
        p.add(sub);

        p.add(createStatCard("JENIS AKUN", "Guru Pengajar", accentColor, 0, 110));
        p.add(createStatCard("STATUS KONEKSI", "Online Bray ●", successColor, 280, 110));

        JLabel info = new JLabel("<html><body style='width:700px; color:#475569; line-height:1.6;'>"
            + "<h2 style='color:#1e293b; margin-bottom:10px;'>Tentang Aplikasi SMS</h2>"
            + "School Management System (SMS) adalah platform terintegrasi yang dirancang khusus untuk mempermudah "
            + "pendidik dalam mengelola administrasi kelas secara digital.<br><br>"
            + "<b>Fitur utama bagi Guru:</b>"
            + "<ul style='margin-left:20px;'>"
            + "<li><b>Manajemen Tugas:</b> Buat dan distribusikan tugas dengan tenggat waktu yang jelas.</li>"
            + "<li><b>Presensi Digital:</b> Pencatatan kehadiran siswa yang cepat dan akurat.</li>"
            + "<li><b>Pusat Informasi:</b> Publikasikan pengumuman penting secara instan.</li>"
            + "<li><b>Pengolah Nilai:</b> Input dan pantau perkembangan nilai akademik siswa secara real-time.</li>"
            + "</ul>"
            + "Gunakan menu di samping untuk mulai mengelola aktivitas belajar mengajar.</body></html>");
        info.setBounds(0, 280, 750, 350);
        p.add(info);

        content.add(p, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private JPanel createStatCard(String title, String val, Color color, int x, int y) {
        JPanel c = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(248, 250, 252));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.setColor(color);
                g2.fillRect(0, 25, 5, getHeight() - 50);
                g2.dispose();
            }
        };
        c.setOpaque(false);
        c.setBounds(x, y, 260, 130);

        JLabel t = new JLabel(title);
        t.setFont(new Font("Inter", Font.BOLD, 12));
        t.setForeground(mutedText);
        t.setBounds(25, 25, 200, 20);
        c.add(t);

        JLabel v = new JLabel(val);
        v.setFont(new Font("Inter", Font.BOLD, 22));
        v.setForeground(textColor);
        v.setBounds(25, 55, 220, 40);
        c.add(v);

        return c;
    }


 /**
     * Menu Tugas: Menampilkan daftar tugas dalam bentuk Card modern.
     * Menggantikan sistem tabel lama agar UI lebih konsisten dengan bagian lain.
     */
    void tugas() {
        content.removeAll();
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setOpaque(false);

        // --- Header Section ---
        JPanel headerArea = new JPanel(new BorderLayout());
        headerArea.setOpaque(false);
        
        JLabel h = new JLabel("Manajemen Tugas");
        h.setFont(new Font("Inter", Font.BOLD, 30));
        headerArea.add(h, BorderLayout.WEST);

        // Tombol Tambah Tugas
        JButton btnAdd = createModernBtn("+ Buat Tugas Baru", 0, 0);
        btnAdd.setPreferredSize(new Dimension(200, 45));
        btnAdd.addActionListener(e -> showAddTugasForm());
        headerArea.add(btnAdd, BorderLayout.EAST);

        p.add(headerArea, BorderLayout.NORTH);

        // --- Card List Section ---
        // Panel utama untuk menampung card-card tugas
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        // Mengambil data dari database melalui DAO
        List<Tugas> listTugas = TugasDAO.getAllTugas();
        
        if (listTugas != null && !listTugas.isEmpty()) {
            for (Tugas t : listTugas) {
                listPanel.add(createTugasCard(t));
                listPanel.add(Box.createVerticalStrut(15)); // Jarak antar card
            }
        } else {
            // Tampilan jika tidak ada data
            showEmptyState(listPanel);
        }

        // Wrap dalam ScrollPane agar bisa di-scroll jika tugas banyak
        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16); // Scroll lebih smooth

        p.add(scroll, BorderLayout.CENTER);

        content.add(p, BorderLayout.CENTER);
        content.revalidate(); 
        content.repaint();
    }

    /**
     * Membuat Card Tugas individual dengan fitur Hapus untuk Guru.
     */
    private JPanel createTugasCard(Tugas t) {
        JPanel card = new JPanel(new BorderLayout(20, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(new Color(235, 235, 235), 1, true),
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));
        // Membatasi tinggi card agar tidak terlalu melar
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Sisi Kiri: Informasi Tugas
        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        infoPanel.setOpaque(false);

        JLabel lblTitle = new JLabel(t.getJudul());
        lblTitle.setFont(new Font("Inter", Font.BOLD, 18));
        lblTitle.setForeground(new Color(33, 37, 41));

        JLabel lblMeta = new JLabel(t.getDeskripsi() + "  •  Deadline: " + t.getDeadline());
        lblMeta.setFont(new Font("Inter", Font.PLAIN, 14));
        lblMeta.setForeground(new Color(108, 117, 125));

        infoPanel.add(lblTitle);
        infoPanel.add(lblMeta);

        // Sisi Kanan: Tombol Aksi
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 15));
        actionPanel.setOpaque(false);

        JButton btnDelete = new JButton("🗑 Hapus");
        btnDelete.setFont(new Font("Inter", Font.BOLD, 13));
        btnDelete.setForeground(new Color(220, 53, 69)); // Warna bahaya/merah
        btnDelete.setBackground(new Color(255, 245, 245));
        btnDelete.setBorder(BorderFactory.createLineBorder(new Color(220, 53, 69), 1));
        btnDelete.setFocusPainted(false);
        btnDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDelete.setPreferredSize(new Dimension(110, 35));
        
        // Listener Hapus
        btnDelete.addActionListener(e -> konfirmasiHapusTugas(t.getId()));

        actionPanel.add(btnDelete);

        card.add(infoPanel, BorderLayout.CENTER);
        card.add(actionPanel, BorderLayout.EAST);

        return card;
    }

    /**
     * Menampilkan pesan jika tidak ada tugas.
     */
    private void showEmptyState(JPanel panel) {
        panel.setLayout(new GridBagLayout());
        JLabel emptyLabel = new JLabel("Belum ada tugas yang dibuat.");
        emptyLabel.setFont(new Font("Inter", Font.ITALIC, 16));
        emptyLabel.setForeground(Color.GRAY);
        panel.add(emptyLabel);
    }

    private void showAddTugasForm() {
    JDialog dialog = new JDialog(this, "", true);
    dialog.setUndecorated(true); 
    dialog.setBackground(new Color(0, 0, 0, 0)); 
    dialog.setSize(550, 600);
    dialog.setLocationRelativeTo(this);

    // Panel Utama dengan Sudut Tumpul dan Outline Biru
    JPanel p = new JPanel(null) {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // 1. Gambar Background Putih
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30); 
            
            // 2. Gambar Outline Biru
            g2.setColor(new Color(0, 123, 255)); // Warna Biru Modern
            g2.setStroke(new BasicStroke(2));    // Ketebalan garis 2px
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 30, 30);
            
            g2.dispose();
        }
    };
    p.setOpaque(false);
    p.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

    // --- Tombol Close (X) ---
    JButton btnClose = new JButton("✕");
    btnClose.setBounds(500, 15, 30, 30);
    btnClose.setFont(new Font("Inter", Font.BOLD, 18));
    btnClose.setForeground(new Color(150, 150, 150));
    btnClose.setContentAreaFilled(false);
    btnClose.setBorder(null);
    btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
    btnClose.addActionListener(e -> dialog.dispose());
    p.add(btnClose);

    // Header Title
    JLabel h = new JLabel("Input Tugas Baru");
    h.setFont(new Font("Inter", Font.BOLD, 24));
    h.setBounds(40, 30, 300, 35);
    p.add(h);

    int startY = 90, gap = 95;

    // Judul Tugas
    JLabel l1 = new JLabel("Judul Tugas");
    l1.setFont(new Font("Inter", Font.BOLD, 14));
    l1.setBounds(40, startY, 300, 20);
    p.add(l1);
    
    JTextField txtJudul = createStyledTextField();
    txtJudul.setBounds(40, startY + 25, 470, 45);
    p.add(txtJudul);

    // Deskripsi
    JLabel l2 = new JLabel("Deskripsi / Topik");
    l2.setFont(new Font("Inter", Font.BOLD, 14));
    l2.setBounds(40, startY + gap, 300, 20);
    p.add(l2);
    
    JTextField txtDesc = createStyledTextField();
    txtDesc.setBounds(40, startY + gap + 25, 470, 45);
    p.add(txtDesc);

    // Deadline
    JLabel l3 = new JLabel("Tenggat Waktu (YYYY-MM-DD)");
    l3.setFont(new Font("Inter", Font.BOLD, 14));
    l3.setBounds(40, startY + (gap * 2), 300, 20);
    p.add(l3);
    
    JTextField txtDeadline = createStyledTextField();
    txtDeadline.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
    txtDeadline.setBounds(40, startY + (gap * 2) + 25, 470, 45);
    p.add(txtDeadline);

    // Tombol Simpan
    JButton save = createModernBtn("Simpan Tugas", 40, 490);
    save.setSize(470, 55);
    save.addActionListener(e -> {
        String j = txtJudul.getText().trim();
        String d = txtDesc.getText().trim();
        String tgl = txtDeadline.getText().trim();

        if (j.isEmpty() || d.isEmpty() || tgl.isEmpty()) {
            showCustomMessage("Peringatan", "Semua field wajib diisi!", new Color(220, 53, 69));
            return;
        }

        Tugas t = new Tugas();
        t.setJudul(j);
        t.setDeskripsi(d);
        t.setDeadline(tgl);

        if (dao.TugasDAO.insertTugas(t)) {
            dialog.dispose();
            showModernSuccess();
            tugas(); 
        } else {
            showCustomMessage("Error", "Gagal menyimpan tugas!", new Color(220, 53, 69));
        }
    });
    p.add(save);

    dialog.add(p);
    dialog.setVisible(true);
}

  /**
     * Konfirmasi Hapus Tugas dengan gaya Card modern, sudut tumpul, dan outline merah.
     */
    private void konfirmasiHapusTugas(int id) {
        JDialog confirmDialog = new JDialog(this, "", true);
        confirmDialog.setUndecorated(true);
        confirmDialog.setSize(400, 250);
        confirmDialog.setLocationRelativeTo(this);
        confirmDialog.setBackground(new Color(0, 0, 0, 0)); // Transparan agar sudut tumpul terlihat

        // Panel Utama dengan Sudut Tumpul dan Outline Merah
        JPanel p = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Background Putih
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                
                // Outline Merah (Danger)
                g2.setColor(new Color(220, 53, 69)); 
                g2.setStroke(new BasicStroke(2)); // Ketebalan garis 2px
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 30, 30);
                
                g2.dispose();
            }
        };
        p.setOpaque(false);

        // Icon Tong Sampah
        JLabel icon = new JLabel("🗑", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI", Font.PLAIN, 45));
        icon.setForeground(new Color(220, 53, 69));
        icon.setBounds(0, 30, 400, 50);
        p.add(icon);

        JLabel title = new JLabel("Konfirmasi Hapus", SwingConstants.CENTER);
        title.setFont(new Font("Inter", Font.BOLD, 20));
        title.setBounds(0, 90, 400, 30);
        p.add(title);

        JLabel sub = new JLabel("Tugas akan dihapus secara permanen. Lanjutkan?", SwingConstants.CENTER);
        sub.setFont(new Font("Inter", Font.PLAIN, 14));
        sub.setForeground(Color.GRAY);
        sub.setBounds(0, 120, 400, 20);
        p.add(sub);

        // Tombol Batal
        JButton btnCancel = createDialogBtn("Batal", new Color(241, 245, 249), Color.BLACK, 50, 170);
        btnCancel.addActionListener(e -> confirmDialog.dispose());
        p.add(btnCancel);

        // Tombol Ya, Hapus
        JButton btnYes = createDialogBtn("Ya, Hapus", new Color(220, 53, 69), Color.WHITE, 210, 170);
        btnYes.addActionListener(e -> {
            // Memanggil DAO untuk menghapus data di database
            boolean success = dao.TugasDAO.deleteTugas(id);
            confirmDialog.dispose();
            
            if (success) {
                // Tampilkan Status Sukses (Garis Hijau)
                showStatusDialog("Berhasil!", "Data telah dihapus dari database.", new Color(40, 167, 69), "✅");
                tugas(); // Refresh tampilan list tugas di dashboard
            } else {
                // Tampilkan Status Gagal (Garis Merah)
                showStatusDialog("Gagal!", "Data gagal dihapus dari database.", new Color(220, 53, 69), "❌");
            }
        });
        p.add(btnYes);

        confirmDialog.add(p);
        confirmDialog.setVisible(true);
    }

    /**
     * Dialog status untuk memberikan feedback visual (Berhasil/Gagal) dengan Outline.
     */
    private void showStatusDialog(String titleText, String msg, Color themeColor, String iconSymbol) {
        JDialog statusDialog = new JDialog(this, "", true);
        statusDialog.setUndecorated(true);
        statusDialog.setSize(350, 200);
        statusDialog.setLocationRelativeTo(this);
        statusDialog.setBackground(new Color(0, 0, 0, 0)); 

        JPanel p = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Background Putih
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                // Outline sesuai tema (Hijau/Merah)
                g2.setColor(themeColor);
                g2.setStroke(new BasicStroke(3)); 
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 20, 20);
                
                g2.dispose();
            }
        };
        p.setOpaque(false);

        JLabel icon = new JLabel(iconSymbol, SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        icon.setForeground(themeColor);
        icon.setBounds(0, 20, 350, 50);
        p.add(icon);

        JLabel title = new JLabel(titleText, SwingConstants.CENTER);
        title.setFont(new Font("Inter", Font.BOLD, 18));
        title.setForeground(themeColor);
        title.setBounds(0, 75, 350, 25);
        p.add(title);

        JLabel message = new JLabel("<html><center>" + msg + "</center></html>", SwingConstants.CENTER);
        message.setFont(new Font("Inter", Font.PLAIN, 13));
        message.setForeground(Color.GRAY);
        message.setBounds(25, 105, 300, 40);
        p.add(message);

        // Menutup otomatis setelah 2 detik
        javax.swing.Timer timer = new javax.swing.Timer(2000, e -> statusDialog.dispose());
        timer.setRepeats(false);
        timer.start();

        statusDialog.add(p);
        statusDialog.setVisible(true);
    }

// Helper method untuk tombol dialog agar kode lebih bersih
private JButton createDialogBtn(String text, Color bg, Color fg, int x, int y) {
    JButton btn = new JButton(text) {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            super.paintComponent(g);
            g2.dispose();
        }
    };
    btn.setBounds(x, y, 140, 45);
    btn.setFont(new Font("Inter", Font.BOLD, 14));
    btn.setForeground(fg);
    btn.setContentAreaFilled(false);
    btn.setBorderPainted(false);
    btn.setFocusPainted(false);
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    return btn;
}
    
    // ABSENSI 
    void absensi() { 
        content.removeAll();
        JPanel p = new JPanel(null);
        p.setOpaque(false);

        JLabel h = new JLabel("Input Absensi Siswa");
        h.setFont(new Font("Inter", Font.BOLD, 30));
        h.setBounds(0, 0, 500, 40);
        p.add(h);

        JPanel card = createFormCard(550, 480);
        card.setBounds(0, 70, 550, 480);
        p.add(card);

        int labelX = 40, fieldX = 40, startY = 100, gap = 90;

        JLabel lblId = new JLabel("ID Siswa");
        lblId.setFont(new Font("Inter", Font.BOLD, 14));
        lblId.setBounds(labelX, startY, 300, 20);
        card.add(lblId);
        JTextField txtId = createStyledTextField();
        txtId.setBounds(fieldX, startY + 25, 470, 45);
        card.add(txtId);

        JLabel lblTgl = new JLabel("Tanggal Absensi");
        lblTgl.setFont(new Font("Inter", Font.BOLD, 14));
        lblTgl.setBounds(labelX, startY + gap, 300, 20);
        card.add(lblTgl);
        JSpinner spDate = new JSpinner(new SpinnerDateModel());
        spDate.setEditor(new JSpinner.DateEditor(spDate, "yyyy-MM-dd"));
        spDate.setBounds(fieldX, startY + gap + 25, 470, 45);
        card.add(spDate);

        JLabel lblStatus = new JLabel("Status Kehadiran");
        lblStatus.setFont(new Font("Inter", Font.BOLD, 14));
        lblStatus.setBounds(labelX, startY + (gap * 2), 300, 20);
        card.add(lblStatus);
        String[] options = {"Hadir", "Izin", "Sakit", "Alpha"};
        JComboBox<String> comboStatus = new JComboBox<>(options);
        comboStatus.setBounds(fieldX, startY + (gap * 2) + 25, 470, 45);
        card.add(comboStatus);

        JButton btnSave = createModernBtn("Simpan Absensi", fieldX, 390);
        btnSave.setSize(470, 55);
        btnSave.addActionListener(e -> {
            try {
                String idText = txtId.getText().trim();
                String formattedDate = new SimpleDateFormat("yyyy-MM-dd").format((Date)spDate.getValue());
                String status = comboStatus.getSelectedItem().toString();

                if (idText.isEmpty()) {
                    showCustomMessage("Peringatan", "ID Siswa kosong!", dangerColor);
                    return;
                }

                Absensi a = new Absensi();
                a.setIdSiswa(Integer.parseInt(idText));
                a.setIdGuru(1);
                a.setTanggal(formattedDate);
                a.setStatus(status);

                if (AbsensiDAO.insertAbsensi(a)) {
                    showModernSuccess();
                    txtId.setText("");
                } else {
                    showCustomMessage("Error", "Gagal menyimpan!", dangerColor);
                }
            } catch (Exception ex) { showCustomMessage("Input Salah", "ID harus angka!", dangerColor); }
        });
        card.add(btnSave);

        content.add(p, BorderLayout.CENTER);
        content.revalidate(); content.repaint();
    }

    // FITUR PENGUMUMAN
    void pengumuman() { 
        content.removeAll();
        JPanel p = new JPanel(null);
        p.setOpaque(false);

        JLabel h = new JLabel("Input Pengumuman");
        h.setFont(new Font("Inter", Font.BOLD, 30));
        h.setBounds(0, 0, 500, 40);
        p.add(h);

        int y = 80;
        JLabel l1 = new JLabel("Judul Pengumuman");
        l1.setFont(new Font("Inter", Font.BOLD, 14));
        l1.setBounds(0, y, 300, 20);
        p.add(l1);
        JTextField txtJudul = createStyledTextField();
        txtJudul.setBounds(0, y+25, 500, 45);
        p.add(txtJudul);

        JLabel l2 = new JLabel("Isi Pengumuman");
        l2.setFont(new Font("Inter", Font.BOLD, 14));
        l2.setBounds(0, y+90, 300, 20);
        p.add(l2);
        JTextField txtIsi = createStyledTextField();
        txtIsi.setBounds(0, y+115, 500, 45);
        p.add(txtIsi);

        JButton save = createModernBtn("Kirim Pengumuman", 0, y+200);
        save.addActionListener(e -> {
            String j = txtJudul.getText().trim();
            String i = txtIsi.getText().trim();
            if(j.isEmpty() || i.isEmpty()) {
                showCustomMessage("Peringatan", "Data tidak boleh kosong!", dangerColor);
                return;
            }
            Pengumuman pg = new Pengumuman();
            pg.setJudul(j); pg.setIsi(i);
            pg.setTanggal(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
            pg.setIdGuru(1);

            if(PengumumanDAO.insertPengumuman(pg)){
                showModernSuccess();
                txtJudul.setText(""); txtIsi.setText("");
            } else {
                showCustomMessage("Error", "Gagal mengirim!", dangerColor);
            }
        });
        p.add(save);

        content.add(p, BorderLayout.CENTER);
        content.revalidate(); content.repaint();
    }

    // FITUR NILAI
    // ================= FITUR INPUT NILAI GURU =================
void nilai() {
    content.removeAll();
    content.setLayout(new BorderLayout(20, 20));
    content.setBackground(new Color(248, 249, 250)); // Background modern abu-abu muda

    // --- HEADER SECTION ---
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setOpaque(false);
    headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    JLabel title = new JLabel("Panel Penilaian Tugas");
    title.setFont(new Font("Inter", Font.BOLD, 28));
    title.setForeground(new Color(33, 37, 41));
    headerPanel.add(title, BorderLayout.WEST);

    // Tombol Atas Biru Cerah untuk pemicu Dialog
    JButton btnShowInput = createModernBtn("+ Beri Nilai Baru", 0, 0);
    btnShowInput.setBackground(new Color(13, 110, 253));
    btnShowInput.setPreferredSize(new Dimension(200, 45));
    btnShowInput.addActionListener(e -> showInputNilaiDialog());
    headerPanel.add(btnShowInput, BorderLayout.EAST);

    content.add(headerPanel, BorderLayout.NORTH);

    // --- TABLE SECTION (MODERN & BERWARNA) ---
    String[] columns = {"ID SUBMISSION", "JUDUL TUGAS", "LINK / JAWABAN SISWA", "STATUS", "NILAI AKHIR"};
    DefaultTableModel model = new DefaultTableModel(columns, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };

    JTable table = new JTable(model);
    setupColorfulTable(table);

    // Ambil data dari database tanpa kolom nama siswa
    try {
        java.sql.Connection conn = config.Koneksi.getConnection();
        String sql = "SELECT p.id_pengumpulan, t.judul, p.jawaban, p.nilai " +
                     "FROM pengumpulan_tugas p " +
                     "JOIN tugas t ON p.id_tugas = t.id_tugas " +
                     "ORDER BY p.id_pengumpulan DESC";
        
        java.sql.Statement stmt = conn.createStatement();
        java.sql.ResultSet rs = stmt.executeQuery(sql);

        while (rs.next()) {
            Object nilaiObj = rs.getObject("nilai");
            String status = (nilaiObj == null) ? "PENDING" : "TERDAFTAR";
            String nilaiStr = (nilaiObj == null) ? "-" : nilaiObj.toString();
            
            Object[] row = {
                "SUB-" + rs.getInt("id_pengumpulan"),
                rs.getString("judul").toUpperCase(),
                rs.getString("jawaban"),
                status,
                nilaiStr
            };
            model.addRow(row);
        }
    } catch (Exception e) {
        System.out.println("Error Table: " + e.getMessage());
    }

    JScrollPane scroll = new JScrollPane(table);
    scroll.setBorder(BorderFactory.createEmptyBorder());
    scroll.getViewport().setBackground(Color.WHITE);
    
    JPanel tableWrapper = new JPanel(new BorderLayout());
    tableWrapper.setBackground(Color.WHITE);
    tableWrapper.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1));
    tableWrapper.add(scroll);

    content.add(tableWrapper, BorderLayout.CENTER);

    content.revalidate();
    content.repaint();
}

// --- DIALOG INPUT NILAI (Gaya Card dengan Outline Biru) ---
private void showInputNilaiDialog() {
    JDialog dialog = new JDialog(this, "", true);
    dialog.setUndecorated(true);
    dialog.setBackground(new Color(0, 0, 0, 0));
    dialog.setSize(500, 420);
    dialog.setLocationRelativeTo(this);

    JPanel p = new JPanel(null) {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Background putih bersih
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            
            // Outline Biru Modern 3px
            g2.setColor(new Color(13, 110, 253)); 
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 30, 30);
            g2.dispose();
        }
    };
    p.setOpaque(false);

    JLabel h = new JLabel("Beri Nilai Tugas");
    h.setFont(new Font("Inter", Font.BOLD, 22));
    h.setForeground(new Color(33, 37, 41));
    h.setBounds(40, 30, 300, 30);
    p.add(h);

    JButton close = new JButton("✕");
    close.setBounds(440, 20, 40, 40);
    close.setFont(new Font("Inter", Font.BOLD, 18));
    close.setForeground(Color.GRAY);
    close.setContentAreaFilled(false);
    close.setBorder(null);
    close.setCursor(new Cursor(Cursor.HAND_CURSOR));
    close.addActionListener(e -> dialog.dispose());
    p.add(close);

    int y = 95;
    JLabel l1 = new JLabel("ID Submission (Contoh: 12)");
    l1.setFont(new Font("Inter", Font.BOLD, 14));
    l1.setBounds(40, y, 300, 20);
    p.add(l1);

    JTextField txtId = createStyledTextField();
    txtId.setBounds(40, y + 25, 410, 45);
    p.add(txtId);

    JLabel l2 = new JLabel("Masukkan Nilai (0 - 100)");
    l2.setFont(new Font("Inter", Font.BOLD, 14));
    l2.setBounds(40, y + 95, 300, 20);
    p.add(l2);

    JTextField txtNilai = createStyledTextField();
    txtNilai.setBounds(40, y + 120, 410, 45);
    p.add(txtNilai);

    // Tombol Simpan Nilai
    JButton save = createModernBtn("Simpan Nilai", 40, 320);
    save.setSize(410, 50);
    save.setBackground(new Color(13, 110, 253));
    save.addActionListener(e -> {
        try {
            if(txtId.getText().isEmpty() || txtNilai.getText().isEmpty()){
                showCustomMessage("Peringatan", "Semua kolom harus diisi!", new Color(220, 53, 69));
                return;
            }

            // Membersihkan teks jika user mengetik "SUB-12" menjadi "12"
            int id = Integer.parseInt(txtId.getText().toUpperCase().replace("SUB-", "").trim());
            int n = Integer.parseInt(txtNilai.getText());
            
            if(n < 0 || n > 100) {
                showCustomMessage("Input Salah", "Nilai harus antara 0-100", new Color(220, 53, 69));
                return;
            }

            dao.PengumpulanDAO.beriNilai(id, n);
            dialog.dispose();
            showModernSuccess(); // Method notifikasi sukses
            nilai(); // Refresh tabel secara otomatis
            
        } catch (NumberFormatException ex) {
            showCustomMessage("Input Salah", "Gunakan format angka saja!", new Color(220, 53, 69));
        } catch (Exception ex) {
            showCustomMessage("Error", "Gagal: " + ex.getMessage(), new Color(220, 53, 69));
        }
    });
    p.add(save);

    dialog.add(p);
    dialog.setVisible(true);
}

// --- HELPER STYLING TABEL BERWARNA ---
private void setupColorfulTable(JTable table) {
    table.setRowHeight(50);
    table.setFont(new Font("Inter", Font.PLAIN, 14));
    table.setSelectionBackground(new Color(232, 240, 254));
    table.setSelectionForeground(Color.BLACK);
    table.setShowVerticalLines(false);
    table.setGridColor(new Color(245, 245, 245));

    table.getTableHeader().setFont(new Font("Inter", Font.BOLD, 12));
    table.getTableHeader().setBackground(new Color(248, 249, 250));
    table.getTableHeader().setForeground(new Color(108, 117, 125));
    table.getTableHeader().setPreferredSize(new Dimension(0, 40));

    table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            
            if (!isSelected) {
                c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(252, 252, 252));
                
                if (column == 3) { // Kolom Status
                    if ("PENDING".equals(value)) {
                        setForeground(new Color(220, 53, 69)); // Merah
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else {
                        setForeground(new Color(25, 135, 84)); // Hijau
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                } else if (column == 4) { // Kolom Nilai
                    setForeground(new Color(13, 110, 253)); // Biru
                    setFont(getFont().deriveFont(Font.BOLD, 15f));
                } else {
                    setForeground(new Color(33, 37, 41));
                    setFont(getFont().deriveFont(Font.PLAIN));
                }
            }
            return c;
        }
    });
}

    // --- UTILS UI ---
    private JPanel createFormCard(int w, int h) {
        JPanel card = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(248, 250, 252));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, getWidth(), 60, 40, 40);
                g2.fillRect(0, 30, getWidth(), 30);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        JLabel title = new JLabel("ABSENSI IN DONG");
        title.setFont(new Font("Inter", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        title.setBounds(30, 15, 200, 30);
        card.add(title);
        return card;
    }

    private JButton createModernBtn(String text, int x, int y) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        btn.setBounds(x, y, 250, 55);
        btn.setBackground(accentColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Inter", Font.BOLD, 15));
        btn.setContentAreaFilled(false);
        btn.setBorder(null);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JTextField createStyledTextField() {
        JTextField tf = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 25, 25);
                super.paintComponent(g);
                g2.dispose();
            }
            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(226, 232, 240));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 25, 25);
                g2.dispose();
            }
        };
        tf.setOpaque(false);
        tf.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        return tf;
    }

    private void showCustomMessage(String title, String message, Color themeColor) {
        JDialog dialog = new JDialog(this, true);
        dialog.setUndecorated(true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);
        dialog.setBackground(new Color(0,0,0,0));

        JPanel p = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);
                g2.setColor(themeColor);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 40, 40);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        
        JLabel icon = new JLabel("!", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI", Font.BOLD, 50));
        icon.setForeground(themeColor);
        icon.setBounds(0, 30, 400, 60);
        p.add(icon);

        JLabel msg = new JLabel(title, SwingConstants.CENTER);
        msg.setFont(new Font("Inter", Font.BOLD, 20));
        msg.setForeground(textColor);
        msg.setBounds(0, 100, 400, 30);
        p.add(msg);

        JLabel sub = new JLabel(message, SwingConstants.CENTER);
        sub.setFont(new Font("Inter", Font.PLAIN, 14));
        sub.setForeground(mutedText);
        sub.setBounds(20, 135, 360, 20);
        p.add(sub);

        JButton btnOk = new JButton("Tutup") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(themeColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        btnOk.setBounds(130, 180, 140, 45);
        btnOk.setFont(new Font("Inter", Font.BOLD, 14));
        btnOk.setForeground(Color.WHITE);
        btnOk.setContentAreaFilled(false);
        btnOk.setBorder(null);
        btnOk.addActionListener(e -> dialog.dispose());
        p.add(btnOk);

        dialog.add(p);
        dialog.setVisible(true);
    }

    private void showModernSuccess() {
        JDialog dialog = new JDialog(this, true);
        dialog.setUndecorated(true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);
        dialog.setBackground(new Color(0,0,0,0));

        JPanel p = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);
                g2.setColor(successColor);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 40, 40);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        
        JLabel icon = new JLabel("✔", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI", Font.BOLD, 50));
        icon.setForeground(successColor);
        icon.setBounds(0, 30, 400, 60);
        p.add(icon);

        JLabel msg = new JLabel("Sinkronisasi Berhasil!", SwingConstants.CENTER);
        msg.setFont(new Font("Inter", Font.BOLD, 20));
        msg.setForeground(textColor);
        msg.setBounds(0, 100, 400, 30);
        p.add(msg);

        JLabel sub = new JLabel("Data Anda telah aman tersimpan di server.", SwingConstants.CENTER);
        sub.setFont(new Font("Inter", Font.PLAIN, 14));
        sub.setForeground(mutedText);
        sub.setBounds(0, 135, 400, 20);
        p.add(sub);

        JButton btnOk = new JButton("Tutup") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(successColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        btnOk.setBounds(130, 180, 140, 45);
        btnOk.setFont(new Font("Inter", Font.BOLD, 14));
        btnOk.setForeground(Color.WHITE);
        btnOk.setContentAreaFilled(false);
        btnOk.setBorder(null);
        btnOk.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnOk.addActionListener(e -> dialog.dispose());
        p.add(btnOk);

        dialog.add(p);
        dialog.setVisible(true);
    }

    private void logout() {
        JDialog confirmDialog = new JDialog(this, true);
        confirmDialog.setUndecorated(true);
        confirmDialog.setSize(400, 250);
        confirmDialog.setLocationRelativeTo(this);
        confirmDialog.setBackground(new Color(0, 0, 0, 0));

        JPanel p = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);
                g2.setColor(new Color(226, 232, 240));
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 40, 40);
                g2.dispose();
            }
        };
        p.setOpaque(false);

        JLabel icon = new JLabel("🚪", SwingConstants.CENTER); 
        icon.setFont(new Font("Segoe UI", Font.PLAIN, 45));
        icon.setForeground(dangerColor);
        icon.setBounds(0, 30, 400, 50);
        p.add(icon);

        JLabel title = new JLabel("Konfirmasi Logout", SwingConstants.CENTER);
        title.setFont(new Font("Inter", Font.BOLD, 20));
        title.setForeground(textColor);
        title.setBounds(0, 90, 400, 30);
        p.add(title);

        JLabel sub = new JLabel("Apakah Anda yakin ingin keluar dari sistem?", SwingConstants.CENTER);
        sub.setFont(new Font("Inter", Font.PLAIN, 14));
        sub.setForeground(mutedText);
        sub.setBounds(0, 120, 400, 20);
        p.add(sub);

        JButton btnCancel = new JButton("Batal") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(241, 245, 249));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        btnCancel.setBounds(50, 170, 140, 45);
        btnCancel.setFont(new Font("Inter", Font.BOLD, 14));
        btnCancel.setForeground(textColor);
        btnCancel.setContentAreaFilled(false);
        btnCancel.setBorder(null);
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancel.addActionListener(e -> confirmDialog.dispose());
        p.add(btnCancel);

        JButton btnYes = new JButton("Ya, Keluar") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(dangerColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        btnYes.setBounds(210, 170, 140, 45);
        btnYes.setFont(new Font("Inter", Font.BOLD, 14));
        btnYes.setForeground(Color.WHITE);
        btnYes.setContentAreaFilled(false);
        btnYes.setBorder(null);
        btnYes.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnYes.addActionListener(e -> {
            confirmDialog.dispose();
            this.dispose();
            try {
                Class<?> loginClass = Class.forName("LoginFrame");
                JFrame loginFrame = (JFrame) loginClass.getDeclaredConstructor().newInstance();
                loginFrame.setVisible(true);
            } catch (Exception ex) {
                System.out.println("Logout Berhasil.");
            }
        });
        p.add(btnYes);

        confirmDialog.add(p);
        confirmDialog.setVisible(true);
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch(Exception e){}
        SwingUtilities.invokeLater(DashboardGuru::new);
    }
}