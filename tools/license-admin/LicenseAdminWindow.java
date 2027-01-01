import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.security.GeneralSecurityException;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Small offline desktop form for issuing TurboPR licenses. */
public final class LicenseAdminWindow {
    private static final Color INK = new Color(24, 36, 62);
    private static final Color MUTED = new Color(100, 113, 134);
    private static final Color BLUE = new Color(41, 96, 195);
    private static final Color PALE = new Color(242, 245, 250);
    private static final Color BORDER = new Color(222, 229, 239);

    private final JFrame frame;
    private final JTextField keyPath;
    private final JTextField deviceCode;
    private final JSpinner days;
    private final JTextArea tokenOutput;
    private final JLabel expiryLabel;
    private final JButton copyButton;

    private LicenseAdminWindow() {
        frame = new JFrame("TurboPR — Administration des licences");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(760, 640));
        frame.setSize(800, 680);
        frame.setLocationRelativeTo(null);

        String userHome = System.getProperty("user.home", "");
        Path defaultKey = Paths.get(userHome, ".config", "turbopr-license", "private.pem");
        keyPath = new JTextField(defaultKey.toString(), 28);
        deviceCode = new JTextField(28);
        days = new JSpinner(new SpinnerNumberModel(30, 1, 3650, 1));
        tokenOutput = new JTextArea(6, 48);
        tokenOutput.setEditable(false);
        tokenOutput.setLineWrap(true);
        tokenOutput.setWrapStyleWord(true);
        tokenOutput.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        tokenOutput.setBackground(Color.WHITE);
        tokenOutput.setBorder(BorderFactory.createEmptyBorder(10, 11, 10, 11));
        expiryLabel = new JLabel("Saisissez le code appareil et la durée de validité.");
        expiryLabel.setForeground(MUTED);
        copyButton = new JButton("Copier le jeton");
        copyButton.setEnabled(false);

        buildUi();
    }

    public static void open() {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // The default Swing look and feel is sufficient if the system theme is unavailable.
            }
            new LicenseAdminWindow().frame.setVisible(true);
        });
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(PALE);
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JPanel header = new JPanel(new BorderLayout(0, 7));
        header.setBackground(INK);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INK),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)));
        JLabel title = new JLabel("TurboPR  ·  Administration des licences");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 23));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Générez un jeton lié à un appareil, même sans connexion Internet.");
        subtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        subtitle.setForeground(new Color(205, 218, 240));
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(19, 21, 18, 21)));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 5, 7, 5);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        addLabel(card, c, "Clé privée");
        c.gridy++;
        JPanel keyRow = new JPanel(new BorderLayout(8, 0));
        keyRow.setOpaque(false);
        JButton chooseKey = new JButton("Parcourir…");
        chooseKey.addActionListener(event -> choosePrivateKey());
        keyRow.add(keyPath, BorderLayout.CENTER);
        keyRow.add(chooseKey, BorderLayout.EAST);
        card.add(keyRow, c);

        c.gridy++;
        addLabel(card, c, "Code appareil affiché dans TurboPR");
        c.gridy++;
        deviceCode.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        deviceCode.setToolTipText("Exemple de format : AMN-0QTB-0000-1001-0110-0110");
        card.add(deviceCode, c);

        c.gridy++;
        addLabel(card, c, "Durée de validité");
        c.gridy++;
        days.setPreferredSize(new Dimension(120, 32));
        JPanel daysRow = new JPanel(new BorderLayout());
        daysRow.setOpaque(false);
        daysRow.add(days, BorderLayout.WEST);
        JLabel maxDays = new JLabel("  1 à 3650 jours");
        maxDays.setForeground(MUTED);
        daysRow.add(maxDays, BorderLayout.CENTER);
        card.add(daysRow, c);

        c.gridy++;
        c.insets = new Insets(14, 5, 4, 5);
        JButton issueButton = new JButton("Générer le jeton");
        issueButton.setBackground(BLUE);
        issueButton.setForeground(Color.WHITE);
        issueButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        issueButton.setFocusPainted(false);
        issueButton.addActionListener(event -> issue());
        card.add(issueButton, c);

        c.gridy++;
        c.insets = new Insets(12, 5, 4, 5);
        addLabel(card, c, "Jeton généré");
        c.gridy++;
        c.insets = new Insets(2, 5, 5, 5);
        JScrollPane tokenScroll = new JScrollPane(tokenOutput);
        tokenScroll.setBorder(BorderFactory.createLineBorder(new Color(222, 229, 239)));
        tokenScroll.setPreferredSize(new Dimension(500, 128));
        card.add(tokenScroll, c);

        c.gridy++;
        c.insets = new Insets(5, 5, 4, 5);
        JPanel resultRow = new JPanel(new BorderLayout(10, 0));
        resultRow.setOpaque(false);
        resultRow.add(expiryLabel, BorderLayout.CENTER);
        copyButton.addActionListener(event -> copyToken());
        resultRow.add(copyButton, BorderLayout.EAST);
        card.add(resultRow, c);

        root.add(card, BorderLayout.CENTER);
        JLabel footer = new JLabel("La clé privée reste sur cet ordinateur. Ne la partagez jamais.", SwingConstants.CENTER);
        footer.setForeground(MUTED);
        footer.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        root.add(footer, BorderLayout.SOUTH);
        frame.setContentPane(root);
        frame.getRootPane().setDefaultButton(issueButton);
    }

    private static void addLabel(JPanel panel, GridBagConstraints c, String text) {
        JLabel label = new JLabel(text);
        label.setForeground(INK);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        panel.add(label, c);
    }

    private void choosePrivateKey() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Sélectionner la clé privée");
        chooser.setFileFilter(new FileNameExtensionFilter("Clé privée PEM (*.pem)", "pem"));
        File current = new File(keyPath.getText().trim());
        if (current.getParentFile() != null && current.getParentFile().isDirectory()) {
            chooser.setCurrentDirectory(current.getParentFile());
        }
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            keyPath.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void issue() {
        try {
            String pathText = keyPath.getText().trim();
            if (pathText.isEmpty()) {
                throw new IllegalArgumentException("Sélectionnez d’abord le fichier private.pem.");
            }
            LicenseAdmin.IssuedLicense issued = LicenseAdmin.createLicense(
                    Paths.get(pathText), deviceCode.getText(), ((Number) days.getValue()).intValue());
            tokenOutput.setText(issued.token);
            tokenOutput.setCaretPosition(0);
            DateTimeFormatter frenchDate = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRENCH);
            expiryLabel.setText("Jeton créé · valable jusqu’au "
                    + issued.expiresOn.format(frenchDate) + " · " + issued.deviceCode);
            expiryLabel.setForeground(new Color(35, 125, 82));
            copyButton.setEnabled(true);
        } catch (IOException | GeneralSecurityException | IllegalArgumentException e) {
            tokenOutput.setText("");
            expiryLabel.setText("Impossible de générer le jeton.");
            expiryLabel.setForeground(new Color(170, 54, 54));
            copyButton.setEnabled(false);
            JOptionPane.showMessageDialog(frame, e.getMessage(), "Impossible de générer le jeton", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void copyToken() {
        String token = tokenOutput.getText().trim();
        if (token.isEmpty()) {
            return;
        }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(token), null);
        expiryLabel.setText("Jeton copié. Vous pouvez l’envoyer à l’utilisateur.");
        expiryLabel.setForeground(new Color(35, 125, 82));
    }
}
