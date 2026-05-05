import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import dao.UserDAO;
import model.User;

public class LoginFrame extends JFrame {

    private JTextField username;
    private JPasswordField password;
    private float opacity = 1.0f; // Animasi gerak fadenya
    
    // Warna birunyaa
    private Color startColor = new Color(0, 78, 146);    // Deep Blue
    private Color endColor = new Color(0, 4, 40);       // Midnight Blue
    private Color textColor = new Color(30, 41, 59);     // Slate 900
    private Color accentColor = new Color(37, 99, 235);  // Primary Blue
    private Color successColor = new Color(34, 197, 94); // Green Success

    public LoginFrame() {
        setTitle("Sistem Manajemen Sekolah (SMS)");
        setSize(550, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setUndecorated(true); 
        setShape(new RoundRectangle2D.Double(0, 0, 550, 600, 30, 30));

        
        JPanel background = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));

                GradientPaint gp = new GradientPaint(
                        0, 0, startColor,
                        getWidth(), getHeight(), endColor
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                
            
                g2.setColor(new Color(255, 255, 255, 15));
                g2.fillRect(50, 50, 40, 50);
                g2.drawArc(50, 45, 40, 10, 0, 180);
                
                int[] togaX = {getWidth()-100, getWidth()-60, getWidth()-100, getWidth()-140};
                int[] togaY = {100, 120, 140, 120};
                g2.fillPolygon(togaX, togaY, 4);
                
                g2.rotate(Math.toRadians(45), 100, getHeight()-100);
                g2.fillRect(80, getHeight()-120, 15, 60);
                g2.rotate(Math.toRadians(-45), 100, getHeight()-100);

                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillOval(getWidth()-150, -50, 250, 250);
            }
        };
        background.setLayout(null);

        JButton closeBtn = new JButton("×");
        closeBtn.setBounds(510, 10, 30, 30);
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFont(new Font("Arial", Font.BOLD, 20));
        closeBtn.setContentAreaFilled(false);
        closeBtn.setBorderPainted(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> System.exit(0));
        background.add(closeBtn);

        // Pnel
        JPanel card = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));

                g2.setColor(new Color(0, 0, 0, 30));
                g2.fill(new RoundRectangle2D.Double(5, 5, getWidth()-10, getHeight()-10, 35, 35));
                
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));
            }
        };
        card.setLayout(null);
        card.setBounds(100, 80, 350, 420); 
        card.setOpaque(false);

        JLabel title = new JLabel("LOGIN IN DONG");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(textColor);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBounds(0, 30, 350, 35);
        card.add(title);

        JLabel combinedSubtitle = new JLabel("<html><center>Selamat Datang di Sistem Management School.<br>Silakan masuk ke akun Anda</center></html>");
        combinedSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        combinedSubtitle.setForeground(new Color(100, 116, 139));
        combinedSubtitle.setHorizontalAlignment(SwingConstants.CENTER);
        combinedSubtitle.setBounds(0, 70, 350, 40);
        card.add(combinedSubtitle);

        JLabel userLabel = new JLabel("USERNAME");
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        userLabel.setForeground(new Color(71, 85, 105));
        userLabel.setBounds(40, 130, 100, 20);
        card.add(userLabel);

        username = new JTextField();
        username.setBounds(40, 155, 270, 42);
        username.putClientProperty("JTextField.placeholderText", "Nama Pengguna");
        username.putClientProperty("JComponent.roundRect", true);
        card.add(username);

        JLabel passLabel = new JLabel("PASSWORD");
        passLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        passLabel.setForeground(new Color(71, 85, 105));
        passLabel.setBounds(40, 210, 100, 20);
        card.add(passLabel);

        password = new JPasswordField();
        password.setBounds(40, 235, 270, 42);
        password.putClientProperty("JTextField.placeholderText", "Kata Sandi");
        password.putClientProperty("JComponent.roundRect", true);
        password.putClientProperty("JTextField.showRevealButton", true); 
        card.add(password);

        JButton loginBtn = new JButton("Login Sekarang");
        loginBtn.setBounds(40, 310, 270, 48);
        loginBtn.setBackground(accentColor);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginBtn.putClientProperty("JButton.buttonType", "roundRect");

        // LOGIKA LOGIN TERBARU
        loginBtn.addActionListener(e -> {
            String userIn = username.getText().trim();
            String passIn = new String(password.getPassword()).trim();

            User u = UserDAO.login(userIn, passIn);

            if (u != null) {
                loginBtn.setText("Login Berhasil!");
                loginBtn.setBackground(successColor);
                loginBtn.setEnabled(false);
                
                Timer delayTimer = new Timer(800, eventDelay -> {
                    Timer fadeTimer = new Timer(30, null);
                    fadeTimer.addActionListener(eventFade -> {
                        opacity -= 0.05f; 
                        if (opacity <= 0.0f) {
                            opacity = 0.0f;
                            fadeTimer.stop();
                            
                            if (u.getRole().equalsIgnoreCase("guru")) {
                                new DashboardGuru().setVisible(true);
                            } else if (u.getRole().equalsIgnoreCase("siswa")) {
                                new DashboardSiswa(u).setVisible(true);
                            }
                            
                            this.dispose();
                        }
                        background.repaint();
                    });
                    fadeTimer.start();
                });
                delayTimer.setRepeats(false);
                delayTimer.start();
                
            } else {
                username.putClientProperty("JComponent.outline", "error");
                password.putClientProperty("JComponent.outline", "error");
                JOptionPane.showMessageDialog(this, "Akses ditolak. Kurang Fokus, Ngopi duluuuu!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JLabel copyRight = new JLabel("Copyright © 2026 by Tim Penghancur Komputer");
        copyRight.setFont(new Font("SansSerif", Font.ITALIC, 11));
        copyRight.setForeground(new Color(200, 200, 200));
        copyRight.setHorizontalAlignment(SwingConstants.CENTER);
        copyRight.setBounds(0, 550, 550, 20);
        background.add(copyRight);

        card.add(loginBtn);
        background.add(card);
        add(background);
        
        setVisible(true);
    }
}