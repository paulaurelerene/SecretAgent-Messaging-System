import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.concurrent.ExecutionException;

public class SecretAgentClientGUI extends JFrame {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 1236;
    private static final Color BG = Color.decode("#07121F");
    private static final Color PANEL = Color.decode("#142333");
    private static final Color EDITOR = Color.decode("#0D1B2A");
    private static final Color CYAN = Color.decode("#22D3EE");
    private static final Color GREEN = Color.decode("#4ADE80");
    private static final Color TEXT = Color.decode("#F1F5F9");
    private static final Color MUTED = Color.decode("#A5B8CB");
    private static final Color BORDER = Color.decode("#24566E");
    private final JTextArea encryptedText = editor(true);
    private final JTextArea decryptedText = editor(false);
    private final JLabel connection = new JLabel("Checking server...");
    private final JLabel status = new JLabel("Ready | Character-shift demo (+10)");
    private final JButton open = button("Select File", "folder", false);
    private final JButton decipher = button("Decipher", "unlock", true);
    private final JButton save = button("Save Message", "save", false);
    private final JButton clear = button("Clear", "clear", false);
    private boolean busy, checking;
    private final Timer monitor;

    public SecretAgentClientGUI() {
        super("Secret Agent Messaging System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(760, 520));
        setSize(1100, 690);
        setLocationRelativeTo(null);
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(18, 20, 14, 20));
        setContentPane(root);
        root.add(header(), BorderLayout.NORTH);
        JPanel editors = new JPanel(new GridLayout(1, 2, 16, 0));
        editors.setOpaque(false);
        editors.add(editorPanel("Encrypted Message", "lock", CYAN, encryptedText));
        editors.add(editorPanel("Decrypted Message", "unlock", GREEN, decryptedText));
        root.add(editors, BorderLayout.CENTER);
        JPanel lower = new JPanel(new BorderLayout(0, 14));
        lower.setOpaque(false);
        JPanel actions = new JPanel(new GridLayout(1, 4, 12, 0));
        actions.setOpaque(false);
        for (JButton control : new JButton[]{open, decipher, save, clear}) actions.add(control);
        lower.add(actions, BorderLayout.NORTH);
        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(6, 2, 0, 2));
        status.setForeground(MUTED);
        footer.add(status, BorderLayout.CENTER);
        JLabel endpoint = new JLabel(HOST + ":" + PORT + "  |  TCP");
        endpoint.setForeground(MUTED);
        footer.add(endpoint, BorderLayout.EAST);
        lower.add(footer, BorderLayout.SOUTH);
        root.add(lower, BorderLayout.SOUTH);
        open.addActionListener(e -> selectFile());
        decipher.addActionListener(e -> decipherMessage());
        save.addActionListener(e -> saveMessage());
        clear.addActionListener(e -> { encryptedText.setText(""); decryptedText.setText(""); status.setText("Ready | Character-shift demo (+10)"); });
        monitor = new Timer(5000, e -> checkConnection());
        monitor.start();
        checkConnection();
    }

    private JPanel header() {
        JPanel p = new JPanel(new BorderLayout(18, 0));
        p.setBackground(PANEL);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,2,0,CYAN),new EmptyBorder(18,20,18,20)));
        JPanel brand = new JPanel(new BorderLayout(16, 0));
        brand.setOpaque(false);
        brand.add(new JLabel(new LineIcon("shield", CYAN, 48)), BorderLayout.WEST);
        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("SECRET AGENT");
        title.setFont(new Font("SansSerif", Font.BOLD, 32)); title.setForeground(TEXT);
        JLabel subtitle = new JLabel("M E S S A G I N G   S Y S T E M");
        subtitle.setFont(new Font("SansSerif", Font.BOLD, 15)); subtitle.setForeground(CYAN);
        JLabel caption = new JLabel("Client-server message deciphering");
        caption.setForeground(MUTED); caption.setFont(new Font("SansSerif", Font.PLAIN, 13));
        names.add(title); names.add(Box.createVerticalStrut(4)); names.add(subtitle); names.add(Box.createVerticalStrut(9)); names.add(caption);
        brand.add(names, BorderLayout.CENTER);
        p.add(brand, BorderLayout.CENTER);
        JPanel right = new JPanel(new BorderLayout(0,8)); right.setOpaque(false);
        BufferedImage photo = loadHeader();
        if (photo != null) {
            JComponent photoView = new JComponent() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    double scale = Math.max((double)getWidth()/photo.getWidth(), (double)getHeight()/photo.getHeight());
                    int w=(int)Math.ceil(photo.getWidth()*scale), h=(int)Math.ceil(photo.getHeight()*scale);
                    g2.drawImage(photo,(getWidth()-w)/2,(getHeight()-h)/2,w,h,null); g2.dispose();
                }
            };
            photoView.setPreferredSize(new Dimension(230,85));
            right.add(photoView, BorderLayout.CENTER);
        }
        connection.setForeground(MUTED); connection.setFont(new Font("SansSerif", Font.BOLD, 14));
        connection.setHorizontalAlignment(SwingConstants.RIGHT);
        right.add(connection, BorderLayout.SOUTH); p.add(right, BorderLayout.EAST);
        return p;
    }

    private static BufferedImage loadHeader() {
        // Support launch from the project root, source directory or classpath.
        for (Path path : new Path[]{Path.of("assets", "server-header.jpg"), Path.of("..", "assets", "server-header.jpg")}) {
            try { if (Files.isRegularFile(path)) return ImageIO.read(path.toFile()); } catch(IOException ignored) {}
        }
        try (InputStream in = SecretAgentClientGUI.class.getResourceAsStream("/assets/server-header.jpg")) {
            return in == null ? null : ImageIO.read(in);
        } catch (IOException e) { return null; }
    }

    private static JTextArea editor(boolean editable) {
        JTextArea area = new JTextArea();
        area.setEditable(editable); area.setLineWrap(true); area.setWrapStyleWord(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 16));
        area.setBackground(EDITOR); area.setForeground(TEXT); area.setCaretColor(CYAN);
        area.setSelectionColor(Color.decode("#18536B")); area.setSelectedTextColor(TEXT);
        area.setBorder(new EmptyBorder(12,12,12,12));
        return area;
    }

    private static JPanel editorPanel(String title, String icon, Color accent, JTextArea area) {
        JPanel p = new JPanel(new BorderLayout(0, 12)); p.setBackground(PANEL);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(15,15,15,15)));
        JLabel heading = new JLabel(title, new LineIcon(icon, accent, 24), SwingConstants.LEADING);
        heading.setFont(new Font("SansSerif", Font.BOLD, 18)); heading.setForeground(TEXT); heading.setIconTextGap(12);
        p.add(heading, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(area); scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        p.add(scroll, BorderLayout.CENTER); return p;
    }

    private static JButton button(String title, String icon, boolean primary) {
        JButton b = new JButton(title, new LineIcon(icon, primary ? BG : CYAN, 20));
        b.setFont(new Font("SansSerif", Font.BOLD, 14)); b.setIconTextGap(8);
        b.setForeground(primary ? BG : TEXT); b.setBackground(primary ? CYAN : PANEL);
        b.setOpaque(true); b.setContentAreaFilled(true); b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),new EmptyBorder(13,8,13,8)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }

    private void selectFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                encryptedText.setText(Files.readString(chooser.getSelectedFile().toPath(), StandardCharsets.UTF_8));
                decryptedText.setText(""); status.setText("Loaded: " + chooser.getSelectedFile().getName());
            } catch (IOException e) { showError("Unable to read the selected text file."); }
        }
    }

    private void saveMessage() {
        if (decryptedText.getText().isEmpty()) { showError("No deciphered message to save."); return; }
        JFileChooser chooser = new JFileChooser(); chooser.setSelectedFile(new File("deciphered-message.txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            Path target = chooser.getSelectedFile().toPath();
            if (Files.exists(target) && JOptionPane.showConfirmDialog(this, "Replace existing file?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try { Files.writeString(target, decryptedText.getText(), StandardCharsets.UTF_8); status.setText("Saved: " + target.getFileName()); }
            catch (IOException e) { showError("Unable to save the message."); }
        }
    }

    private void checkConnection() {
        if (busy || checking) return;
        checking = true;
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() {
                try (Socket socket = new Socket()) { socket.connect(new InetSocketAddress(HOST,PORT), 1000); return true; }
                catch (IOException e) { return false; }
            }
            @Override protected void done() {
                checking = false;
                if (busy) return;
                try { setConnection(get()); } catch (Exception e) { setConnection(false); }
            }
        }.execute();
    }

    private void setConnection(boolean online) {
        connection.setText(online ? "\u25CF  TCP server reachable" : "\u25CF  Server offline");
        connection.setForeground(online ? GREEN : Color.decode("#F87171"));
    }

    private void decipherMessage() {
        String message = encryptedText.getText();
        if (message.isEmpty()) { showError("Enter or select an encrypted message first."); return; }
        if (message.indexOf('\n') >= 0 || message.indexOf('\r') >= 0) { showError("The original server accepts only one line. Multiline support will require a protocol update."); return; }
        if (message.equalsIgnoreCase("shutdown")) { showError("This word is reserved by the original server."); return; }
        setBusy(true); status.setText("Deciphering message...");
        new SwingWorker<String,Void>() {
            @Override protected String doInBackground() throws IOException {
                try (Socket socket = new Socket()) {
                    socket.connect(new InetSocketAddress(HOST,PORT), 3000); socket.setSoTimeout(5000);
                    try (PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
                         BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
                        out.println(message);
                        String response = in.readLine();
                        if (response == null) throw new EOFException("No response from server");
                        return response;
                    }
                }
            }
            @Override protected void done() {
                try { decryptedText.setText(get()); setConnection(true); status.setText("Message successfully deciphered."); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); status.setText("Request interrupted."); }
                catch (ExecutionException e) { decryptedText.setText(""); status.setText("Request failed."); showError("No valid server response. Verify that the server is running."); }
                finally { setBusy(false); checkConnection(); }
            }
        }.execute();
    }

    private void setBusy(boolean value) {
        busy = value; encryptedText.setEditable(!value);
        for (JButton b : new JButton[]{open, decipher, save, clear}) b.setEnabled(!value);
    }

    private void showError(String message) { JOptionPane.showMessageDialog(this,message,"Secret Agent",JOptionPane.WARNING_MESSAGE); }

    // Simple vector symbols drawn with Java2D; no external icon assets required.
    private static final class LineIcon implements Icon {
        private final String kind; private final Color color; private final int size;
        LineIcon(String kind, Color color, int size) { this.kind=kind; this.color=color; this.size=size; }
        public int getIconWidth(){return size;} public int getIconHeight(){return size;}
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D d=(Graphics2D)g.create(); d.translate(x,y); d.scale(size/24.0,size/24.0);
            d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            d.setColor(color); d.setStroke(new BasicStroke(1.7f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            switch(kind) {
                case "shield" -> { Path2D path=new Path2D.Double(); path.moveTo(12,2);path.lineTo(21,6);path.lineTo(20,14);path.quadTo(19,19,12,22);path.quadTo(5,19,4,14);path.lineTo(3,6);path.closePath();d.draw(path);d.drawLine(8,12,11,15);d.drawLine(11,15,16,9); }
                case "lock", "unlock" -> {d.drawRoundRect(5,10,14,11,3,3);d.draw(new Arc2D.Double(8,2,8,12,kind.equals("unlock")?0:0,kind.equals("unlock")?150:180,Arc2D.OPEN));d.drawLine(12,14,12,17);}
                case "folder" -> {Path2D p=new Path2D.Double();p.moveTo(2,6);p.lineTo(9,6);p.lineTo(12,9);p.lineTo(22,9);p.lineTo(22,20);p.lineTo(2,20);p.closePath();d.draw(p);}
                case "save" -> {d.drawRoundRect(3,3,18,18,2,2);d.drawRect(7,3,10,6);d.drawRect(7,13,10,8);}
                case "clear" -> {d.draw(new Arc2D.Double(4,4,16,16,45,290,Arc2D.OPEN));d.drawLine(4,4,4,10);d.drawLine(4,10,10,10);}
            }
            d.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SecretAgentClientGUI().setVisible(true));
    }
}
