import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.io.File;
import java.util.Random;
import javax.imageio.ImageIO;
import javax.swing.*;

// Image augmentation techniques
class ImageAugmentation {
    private Random random = new Random();
    
    // 1. Rotation
    public BufferedImage rotate(BufferedImage original, double angle) {
        int width = original.getWidth();
        int height = original.getHeight();
        
        BufferedImage rotated = new BufferedImage(width, height, original.getType());
        Graphics2D g2d = rotated.createGraphics();
        
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, 
                           RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.rotate(Math.toRadians(angle), width / 2.0, height / 2.0);
        g2d.drawImage(original, 0, 0, null);
        g2d.dispose();
        
        return rotated;
    }
    
    // 2. Horizontal Flip
    public BufferedImage flipHorizontal(BufferedImage original) {
        int width = original.getWidth();
        int height = original.getHeight();
        
        BufferedImage flipped = new BufferedImage(width, height, original.getType());
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                flipped.setRGB(width - 1 - x, y, original.getRGB(x, y));
            }
        }
        
        return flipped;
    }
    
    // 3. Vertical Flip
    public BufferedImage flipVertical(BufferedImage original) {
        int width = original.getWidth();
        int height = original.getHeight();
        
        BufferedImage flipped = new BufferedImage(width, height, original.getType());
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                flipped.setRGB(x, height - 1 - y, original.getRGB(x, y));
            }
        }
        
        return flipped;
    }
    
    // 4. Brightness adjustment
    public BufferedImage adjustBrightness(BufferedImage original, float factor) {
        int width = original.getWidth();
        int height = original.getHeight();
        
        BufferedImage adjusted = new BufferedImage(width, height, original.getType());
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = original.getRGB(x, y);
                Color color = new Color(rgb);
                
                int r = Math.min(255, (int) (color.getRed() * factor));
                int g = Math.min(255, (int) (color.getGreen() * factor));
                int b = Math.min(255, (int) (color.getBlue() * factor));
                
                adjusted.setRGB(x, y, new Color(r, g, b).getRGB());
            }
        }
        
        return adjusted;
    }
    
    // 5. Contrast adjustment
    public BufferedImage adjustContrast(BufferedImage original, double factor) {
        int width = original.getWidth();
        int height = original.getHeight();
        
        BufferedImage adjusted = new BufferedImage(width, height, original.getType());
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = original.getRGB(x, y);
                Color color = new Color(rgb);
                
                int r = clamp((int) (factor * (color.getRed() - 128) + 128));
                int g = clamp((int) (factor * (color.getGreen() - 128) + 128));
                int b = clamp((int) (factor * (color.getBlue() - 128) + 128));
                
                adjusted.setRGB(x, y, new Color(r, g, b).getRGB());
            }
        }
        
        return adjusted;
    }
    
    // 6. Gaussian noise
    public BufferedImage addGaussianNoise(BufferedImage original, double stdDev) {
        int width = original.getWidth();
        int height = original.getHeight();
        
        BufferedImage noisy = new BufferedImage(width, height, original.getType());
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = original.getRGB(x, y);
                Color color = new Color(rgb);
                
                int r = clamp((int) (color.getRed() + random.nextGaussian() * stdDev));
                int g = clamp((int) (color.getGreen() + random.nextGaussian() * stdDev));
                int b = clamp((int) (color.getBlue() + random.nextGaussian() * stdDev));
                
                noisy.setRGB(x, y, new Color(r, g, b).getRGB());
            }
        }
        
        return noisy;
    }
    
    // 7. Zoom (crop and resize)
    public BufferedImage zoom(BufferedImage original, double factor) {
        int width = original.getWidth();
        int height = original.getHeight();
        
        int newWidth = (int) (width / factor);
        int newHeight = (int) (height / factor);
        
        int x = (width - newWidth) / 2;
        int y = (height - newHeight) / 2;
        
        BufferedImage cropped = original.getSubimage(x, y, newWidth, newHeight);
        
        BufferedImage zoomed = new BufferedImage(width, height, original.getType());
        Graphics2D g2d = zoomed.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, 
                           RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(cropped, 0, 0, width, height, null);
        g2d.dispose();
        
        return zoomed;
    }
    
    // 8. Gaussian blur
    public BufferedImage gaussianBlur(BufferedImage original, int radius) {
        int width = original.getWidth();
        int height = original.getHeight();
        
        BufferedImage blurred = new BufferedImage(width, height, original.getType());
        
        float[] matrix = createGaussianKernel(radius);
        
        ConvolveOp op = new ConvolveOp(new Kernel(radius, radius, matrix), 
                                      ConvolveOp.EDGE_NO_OP, null);
        blurred = op.filter(original, blurred);
        
        return blurred;
    }
    
    // 9. Shear transformation
    public BufferedImage shear(BufferedImage original, double shearX, double shearY) {
        int width = original.getWidth();
        int height = original.getHeight();
        
        BufferedImage sheared = new BufferedImage(width, height, original.getType());
        Graphics2D g2d = sheared.createGraphics();
        
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, 
                           RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        
        java.awt.geom.AffineTransform transform = new java.awt.geom.AffineTransform();
        transform.shear(shearX, shearY);
        
        g2d.drawImage(original, transform, null);
        g2d.dispose();
        
        return sheared;
    }
    
    // 10. Color shift
    public BufferedImage colorShift(BufferedImage original, int redShift, 
                                   int greenShift, int blueShift) {
        int width = original.getWidth();
        int height = original.getHeight();
        
        BufferedImage shifted = new BufferedImage(width, height, original.getType());
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = original.getRGB(x, y);
                Color color = new Color(rgb);
                
                int r = clamp(color.getRed() + redShift);
                int g = clamp(color.getGreen() + greenShift);
                int b = clamp(color.getBlue() + blueShift);
                
                shifted.setRGB(x, y, new Color(r, g, b).getRGB());
            }
        }
        
        return shifted;
    }
    
    // Helper methods
    private int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
    
    private float[] createGaussianKernel(int radius) {
        int size = radius * radius;
        float[] kernel = new float[size];
        float sigma = radius / 3.0f;
        float sum = 0.0f;
        
        int index = 0;
        for (int i = 0; i < radius; i++) {
            for (int j = 0; j < radius; j++) {
                int x = i - radius / 2;
                int y = j - radius / 2;
                kernel[index] = (float) Math.exp(-(x * x + y * y) / (2 * sigma * sigma));
                sum += kernel[index];
                index++;
            }
        }
        
        // Normalize
        for (int i = 0; i < size; i++) {
            kernel[i] /= sum;
        }
        
        return kernel;
    }
}

// Main application panel
class ImageAugmentationPanel extends JPanel implements ActionListener {
    private BufferedImage originalImage;
    private BufferedImage augmentedImage;
    private ImageAugmentation augmentor;
    
    private JComboBox<String> augmentationTypeBox;
    private JSlider parameterSlider;
    private JLabel parameterLabel, infoLabel;
    private JButton loadButton, applyButton, saveButton, resetButton;
    private JPanel imagePanel;
    
    public ImageAugmentationPanel() {
        setPreferredSize(new Dimension(1200, 800));
        setLayout(new BorderLayout());
        
        augmentor = new ImageAugmentation();
        createDefaultImage();
        
        setupControls();
        setupImagePanel();
    }
    
    private void createDefaultImage() {
        // Create a simple colored image for demonstration
        originalImage = new BufferedImage(400, 400, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = originalImage.createGraphics();
        
        // Gradient background
        GradientPaint gradient = new GradientPaint(0, 0, Color.BLUE, 
                                                  400, 400, Color.GREEN);
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, 400, 400);
        
        // Draw some shapes
        g2d.setColor(Color.RED);
        g2d.fillOval(100, 100, 200, 200);
        
        g2d.setColor(Color.YELLOW);
        g2d.fillRect(150, 150, 100, 100);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 40));
        g2d.drawString("SAMPLE", 120, 250);
        
        g2d.dispose();
        
        augmentedImage = originalImage;
    }
    
    private void setupControls() {
        JPanel controlPanel = new JPanel(new GridLayout(5, 1));
        controlPanel.setBackground(Color.LIGHT_GRAY);
        
        // File operations
        JPanel filePanel = new JPanel(new FlowLayout());
        loadButton = new JButton("Load Image");
        loadButton.addActionListener(this);
        filePanel.add(loadButton);
        
        saveButton = new JButton("Save Augmented");
        saveButton.addActionListener(this);
        filePanel.add(saveButton);
        
        resetButton = new JButton("Reset");
        resetButton.addActionListener(this);
        filePanel.add(resetButton);
        
        // Augmentation type selection
        JPanel typePanel = new JPanel(new FlowLayout());
        typePanel.add(new JLabel("Augmentation:"));
        augmentationTypeBox = new JComboBox<>(new String[]{
            "Rotation", "Flip Horizontal", "Flip Vertical", "Brightness", 
            "Contrast", "Gaussian Noise", "Zoom", "Gaussian Blur", 
            "Shear", "Color Shift"
        });
        augmentationTypeBox.addActionListener(this);
        typePanel.add(augmentationTypeBox);
        
        // Parameter slider
        JPanel paramPanel = new JPanel(new FlowLayout());
        parameterLabel = new JLabel("Angle (degrees):");
        paramPanel.add(parameterLabel);
        parameterSlider = new JSlider(-180, 180, 0);
        parameterSlider.setPreferredSize(new Dimension(300, 50));
        parameterSlider.setMajorTickSpacing(45);
        parameterSlider.setPaintTicks(true);
        parameterSlider.setPaintLabels(true);
        paramPanel.add(parameterSlider);
        
        // Apply button
        JPanel buttonPanel = new JPanel(new FlowLayout());
        applyButton = new JButton("Apply Augmentation");
        applyButton.addActionListener(this);
        buttonPanel.add(applyButton);
        
        // Info label
        infoLabel = new JLabel("Load an image or use the default sample image");
        infoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        controlPanel.add(filePanel);
        controlPanel.add(typePanel);
        controlPanel.add(paramPanel);
        controlPanel.add(buttonPanel);
        controlPanel.add(infoLabel);
        
        add(controlPanel, BorderLayout.NORTH);
        updateParameterControls();
    }
    
    private void setupImagePanel() {
        imagePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                
                int panelWidth = getWidth();
                int panelHeight = getHeight();
                
                // Draw original image
                if (originalImage != null) {
                    int imgWidth = Math.min(originalImage.getWidth(), panelWidth / 2 - 20);
                    int imgHeight = Math.min(originalImage.getHeight(), panelHeight - 80);
                    
                    g2d.drawImage(originalImage, 10, 40, imgWidth, imgHeight, null);
                    g2d.setColor(Color.BLACK);
                    g2d.drawString("Original Image", 10, 30);
                    g2d.drawRect(9, 39, imgWidth + 1, imgHeight + 1);
                }
                
                // Draw augmented image
                if (augmentedImage != null) {
                    int imgWidth = Math.min(augmentedImage.getWidth(), panelWidth / 2 - 20);
                    int imgHeight = Math.min(augmentedImage.getHeight(), panelHeight - 80);
                    int xOffset = panelWidth / 2 + 10;
                    
                    g2d.drawImage(augmentedImage, xOffset, 40, imgWidth, imgHeight, null);
                    g2d.setColor(Color.BLACK);
                    g2d.drawString("Augmented Image", xOffset, 30);
                    g2d.drawRect(xOffset - 1, 39, imgWidth + 1, imgHeight + 1);
                }
            }
        };
        imagePanel.setBackground(Color.WHITE);
        add(imagePanel, BorderLayout.CENTER);
    }
    
    private void updateParameterControls() {
        String selected = (String) augmentationTypeBox.getSelectedItem();
        
        switch (selected) {
            case "Rotation":
                parameterLabel.setText("Angle (degrees):");
                parameterSlider.setMinimum(-180);
                parameterSlider.setMaximum(180);
                parameterSlider.setValue(0);
                parameterSlider.setMajorTickSpacing(45);
                break;
            case "Brightness":
                parameterLabel.setText("Brightness Factor:");
                parameterSlider.setMinimum(0);
                parameterSlider.setMaximum(200);
                parameterSlider.setValue(100);
                parameterSlider.setMajorTickSpacing(50);
                break;
            case "Contrast":
                parameterLabel.setText("Contrast Factor:");
                parameterSlider.setMinimum(0);
                parameterSlider.setMaximum(300);
                parameterSlider.setValue(100);
                parameterSlider.setMajorTickSpacing(50);
                break;
            case "Gaussian Noise":
                parameterLabel.setText("Noise Level:");
                parameterSlider.setMinimum(0);
                parameterSlider.setMaximum(50);
                parameterSlider.setValue(10);
                parameterSlider.setMajorTickSpacing(10);
                break;
            case "Zoom":
                parameterLabel.setText("Zoom Factor:");
                parameterSlider.setMinimum(100);
                parameterSlider.setMaximum(300);
                parameterSlider.setValue(150);
                parameterSlider.setMajorTickSpacing(50);
                break;
            case "Gaussian Blur":
                parameterLabel.setText("Blur Radius:");
                parameterSlider.setMinimum(3);
                parameterSlider.setMaximum(15);
                parameterSlider.setValue(5);
                parameterSlider.setMajorTickSpacing(3);
                break;
            case "Shear":
                parameterLabel.setText("Shear Amount:");
                parameterSlider.setMinimum(-100);
                parameterSlider.setMaximum(100);
                parameterSlider.setValue(0);
                parameterSlider.setMajorTickSpacing(25);
                break;
            case "Color Shift":
                parameterLabel.setText("Red Shift:");
                parameterSlider.setMinimum(-100);
                parameterSlider.setMaximum(100);
                parameterSlider.setValue(0);
                parameterSlider.setMajorTickSpacing(25);
                break;
            default:
                parameterLabel.setText("No parameters");
                break;
        }
        
        parameterSlider.setPaintLabels(true);
        parameterSlider.revalidate();
        parameterSlider.repaint();
    }
    
    private void applyAugmentation() {
        if (originalImage == null) {
            infoLabel.setText("Please load an image first!");
            return;
        }
        
        String selected = (String) augmentationTypeBox.getSelectedItem();
        int paramValue = parameterSlider.getValue();
        
        try {
            switch (selected) {
                case "Rotation":
                    augmentedImage = augmentor.rotate(originalImage, paramValue);
                    infoLabel.setText("Applied rotation: " + paramValue + " degrees");
                    break;
                case "Flip Horizontal":
                    augmentedImage = augmentor.flipHorizontal(originalImage);
                    infoLabel.setText("Applied horizontal flip");
                    break;
                case "Flip Vertical":
                    augmentedImage = augmentor.flipVertical(originalImage);
                    infoLabel.setText("Applied vertical flip");
                    break;
                case "Brightness":
                    augmentedImage = augmentor.adjustBrightness(originalImage, paramValue / 100.0f);
                    infoLabel.setText("Applied brightness adjustment: " + (paramValue / 100.0f));
                    break;
                case "Contrast":
                    augmentedImage = augmentor.adjustContrast(originalImage, paramValue / 100.0);
                    infoLabel.setText("Applied contrast adjustment: " + (paramValue / 100.0));
                    break;
                case "Gaussian Noise":
                    augmentedImage = augmentor.addGaussianNoise(originalImage, paramValue);
                    infoLabel.setText("Applied Gaussian noise: stdDev = " + paramValue);
                    break;
                case "Zoom":
                    augmentedImage = augmentor.zoom(originalImage, paramValue / 100.0);
                    infoLabel.setText("Applied zoom: " + (paramValue / 100.0) + "x");
                    break;
                case "Gaussian Blur":
                    augmentedImage = augmentor.gaussianBlur(originalImage, paramValue);
                    infoLabel.setText("Applied Gaussian blur: radius = " + paramValue);
                    break;
                case "Shear":
                    augmentedImage = augmentor.shear(originalImage, paramValue / 100.0, 0);
                    infoLabel.setText("Applied shear: " + (paramValue / 100.0));
                    break;
                case "Color Shift":
                    augmentedImage = augmentor.colorShift(originalImage, paramValue, 0, 0);
                    infoLabel.setText("Applied color shift: red = " + paramValue);
                    break;
            }
            
            imagePanel.repaint();
            
        } catch (Exception e) {
            infoLabel.setText("Error applying augmentation: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loadButton) {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(this);
            
            if (result == JFileChooser.APPROVE_OPTION) {
                try {
                    File file = fileChooser.getSelectedFile();
                    originalImage = ImageIO.read(file);
                    augmentedImage = originalImage;
                    imagePanel.repaint();
                    infoLabel.setText("Loaded: " + file.getName());
                } catch (Exception ex) {
                    infoLabel.setText("Error loading image: " + ex.getMessage());
                }
            }
            
        } else if (e.getSource() == saveButton) {
            if (augmentedImage == null) {
                infoLabel.setText("No augmented image to save!");
                return;
            }
            
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showSaveDialog(this);
            
            if (result == JFileChooser.APPROVE_OPTION) {
                try {
                    File file = fileChooser.getSelectedFile();
                    ImageIO.write(augmentedImage, "png", new File(file + ".png"));
                    infoLabel.setText("Saved: " + file.getName() + ".png");
                } catch (Exception ex) {
                    infoLabel.setText("Error saving image: " + ex.getMessage());
                }
            }
            
        } else if (e.getSource() == resetButton) {
            augmentedImage = originalImage;
            imagePanel.repaint();
            infoLabel.setText("Reset to original image");
            
        } else if (e.getSource() == applyButton) {
            applyAugmentation();
            
        } else if (e.getSource() == augmentationTypeBox) {
            updateParameterControls();
        }
    }
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("Image Augmentation for Deep Learning");
        ImageAugmentationPanel panel = new ImageAugmentationPanel();
        
        frame.add(panel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(true);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
