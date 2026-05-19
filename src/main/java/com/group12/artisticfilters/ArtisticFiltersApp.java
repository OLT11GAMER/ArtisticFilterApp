package com.group12.artisticfilters;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;

public class ArtisticFiltersApp extends JFrame {

    // ─── State ───────────────────────────────────────────────────────────────
    private BufferedImage originalImage, processedImage;

    // ─── Image panels ────────────────────────────────────────────────────────
    private final JLabel originalLabel   = new JLabel("Drop or load an image…", SwingConstants.CENTER);
    private final JLabel processedLabel  = new JLabel("Processed image", SwingConstants.CENTER);

    // ─── Adjustment sliders ──────────────────────────────────────────────────
    private final JSlider brightnessSlider = new JSlider(-100, 100, 0);
    private final JSlider contrastSlider   = new JSlider(25, 250, 100);

    // ─── Status bar ──────────────────────────────────────────────────────────
    private final JLabel statusLabel = new JLabel(" Ready  |  No image loaded");

    // ─────────────────────────────────────────────────────────────────────────
    public ArtisticFiltersApp() {
        super("Artistic Filters – Group 12");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1340, 820);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        ((JComponent)getContentPane()).setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        getRootPane().setBorder(BorderFactory.createLineBorder(new Color(70, 70, 80), 1));

        // colour scheme (dark professional)
        Color bg   = new Color(30, 30, 34);
        Color panel = new Color(42, 42, 48);

        getContentPane().setBackground(bg);

        add(makeImageArea(bg, panel), BorderLayout.CENTER);
        add(makeSidebar(panel),       BorderLayout.EAST);
        add(makeStatusBar(bg),        BorderLayout.SOUTH);
        setJMenuBar(makeMenuBar());
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Image display area
    // ════════════════════════════════════════════════════════════════════════
    private JPanel makeImageArea(Color bg, Color panel) {
        originalLabel.setOpaque(true);
        originalLabel.setBackground(new Color(20, 20, 23));
        originalLabel.setForeground(new Color(120, 120, 130));
        originalLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        originalLabel.setBorder(titledBorder("Original Image"));

        processedLabel.setOpaque(true);
        processedLabel.setBackground(new Color(20, 20, 23));
        processedLabel.setForeground(new Color(120, 120, 130));
        processedLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        processedLabel.setBorder(titledBorder("Processed Image"));

        JScrollPane sp1 = new JScrollPane(originalLabel);
        JScrollPane sp2 = new JScrollPane(processedLabel);
        sp1.setBackground(bg); sp2.setBackground(bg);
        sp1.getViewport().setBackground(new Color(20, 20, 23));
        sp2.getViewport().setBackground(new Color(20, 20, 23));

        JPanel p = new JPanel(new GridLayout(1, 2, 8, 0));
        p.setBackground(bg);
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 0));
        p.add(sp1); p.add(sp2);
        return p;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Right-side control sidebar
    // ════════════════════════════════════════════════════════════════════════
    private JPanel makeSidebar(Color bg) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(bg);
        sidebar.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        sidebar.setPreferredSize(new Dimension(210, 0));

        // ── File ──────────────────────────────────────────────────────
        sidebar.add(sectionLabel("📁  File"));
        sidebar.add(sideBtn("Load Image",        e -> loadImage()));
        sidebar.add(sideBtn("Save Processed",     e -> saveImage()));
        sidebar.add(sideBtn("Reset to Original",  e -> resetImage()));
        sidebar.add(gap());

        // ── Colour & Tone ─────────────────────────────────────────────
        sidebar.add(sectionLabel("🎨  Colour & Tone"));
        sidebar.add(sideBtn("Grayscale",           e -> apply(ImageProcessor::grayscale)));
        sidebar.add(sideBtn("Histogram EQ",        e -> apply(ImageProcessor::histogramEqualization)));
        sidebar.add(sideBtn("Show Histogram",      e -> showHistogram()));
        sidebar.add(gap());

        // ── Blur / Noise ──────────────────────────────────────────────
        sidebar.add(sectionLabel("🌫  Blur & Noise"));
        sidebar.add(sideBtn("Gaussian Blur…",      e -> applyGaussianBlurDialog()));
        sidebar.add(sideBtn("Median Filter…",      e -> applyMedianDialog()));
        sidebar.add(gap());

        // ── Sharpening ────────────────────────────────────────────────
        sidebar.add(sectionLabel("✨  Sharpening"));
        sidebar.add(sideBtn("Sharpen",             e -> apply(ImageProcessor::sharpen)));
        sidebar.add(sideBtn("Unsharp Mask…",       e -> applyUnsharpDialog()));
        sidebar.add(gap());

        // ── Edges ─────────────────────────────────────────────────────
        sidebar.add(sectionLabel("🔲  Edges"));
        sidebar.add(sideBtn("Sobel Edges…",        e -> applySobelDialog()));
        sidebar.add(gap());

        // ── Crop / Transform ──────────────────────────────────────────
        sidebar.add(sectionLabel("✂  Crop & Transform"));
        JPanel cropPanel = new JPanel(new GridLayout(0, 2, 6, 6));
        cropPanel.setOpaque(false);
        cropPanel.add(sideBtnCompact("Center Crop…",    e -> applyCropPercentDialog()));
        cropPanel.add(sideBtnCompact("Crop by Coords…", e -> applyCropCoordinatesDialog()));
        cropPanel.add(sideBtnCompact("Crop to Square",  e -> apply(ImageProcessor::cropSquare)));
        cropPanel.add(sideBtnCompact("Crop to Size…",   e -> applyCropSizeDialog()));
        cropPanel.add(sideBtnCompact("Rotate 90° CW",   e -> apply(ImageProcessor::rotate90)));
        cropPanel.add(sideBtnCompact("Rotate 180°",     e -> apply(ImageProcessor::rotate180)));
        cropPanel.add(sideBtnCompact("Flip Horizontal", e -> apply(ImageProcessor::flipHorizontal)));
        sidebar.add(cropPanel);
        sidebar.add(gap());

        // ── Artistic ──────────────────────────────────────────────────
        sidebar.add(sectionLabel("🖌  Artistic Effects"));
        sidebar.add(sideBtn("Cartoon",             e -> apply(ImageProcessor::cartoon)));
        sidebar.add(sideBtn("Pencil Sketch",       e -> apply(ImageProcessor::sketch)));
        sidebar.add(sideBtn("Stylization",         e -> apply(ImageProcessor::stylization)));
        sidebar.add(gap());

        // ── Adjustment sliders ────────────────────────────────────────
        JPanel adjustPanel = new JPanel();
        adjustPanel.setLayout(new BoxLayout(adjustPanel, BoxLayout.Y_AXIS));
        adjustPanel.setBackground(bg);
        adjustPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        adjustPanel.add(sectionLabel("⚙  Adjustments"));
        configSlider(brightnessSlider, 50);
        configSlider(contrastSlider, 50);
        brightnessSlider.addChangeListener(e -> {
            if (!brightnessSlider.getValueIsAdjusting())
                apply(img -> ImageProcessor.brightness(img, brightnessSlider.getValue()));
        });
        contrastSlider.addChangeListener(e -> {
            if (!contrastSlider.getValueIsAdjusting())
                apply(img -> ImageProcessor.contrast(img, contrastSlider.getValue() / 100.0));
        });
        adjustPanel.add(sliderPanel("Brightness", brightnessSlider, bg));
        adjustPanel.add(sliderPanel("Contrast",   contrastSlider,   bg));

        JPanel controlsPanel = new JPanel();
        controlsPanel.setLayout(new BoxLayout(controlsPanel, BoxLayout.Y_AXIS));
        controlsPanel.setBackground(bg);
        controlsPanel.add(sidebar);
        controlsPanel.add(adjustPanel);

        JScrollPane scroll = new JScrollPane(controlsPanel,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setPreferredSize(new Dimension(220, 0));
        scroll.setBorder(null);
        scroll.getViewport().setBackground(bg);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(bg);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Status bar
    // ════════════════════════════════════════════════════════════════════════
    private JPanel makeStatusBar(Color bg) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 3));
        bar.setBackground(new Color(20, 20, 23));
        statusLabel.setForeground(new Color(160, 160, 170));
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        bar.add(statusLabel);
        return bar;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Menu bar
    // ════════════════════════════════════════════════════════════════════════
    private JMenuBar makeMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        addMenuItem(file, "Load Image",        e -> loadImage());
        addMenuItem(file, "Save Processed",    e -> saveImage());
        file.addSeparator();
        addMenuItem(file, "Reset to Original", e -> resetImage());
        file.addSeparator();
        addMenuItem(file, "Exit",              e -> System.exit(0));

        JMenu view = new JMenu("View");
        addMenuItem(view, "Show Histogram",    e -> showHistogram());

        bar.add(file);
        bar.add(view);
        return bar;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Parameter dialogs
    // ════════════════════════════════════════════════════════════════════════

    /** Gaussian blur – radius & sigma */
    private void applyGaussianBlurDialog() {
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        JSpinner radiusSpin = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        JSpinner sigmaSpin  = new JSpinner(new SpinnerNumberModel(1.0, 0.1, 10.0, 0.1));
        p.add(new JLabel("Radius (1–10):")); p.add(radiusSpin);
        p.add(new JLabel("Sigma (0.1–10):")); p.add(sigmaSpin);
        if (showParamDialog("Gaussian Blur Parameters", p)) {
            int    r = (int)   radiusSpin.getValue();
            double s = (double) sigmaSpin.getValue();
            apply(img -> ImageProcessor.gaussianBlur(img, r, s));
        }
    }

    /** Median filter – kernel size */
    private void applyMedianDialog() {
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        JSpinner sizeSpin = new JSpinner(new SpinnerNumberModel(3, 3, 21, 2));
        p.add(new JLabel("Kernel size (odd, 3–21):")); p.add(sizeSpin);
        if (showParamDialog("Median Filter Parameters", p)) {
            int size = (int) sizeSpin.getValue();
            apply(img -> ImageProcessor.medianFilter(img, size));
        }
    }

    /** Unsharp mask – strength, radius, sigma */
    private void applyUnsharpDialog() {
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        JSpinner strSpin    = new JSpinner(new SpinnerNumberModel(1.5, 0.1, 5.0, 0.1));
        JSpinner radiusSpin = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));
        JSpinner sigmaSpin  = new JSpinner(new SpinnerNumberModel(1.0, 0.1, 5.0, 0.1));
        p.add(new JLabel("Strength (0.1–5):")); p.add(strSpin);
        p.add(new JLabel("Radius (1–5):"));     p.add(radiusSpin);
        p.add(new JLabel("Sigma (0.1–5):"));    p.add(sigmaSpin);
        if (showParamDialog("Unsharp Mask Parameters", p)) {
            double str = (double) strSpin.getValue();
            int    r   = (int)   radiusSpin.getValue();
            double s   = (double) sigmaSpin.getValue();
            apply(img -> ImageProcessor.unsharpMask(img, str, r, s));
        }
    }

    /** Sobel edges – threshold */
    private void applySobelDialog() {
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        JSpinner threshSpin = new JSpinner(new SpinnerNumberModel(80, 0, 255, 5));
        p.add(new JLabel("Edge threshold (0–255):")); p.add(threshSpin);
        if (showParamDialog("Sobel Edge Detection", p)) {
            int t = (int) threshSpin.getValue();
            apply(img -> ImageProcessor.sobelEdges(img, t));
        }
    }

    /** Center crop – percentage to keep */
    private void applyCropPercentDialog() {
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        JSpinner pctSpin = new JSpinner(new SpinnerNumberModel(75, 10, 99, 5));
        p.add(new JLabel("Keep % of each side (10–99):")); p.add(pctSpin);
        if (showParamDialog("Center Crop", p)) {
            int pct = (int) pctSpin.getValue();
            apply(img -> ImageProcessor.cropCenter(img, pct));
        }
    }

    /** Crop to exact pixel dimensions */
    private void applyCropSizeDialog() {
        if (processedImage == null) { alert("Load an image first."); return; }
        int curW = processedImage.getWidth(), curH = processedImage.getHeight();
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        JSpinner wSpin = new JSpinner(new SpinnerNumberModel(curW / 2, 1, curW, 1));
        JSpinner hSpin = new JSpinner(new SpinnerNumberModel(curH / 2, 1, curH, 1));
        p.add(new JLabel("Width (px):")); p.add(wSpin);
        p.add(new JLabel("Height (px):")); p.add(hSpin);
        p.add(new JLabel("Current size:"));
        p.add(new JLabel(curW + " × " + curH + " px"));
        if (showParamDialog("Crop to Exact Size", p)) {
            int cw = (int) wSpin.getValue(), ch = (int) hSpin.getValue();
            apply(img -> ImageProcessor.cropToSize(img, cw, ch));
        }
    }

    /** Crop using explicit coordinates */
    private void applyCropCoordinatesDialog() {
        if (processedImage == null) { alert("Load an image first."); return; }
        int curW = processedImage.getWidth(), curH = processedImage.getHeight();
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        JSpinner xSpin = new JSpinner(new SpinnerNumberModel(0, 0, curW - 1, 1));
        JSpinner ySpin = new JSpinner(new SpinnerNumberModel(0, 0, curH - 1, 1));
        JSpinner wSpin = new JSpinner(new SpinnerNumberModel(curW / 2, 1, curW, 1));
        JSpinner hSpin = new JSpinner(new SpinnerNumberModel(curH / 2, 1, curH, 1));
        p.add(new JLabel("X (px):")); p.add(xSpin);
        p.add(new JLabel("Y (px):")); p.add(ySpin);
        p.add(new JLabel("Width (px):")); p.add(wSpin);
        p.add(new JLabel("Height (px):")); p.add(hSpin);
        if (showParamDialog("Crop by Coordinates", p)) {
            int cx = (int) xSpin.getValue(), cy = (int) ySpin.getValue();
            int cw = (int) wSpin.getValue(), ch = (int) hSpin.getValue();
            apply(img -> ImageProcessor.cropCoordinates(img, cx, cy, cw, ch));
        }
    }

    /** Generic helper – show a dialog and return true if user clicked OK. */
    private boolean showParamDialog(String title, JPanel content) {
        int res = JOptionPane.showConfirmDialog(this, content, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return res == JOptionPane.OK_OPTION;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Core operations
    // ════════════════════════════════════════════════════════════════════════
    private interface Operation { BufferedImage run(BufferedImage img); }

    private void apply(Operation op) {
        if (processedImage == null) { alert("Load an image first."); return; }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        SwingWorker<BufferedImage, Void> worker = new SwingWorker<>() {
            @Override protected BufferedImage doInBackground() {
                return op.run(processedImage);
            }
            @Override protected void done() {
                try {
                    processedImage = get();
                    display(processedImage, processedLabel);
                    setStatus("Done  |  " + processedImage.getWidth() + " × " + processedImage.getHeight() + " px");
                } catch (Exception ex) {
                    alert("Filter error: " + ex.getCause().getMessage());
                } finally {
                    setCursor(Cursor.getDefaultCursor());
                }
            }
        };
        worker.execute();
    }

    private void loadImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Images (JPG, PNG, BMP, GIF)", "jpg", "jpeg", "png", "bmp", "gif"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                originalImage  = ImageIO.read(chooser.getSelectedFile());
                processedImage = ImageProcessor.copy(originalImage);
                brightnessSlider.setValue(0);
                contrastSlider.setValue(100);
                display(originalImage,  originalLabel);
                display(processedImage, processedLabel);
                setStatus("Loaded: " + chooser.getSelectedFile().getName()
                        + "  |  " + originalImage.getWidth() + " × " + originalImage.getHeight() + " px");
            } catch (Exception ex) {
                alert("Could not load image: " + ex.getMessage());
            }
        }
    }

    private void saveImage() {
        if (processedImage == null) { alert("No processed image to save."); return; }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("processed.png"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                ImageIO.write(processedImage, "png", chooser.getSelectedFile());
                setStatus("Saved: " + chooser.getSelectedFile().getName());
            } catch (Exception ex) {
                alert("Could not save image: " + ex.getMessage());
            }
        }
    }

    private void resetImage() {
        if (originalImage != null) {
            processedImage = ImageProcessor.copy(originalImage);
            brightnessSlider.setValue(0);
            contrastSlider.setValue(100);
            display(processedImage, processedLabel);
            setStatus("Reset  |  " + processedImage.getWidth() + " × " + processedImage.getHeight() + " px");
        }
    }

    private void showHistogram() {
        if (processedImage == null) { alert("Load an image first."); return; }
        JFrame f = new JFrame("Histogram – " + processedImage.getWidth() + "×" + processedImage.getHeight());
        f.add(new HistogramPanel(ImageProcessor.histogram(processedImage)));
        f.pack(); f.setLocationRelativeTo(this); f.setVisible(true);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Display helpers
    // ════════════════════════════════════════════════════════════════════════
    private void display(BufferedImage img, JLabel label) {
        int maxW = 580, maxH = 640;
        double scale = Math.min(maxW / (double) img.getWidth(), maxH / (double) img.getHeight());
        Image scaled = scale < 1
                ? img.getScaledInstance((int)(img.getWidth()*scale), (int)(img.getHeight()*scale), Image.SCALE_SMOOTH)
                : img;
        label.setIcon(new ImageIcon(scaled));
        label.setText(null);
    }

    private void setStatus(String msg) {
        statusLabel.setText("  " + msg);
    }

    private void alert(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  UI factory helpers
    // ════════════════════════════════════════════════════════════════════════
    private JButton sideBtn(String text, ActionListener l) {
        JButton b = new JButton(text);
        b.setPreferredSize(new Dimension(110, 28));
        b.setMinimumSize(new Dimension(90, 28));
        b.setMaximumSize(new Dimension(140, 28));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setFont(new Font("SansSerif", Font.PLAIN, 11));
        b.setMargin(new Insets(2, 6, 2, 6));
        b.setFocusPainted(false);
        b.addActionListener(l);
        return b;
    }

    private JButton sideBtnCompact(String text, ActionListener l) {
        JButton b = new JButton(text);
        b.setPreferredSize(new Dimension(90, 26));
        b.setMinimumSize(new Dimension(70, 26));
        b.setMaximumSize(new Dimension(100, 26));
        b.setFont(new Font("SansSerif", Font.PLAIN, 11));
        b.setMargin(new Insets(2, 4, 2, 4));
        b.setFocusPainted(false);
        b.addActionListener(l);
        return b;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(new Color(180, 180, 200));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(6, 2, 2, 2));
        return l;
    }

    private Component gap() {
        return Box.createRigidArea(new Dimension(0, 3));
    }

    private void configSlider(JSlider s, int spacing) {
        s.setMajorTickSpacing(spacing);
        s.setPaintTicks(true);
        s.setPaintLabels(true);
        s.setOpaque(false);
        s.setForeground(new Color(200, 200, 220));
    }

    private JPanel sliderPanel(String title, JSlider slider, Color bg) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(bg);
        p.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 70, 80), 1), title,
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.PLAIN, 11), new Color(170, 170, 190)));
        p.add(slider, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        return p;
    }

    private TitledBorder titledBorder(String title) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 70, 80), 1), title,
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), new Color(200, 200, 220));
    }

    private void addMenuItem(JMenu menu, String text, ActionListener l) {
        JMenuItem item = new JMenuItem(text);
        item.addActionListener(l);
        menu.add(item);
    }

    // ════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new ArtisticFiltersApp().setVisible(true);
        });
    }
}
