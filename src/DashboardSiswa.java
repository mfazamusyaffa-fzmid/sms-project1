import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.*;
import java.sql.*;
import java.util.ArrayList;
import config.Koneksi;
import dao.PengumpulanDAO;
import model.PengumpulanTugas;
import model.User;

public class DashboardSiswa extends JFrame {

    private JPanel content;
    private JPanel sidebar;
    private String namaSiswa = "Siswa";
    private int pX, pY;
    private User user;

    private Color gradStart = new Color(15, 23, 42);
    private Color gradEnd = new Color(30, 58, 138);
    private Color accentColor = new Color(59, 130, 246);
    private Color successColor = new Color(34, 197, 94);
    private Color dangerColor = new Color(239, 68, 68);
    private Color textColor = new Color(15, 23, 42);
    private Color mutedText = new Color(100, 116, 139);

    private int getUserIdSafe() {
        try {
            if (user == null) return 1;
            try {
                return (int) user.getClass().getMethod("getId").invoke(user);
            } catch (Exception e1) {
                try {
                    return (int) user.getClass().getMethod("getId_user").invoke(user);
                } catch (Exception e2) {
                    try {
                        return (int) user.getClass().getMethod("getUserId").invoke(user);
                    } catch (Exception e3) {
                        return 1;
                    }
                }
            }
        } catch (Exception e) {
            return 1;
        }
    }

    public DashboardSiswa(User user) {
        this();
        this.user = user;
        if (user != null) {
            this.namaSiswa = user.getUsername();
        }
    }

    public DashboardSiswa() {
        setUndecorated(true);
        setTitle("SMS - Sistem Portal Siswa");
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

        JLabel logo = new JLabel("SMS - SISWA");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Inter", Font.BOLD, 24));
        logo.setBounds(30, 40, 200, 40);
        sidebar.add(logo);

        sidebar.add(navBtn("⌂   Beranda", 140, () -> home()));
        sidebar.add(navBtn("📚 Lihat Tugas", 200, () -> lihatTugas()));
        sidebar.add(navBtn("📤 Kumpul Tugas", 260, () -> kumpulTugas()));
        sidebar.add(navBtn("📋 Cek Absensi", 320, () -> cekAbsensi()));
        sidebar.add(navBtn("📢 Pengumuman", 380, () -> lihatPengumuman()));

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

    // --- HOME SECTION ---
    void home() {
        content.removeAll();
        JPanel p = new JPanel(null);
        p.setOpaque(false);

        JLabel h = new JLabel("Dashboard Siswa");
        h.setFont(new Font("Inter", Font.BOLD, 32));
        h.setBounds(0, 0, 500, 40);
        p.add(h);

        JLabel sub = new JLabel("Selamat datang kembali, " + namaSiswa);
        sub.setFont(new Font("Inter", Font.PLAIN, 16));
        sub.setForeground(mutedText);
        sub.setBounds(0, 45, 500, 25);
        p.add(sub);

        p.add(createStatCard("JENIS AKUN", "Siswa Aktif", accentColor, 0, 110));
        p.add(createStatCard("STATUS KONEKSI", "Online Bray●", successColor, 280, 110));

        JLabel info = new JLabel("<html><body style='width:700px; color:#475569; line-height:1.6;'>"
                + "<h2 style='color:#1e293b; margin-bottom:10px;'>Tentang Aplikasi SMS</h2>"
                + "School Management System (SMS) membantu kamu untuk tetap terorganisir dalam mengikuti "
                + "pembelajaran digital secara real-time.<br><br>"
                + "<b>Fitur utama bagi Siswa:</b>"
                + "<ul style='margin-left:20px;'>"
                + "<li><b>Lihat & Kumpul Tugas:</b> Pantau tugas yang diberikan dan kumpulkan jawaban secara instan.</li>"
                + "<li><b>Riwayat Presensi:</b> Lihat catatan kehadiran kamu selama semester berjalan.</li>"
                + "<li><b>Papan Pengumuman:</b> Jangan lewatkan informasi penting dari sekolah atau guru.</li>"
                + "</ul>"
                + "Gunakan menu di samping untuk mulai belajar.</body></html>");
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

    private JPanel createDataCard(String title, String subtitle, String date, String extra) {
        JPanel card = new JPanel(new BorderLayout(15, 5)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(new Color(226, 232, 240));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(15, 20, 15, 20));
        card.setMaximumSize(new Dimension(900, 110));

        JPanel left = new JPanel(new GridLayout(2, 1));
        left.setOpaque(false);
        
        JLabel t = new JLabel(title);
        t.setFont(new Font("Inter", Font.BOLD, 16));
        t.setForeground(textColor);
        
        JLabel st = new JLabel(subtitle);
        st.setFont(new Font("Inter", Font.PLAIN, 13));
        st.setForeground(mutedText);
        
        left.add(t); left.add(st);

        JPanel right = new JPanel(new GridLayout(2, 1));
        right.setOpaque(false);
        
        JLabel d = new JLabel(date, SwingConstants.RIGHT);
        d.setFont(new Font("Inter", Font.BOLD, 12));
        d.setForeground(accentColor);
        
        JLabel ex = new JLabel(extra, SwingConstants.RIGHT);
        ex.setFont(new Font("Inter", Font.ITALIC, 12));
        ex.setForeground(mutedText);
        
        right.add(d); right.add(ex);

        card.add(left, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);
        
        return card;
    }

    void lihatTugas() {
        content.removeAll();
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setOpaque(false);

        JLabel h = new JLabel("Daftar Tugas Tersedia");
        h.setFont(new Font("Inter", Font.BOLD, 30));
        p.add(h, BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        p.add(scroll, BorderLayout.CENTER);

        JButton refresh = createModernBtn("Refresh Data", 0, 0);
        refresh.setPreferredSize(new Dimension(250, 55));
        
        Runnable loadData = () -> {
            new Thread(() -> {
                try {
                    Connection conn = config.Koneksi.getConnection();
                    if (conn == null) return;

                    Statement st = conn.createStatement();
                    ResultSet rs = st.executeQuery("SELECT * FROM tugas ORDER BY id_tugas DESC");
                    
                    SwingUtilities.invokeLater(() -> listPanel.removeAll());

                    while(rs.next()){
                        JPanel card = createDataCard(
                            rs.getString("judul"),
                            rs.getString("deskripsi"),
                            "Deadline: " + rs.getString("deadline"),
                            "ID: " + rs.getString("id_tugas")
                        );
                        SwingUtilities.invokeLater(() -> {
                            listPanel.add(card);
                            listPanel.add(Box.createVerticalStrut(10));
                        });
                    }
                    SwingUtilities.invokeLater(() -> {
                        listPanel.revalidate();
                        listPanel.repaint();
                    });
                } catch(Exception ex) { ex.printStackTrace(); }
            }).start();
        };

        refresh.addActionListener(e -> loadData.run());
        p.add(refresh, BorderLayout.SOUTH);

        content.add(p, BorderLayout.CENTER);
        loadData.run();
        content.revalidate(); content.repaint();
    }

    // ================== PERBAIKAN FITUR KUMPUL TUGAS (CLASSROOM STYLE) ==================
    void kumpulTugas() {
        content.removeAll();
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setOpaque(false);

        JLabel h = new JLabel("Tugas Kelas");
        h.setFont(new Font("Inter", Font.BOLD, 30));
        p.add(h, BorderLayout.NORTH);

        JPanel cardContainer = new JPanel();
        cardContainer.setLayout(new BoxLayout(cardContainer, BoxLayout.Y_AXIS));
        cardContainer.setOpaque(false);

        JScrollPane scroll = new JScrollPane(cardContainer);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        p.add(scroll, BorderLayout.CENTER);

        new Thread(() -> {
            try (Connection conn = Koneksi.getConnection()) {
                // Ambil daftar tugas
                String sqlTugas = "SELECT * FROM tugas ORDER BY id_tugas DESC";
                PreparedStatement psTugas = conn.prepareStatement(sqlTugas);
                ResultSet rsTugas = psTugas.executeQuery();

                while (rsTugas.next()) {
                    int idTugas = rsTugas.getInt("id_tugas");
                    String judul = rsTugas.getString("judul");
                    String deskripsi = rsTugas.getString("deskripsi");

                    // Cek apakah siswa sudah mengumpulkan tugas ini
                    String sqlCek = "SELECT * FROM pengumpulan_tugas WHERE id_tugas = ? AND id_siswa = ?";
                    PreparedStatement psCek = conn.prepareStatement(sqlCek);
                    psCek.setInt(1, idTugas);
                    psCek.setInt(2, getUserIdSafe());
                    ResultSet rsCek = psCek.executeQuery();

                    boolean sudahKumpul = false;
                    String jawabanLama = "";
                    if (rsCek.next()) {
                        sudahKumpul = true;
                        jawabanLama = rsCek.getString("jawaban");
                    }

                    final boolean finalSudah = sudahKumpul;
                    final String finalJawab = jawabanLama;

                    // Buat Card (Kotak Tumpul)
                    JPanel taskCard = createTaskBox(judul, deskripsi, finalSudah, () -> {
                        tampilkanFormInput(idTugas, judul, finalJawab, finalSudah);
                    });

                    SwingUtilities.invokeLater(() -> {
                        cardContainer.add(taskCard);
                        cardContainer.add(Box.createVerticalStrut(15));
                        cardContainer.revalidate();
                        cardContainer.repaint();
                    });
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();

        content.add(p, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private JPanel createTaskBox(String judul, String desc, boolean isDone, Runnable onClick) {
        JPanel card = new JPanel(new BorderLayout(20, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.setColor(new Color(230, 235, 245));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 30, 30);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(20, 25, 20, 25));
        card.setMaximumSize(new Dimension(1000, 110));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel textSide = new JPanel(new GridLayout(2, 1, 0, 5));
        textSide.setOpaque(false);
        
        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(new Font("Inter", Font.BOLD, 18));
        lblTitle.setForeground(textColor);

        JLabel lblDesc = new JLabel(desc);
        lblDesc.setFont(new Font("Inter", Font.PLAIN, 14));
        lblDesc.setForeground(mutedText);

        textSide.add(lblTitle);
        textSide.add(lblDesc);

        JPanel actionSide = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 10));
        actionSide.setOpaque(false);
        
        JButton btn = new JButton(isDone ? "Edit Jawaban" : "Kirim Tugas") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isDone ? new Color(245, 158, 11) : accentColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(140, 40));
        btn.setFont(new Font("Inter", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorder(null);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> onClick.run());
        
        actionSide.add(btn);

        card.add(textSide, BorderLayout.CENTER);
        card.add(actionSide, BorderLayout.EAST);

        // Tambahkan fungsi klik pada seluruh area kotak
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { onClick.run(); }
        });

        return card;
    }

    private void tampilkanFormInput(int idTugas, String judul, String jawabanLama, boolean isEdit) {
        content.removeAll();
        JPanel p = new JPanel(null);
        p.setOpaque(false);

        JLabel h = new JLabel(isEdit ? "Edit Jawaban" : "Kumpulkan Tugas");
        h.setFont(new Font("Inter", Font.BOLD, 28));
        h.setBounds(0, 0, 500, 40);
        p.add(h);

        JLabel sub = new JLabel("Tugas: " + judul);
        sub.setFont(new Font("Inter", Font.PLAIN, 16));
        sub.setForeground(mutedText);
        sub.setBounds(0, 45, 500, 25);
        p.add(sub);

        JLabel lblJawab = new JLabel("Jawaban / Link Tugas Anda:");
        lblJawab.setFont(new Font("Inter", Font.BOLD, 14));
        lblJawab.setBounds(0, 110, 300, 20);
        p.add(lblJawab);

        JTextField txtJawaban = createStyledTextField();
        txtJawaban.setBounds(0, 140, 600, 50);
        if(isEdit) txtJawaban.setText(jawabanLama);
        p.add(txtJawaban);

        JButton save = createModernBtn(isEdit ? "Simpan Perubahan" : "Kirim Sekarang", 0, 220);
        save.addActionListener(e -> {
            try {
                if(txtJawaban.getText().isEmpty()){
                    showCustomMessage("Peringatan", "Jawaban tidak boleh kosong!", dangerColor);
                    return;
                }
                
                PengumpulanTugas pt = new PengumpulanTugas();
                pt.setIdTugas(idTugas);
                pt.setIdSiswa(getUserIdSafe()); 
                pt.setJawaban(txtJawaban.getText());

                if(isEdit) {
                    // Logika Update (Gunakan PengumpulanDAO)
                    PengumpulanDAO.updateTugas(pt); 
                } else {
                    PengumpulanDAO.kumpulTugas(pt);
                }
                
                showModernSuccess();
                kumpulTugas(); // Kembali ke list
            } catch (Exception ex) {
                showCustomMessage("Gagal", "Terjadi kesalahan sistem", dangerColor);
            }
        });
        p.add(save);

        JButton back = createModernBtn("Batal", 270, 220);
        back.setBackground(new Color(148, 163, 184));
        back.addActionListener(e -> kumpulTugas());
        p.add(back);

        content.add(p, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }
    // =======================================================================================

    void cekAbsensi() {
        content.removeAll();
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setOpaque(false);

        JLabel h = new JLabel("Riwayat Kehadiran Saya");
        h.setFont(new Font("Inter", Font.BOLD, 30));
        p.add(h, BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        p.add(scroll, BorderLayout.CENTER);

        JButton refresh = createModernBtn("Cek Absensi Terbaru", 0, 0);
        refresh.setPreferredSize(new Dimension(250, 55));

        Runnable loadAbsen = () -> {
            new Thread(() -> {
                try {
                    Connection conn = Koneksi.getConnection();
                    int idSiswa = getUserIdSafe();
                    PreparedStatement ps = conn.prepareStatement("SELECT * FROM absensi WHERE id_siswa = ? ORDER BY tanggal DESC");
                    ps.setInt(1, idSiswa);
                    ResultSet rs = ps.executeQuery();
                    
                    SwingUtilities.invokeLater(() -> listPanel.removeAll());

                    while(rs.next()){
                        String status = rs.getString("status");
                        JPanel card = createDataCard(
                            "Status: " + status,
                            "Tercatat di sistem sekolah",
                            rs.getString("tanggal"),
                            "Guru ID: " + rs.getString("id_guru")
                        );
                        SwingUtilities.invokeLater(() -> {
                            listPanel.add(card);
                            listPanel.add(Box.createVerticalStrut(10));
                        });
                    }
                    SwingUtilities.invokeLater(() -> {
                        listPanel.revalidate();
                        listPanel.repaint();
                    });
                } catch(Exception ex) { ex.printStackTrace(); }
            }).start();
        };

        refresh.addActionListener(e -> loadAbsen.run());
        p.add(refresh, BorderLayout.SOUTH);

        content.add(p, BorderLayout.CENTER);
        loadAbsen.run();
        content.revalidate(); content.repaint();
    }

    void lihatPengumuman() {
        content.removeAll();
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setOpaque(false);

        JLabel h = new JLabel("Pengumuman Sekolah");
        h.setFont(new Font("Inter", Font.BOLD, 30));
        p.add(h, BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        p.add(scroll, BorderLayout.CENTER);

        JButton load = createModernBtn("Buka Pengumuman", 0, 0);
        load.setPreferredSize(new Dimension(250, 55));

        Runnable loadNews = () -> {
            new Thread(() -> {
                try {
                    Connection conn = Koneksi.getConnection();
                    Statement st = conn.createStatement();
                    ResultSet rs = st.executeQuery("SELECT * FROM pengumuman ORDER BY tanggal DESC");
                    
                    SwingUtilities.invokeLater(() -> listPanel.removeAll());

                    while(rs.next()){
                        JPanel card = createDataCard(
                            "📢 " + rs.getString("judul"),
                            rs.getString("isi"),
                            rs.getString("tanggal"),
                            "Official"
                        );
                        SwingUtilities.invokeLater(() -> {
                            listPanel.add(card);
                            listPanel.add(Box.createVerticalStrut(10));
                        });
                    }
                    SwingUtilities.invokeLater(() -> {
                        listPanel.revalidate();
                        listPanel.repaint();
                    });
                } catch(Exception ex) { ex.printStackTrace(); }
            }).start();
        };

        load.addActionListener(e -> loadNews.run());
        p.add(load, BorderLayout.SOUTH);

        content.add(p, BorderLayout.CENTER);
        loadNews.run();
        content.revalidate(); content.repaint();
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

        JLabel msg = new JLabel("Berhasil!", SwingConstants.CENTER);
        msg.setFont(new Font("Inter", Font.BOLD, 20));
        msg.setForeground(textColor);
        msg.setBounds(0, 100, 400, 30);
        p.add(msg);

        JLabel sub = new JLabel("Data telah diperbarui di sistem.", SwingConstants.CENTER);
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

        JLabel sub = new JLabel("Yakin nih ingin keluar?", SwingConstants.CENTER);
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
        SwingUtilities.invokeLater(DashboardSiswa::new);
    }
}