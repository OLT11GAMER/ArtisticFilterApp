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

        Color bg    = new Color(30, 30, 34);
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
    //  Sidebar  –  Open → Geometry → Tone → Colour → Noise → Sharpen → Edges → Artistic → Save
    // ════════════════════════════════════════════════════════════════════════
    private JPanel makeSidebar(Color bg) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(bg);
        sidebar.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // ── 1. Open ───────────────────────────────────────────────────
        sidebar.add(primaryBtn("📂  Load Image", e -> loadImage()));
        sidebar.add(bigGap());

        // ── 2. Crop & Transform ───────────────────────────────────────
        sidebar.add(sectionLabel("✂  Crop & Transform"));
        sidebar.add(divider(bg));
        JPanel cropPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        cropPanel.setOpaque(false);
        cropPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        cropPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        cropPanel.add(sideBtnCompact("Center Crop…",    e -> applyCropPercentDialog()));
        cropPanel.add(sideBtnCompact("Crop to Square",  e -> apply(ImageProcessor::cropSquare)));
        cropPanel.add(sideBtnCompact("Crop by Coords…", e -> applyCropCoordinatesDialog()));
        cropPanel.add(sideBtnCompact("Crop to Size…",   e -> applyCropSizeDialog()));
        cropPanel.add(sideBtnCompact("Rotate 90° CW",   e -> apply(ImageProcessor::rotate90)));
        cropPanel.add(sideBtnCompact("Rotate 180°",     e -> apply(ImageProcessor::rotate180)));
        cropPanel.add(sideBtnCompact("Flip Horiz.",     e -> apply(ImageProcessor::flipHorizontal)));
        sidebar.add(cropPanel);
        sidebar.add(bigGap());

        // ── 3. Tone sliders ───────────────────────────────────────────
        sidebar.add(sectionLabel("⚙  Tone"));
        sidebar.add(divider(bg));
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
        sidebar.add(sliderPanel("Brightness", brightnessSlider, bg));
        sidebar.add(sliderPanel("Contrast",   contrastSlider,   bg));
        sidebar.add(bigGap());

        // ── 4. Colour ─────────────────────────────────────────────────
        sidebar.add(sectionLabel("🎨  Colour"));
        sidebar.add(divider(bg));
        sidebar.add(sideBtn("Grayscale",       e -> apply(ImageProcessor::grayscale)));
        sidebar.add(gap());
        sidebar.add(sideBtn("Histogram EQ",    e -> apply(ImageProcessor::histogramEqualization)));
        sidebar.add(gap());
        sidebar.add(sideBtn("Show Histogram",  e -> showHistogram()));
        sidebar.add(bigGap());

        // ── 5. Blur & Noise ───────────────────────────────────────────
        sidebar.add(sectionLabel("🌫  Blur & Noise Reduction"));
        sidebar.add(divider(bg));
        sidebar.add(sideBtn("Gaussian Blur…",  e -> applyGaussianBlurDialog()));
        sidebar.add(gap());
        sidebar.add(sideBtn("Median Filter…",  e -> applyMedianDialog()));
        sidebar.add(bigGap());

        // ── 6. Sharpening ─────────────────────────────────────────────
        sidebar.add(sectionLabel("✨  Sharpening"));
        sidebar.add(divider(bg));
        sidebar.add(sideBtn("Sharpen",         e -> apply(ImageProcessor::sharpen)));
        sidebar.add(gap());
        sidebar.add(sideBtn("Unsharp Mask…",   e -> applyUnsharpDialog()));
        sidebar.add(bigGap());

        // ── 7. Edge Detection ─────────────────────────────────────────
        sidebar.add(sectionLabel("🔲  Edge Detection"));
        sidebar.add(divider(bg));
        sidebar.add(sideBtn("Sobel Edges…",    e -> applySobelDialog()));
        sidebar.add(bigGap());

        // ── 8. Artistic Effects ───────────────────────────────────────
        JPanel artisticPanel = new JPanel();
        artisticPanel.setLayout(new BoxLayout(artisticPanel, BoxLayout.Y_AXIS));
        artisticPanel.setBackground(new Color(44, 32, 65));
        artisticPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(140, 90, 255), 2),
            BorderFactory.createEmptyBorder(8, 8, 10, 8)
        ));
        artisticPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        artisticPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        JLabel ah = new JLabel("🖌  Artistic Effects");
        ah.setFont(new Font("SansSerif", Font.BOLD, 12));
        ah.setForeground(Color.BLACK);
        ah.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        artisticPanel.add(ah);
        artisticPanel.add(artisticBtn("🎭  Cartoon",      e -> apply(ImageProcessor::cartoon)));
        artisticPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        artisticPanel.add(artisticBtn("✏  Pencil Sketch", e -> apply(ImageProcessor::sketch)));
        artisticPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        artisticPanel.add(artisticBtn("🌀  Stylization",  e -> apply(ImageProcessor::stylization)));
        sidebar.add(artisticPanel);
        sidebar.add(bigGap());

        // ── 9. Export / Reset ─────────────────────────────────────────
        sidebar.add(sectionLabel("💾  Export"));
        sidebar.add(divider(bg));
        sidebar.add(sideBtn("Save Processed",    e -> saveImage()));
        sidebar.add(gap());
        sidebar.add(sideBtn("Reset to Original", e -> resetImage()));

        // Scroll pane
        JScrollPane scroll = new JScrollPane(sidebar,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setPreferredSize(new Dimension(230, 0));
        scroll.setBorder(null);
        scroll.getViewport().setBackground(bg);
        scroll.getVerticalScrollBar().setUnitIncrement(12);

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

    private void applyMedianDialog() {
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        JSpinner sizeSpin = new JSpinner(new SpinnerNumberModel(3, 3, 21, 2));
        p.add(new JLabel("Kernel size (odd, 3–21):")); p.add(sizeSpin);
        if (showParamDialog("Median Filter Parameters", p)) {
            int size = (int) sizeSpin.getValue();
            apply(img -> ImageProcessor.medianFilter(img, size));
        }
    }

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

    private void applySobelDialog() {
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        JSpinner threshSpin = new JSpinner(new SpinnerNumberModel(80, 0, 255, 5));
        p.add(new JLabel("Edge threshold (0–255):")); p.add(threshSpin);
        if (showParamDialog("Sobel Edge Detection", p)) {
            int t = (int) threshSpin.getValue();
            apply(img -> ImageProcessor.sobelEdges(img, t));
        }
    }

    private void applyCropPercentDialog() {
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        JSpinner pctSpin = new JSpinner(new SpinnerNumberModel(75, 10, 99, 5));
        p.add(new JLabel("Keep % of each side (10–99):")); p.add(pctSpin);
        if (showParamDialog("Center Crop", p)) {
            int pct = (int) pctSpin.getValue();
            apply(img -> ImageProcessor.cropCenter(img, pct));
        }
    }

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
            @Override protected BufferedImage doInBackground() { return op.run(processedImage); }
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

    private void setStatus(String msg) { statusLabel.setText("  " + msg); }

    private void alert(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  UI factory helpers
    // ════════════════════════════════════════════════════════════════════════

    /** Teal full-width primary button – only used for Load Image */
    private JButton primaryBtn(String text, ActionListener l) {
        JButton b = new JButton(text);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));   // ← full width
        b.setPreferredSize(new Dimension(200, 38));
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setForeground(Color.WHITE);                             // ← white text
        b.setBackground(new Color(30, 120, 160));
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setMargin(new Insets(4, 10, 4, 10));
        b.addActionListener(l);
        return b;
    }

    /** Full-width standard button used for every normal filter/action */
    private JButton sideBtn(String text, ActionListener l) {
        JButton b = new JButton(text);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        b.setPreferredSize(new Dimension(200, 30));
        b.setFont(new Font("SansSerif", Font.PLAIN, 11));
        b.setForeground(Color.BLACK);
        b.setBackground(new Color(100, 100, 110));
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setMargin(new Insets(3, 8, 3, 8));
        b.addActionListener(l);
        return b;
    }

    /** Half-width compact button for the 2-column crop/transform grid */
    private JButton sideBtnCompact(String text, ActionListener l) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.PLAIN, 11));
        b.setForeground(Color.BLACK);
        b.setBackground(new Color(100, 100, 110));
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setMargin(new Insets(3, 4, 3, 4));
        b.addActionListener(l);
        return b;
    }

    /** Standard button used inside the Artistic Effects panel */
    private JButton artisticBtn(String text, ActionListener l) {
        JButton b = new JButton(text);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        b.setPreferredSize(new Dimension(150, 30));
        b.setFont(new Font("SansSerif", Font.PLAIN, 11));
        b.setForeground(Color.BLACK);
        b.setBackground(new Color(100, 100, 110));
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setMargin(new Insets(3, 8, 3, 8));
        b.addActionListener(l);
        return b;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(Color.BLACK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(10, 0, 2, 0));
        return l;
    }

    private JSeparator divider(Color bg) {
        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setForeground(new Color(65, 65, 75));
        sep.setBackground(bg);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        return sep;
    }

    private Component gap()    { return Box.createRigidArea(new Dimension(0, 4)); }
    private Component bigGap() { return Box.createRigidArea(new Dimension(0, 10)); }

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
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        p.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 70, 80), 1), title,
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.PLAIN, 11), new Color(170, 170, 190)));
        p.add(slider, BorderLayout.CENTER);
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