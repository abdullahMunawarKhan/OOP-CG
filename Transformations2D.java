import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Transformations2D extends JPanel implements ActionListener {
    private Polygon originalShape;
    private Polygon transformedShape;
    
    private JComboBox<String> transformationType;
    private JTextField param1Field, param2Field, param3Field;
    private JLabel param1Label, param2Label, param3Label;
    
    public Transformations2D() {
        setPreferredSize(new Dimension(800, 700));
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        
        initializeShapes();
        setupControls();
    }
    
    private void initializeShapes() {
        // Create a simple triangle
        int[] xPoints = {300, 350, 250};
        int[] yPoints = {200, 300, 300};
        originalShape = new Polygon(xPoints, yPoints, 3);
        transformedShape = new Polygon(xPoints, yPoints, 3);
    }
    
    private void setupControls() {
        JPanel controlPanel = new JPanel(new GridLayout(3, 1));
        
        // Transformation type selection
        JPanel typePanel = new JPanel(new FlowLayout());
        typePanel.add(new JLabel("Transformation:"));
        transformationType = new JComboBox<>(new String[]{
            "Translation", "Scaling", "Rotation", "X-Shear", "Y-Shear"
        });
        transformationType.addActionListener(this);
        typePanel.add(transformationType);
        
        // Parameter input panel
        JPanel paramPanel = new JPanel(new FlowLayout());
        param1Label = new JLabel("TX:");
        paramPanel.add(param1Label);
        param1Field = new JTextField("50", 5);
        paramPanel.add(param1Field);
        
        param2Label = new JLabel("TY:");
        paramPanel.add(param2Label);
        param2Field = new JTextField("50", 5);
        paramPanel.add(param2Field);
        
        param3Label = new JLabel("");
        paramPanel.add(param3Label);
        param3Field = new JTextField("", 5);
        param3Field.setVisible(false);
        paramPanel.add(param3Field);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton applyButton = new JButton("Apply Transformation");
        applyButton.addActionListener(this);
        buttonPanel.add(applyButton);
        
        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(e -> resetShape());
        buttonPanel.add(resetButton);
        
        controlPanel.add(typePanel);
        controlPanel.add(paramPanel);
        controlPanel.add(buttonPanel);
        
        add(controlPanel, BorderLayout.NORTH);
        updateParameterLabels();
    }
    
    private void updateParameterLabels() {
        String selected = (String) transformationType.getSelectedItem();
        param3Field.setVisible(false);
        param3Label.setVisible(false);
        
        switch (selected) {
            case "Translation":
                param1Label.setText("TX:");
                param2Label.setText("TY:");
                param1Field.setText("50");
                param2Field.setText("50");
                break;
            case "Scaling":
                param1Label.setText("SX:");
                param2Label.setText("SY:");
                param1Field.setText("1.5");
                param2Field.setText("1.5");
                break;
            case "Rotation":
                param1Label.setText("Angle:");
                param2Label.setText("CX:");
                param3Label.setText("CY:");
                param1Field.setText("45");
                param2Field.setText("300");
                param3Field.setText("250");
                param3Field.setVisible(true);
                param3Label.setVisible(true);
                break;
            case "X-Shear":
                param1Label.setText("Shx:");
                param2Label.setText("");
                param1Field.setText("0.5");
                param2Field.setText("");
                param2Field.setVisible(false);
                param2Label.setVisible(false);
                break;
            case "Y-Shear":
                param1Label.setText("Shy:");
                param2Label.setText("");
                param1Field.setText("0.5");
                param2Field.setText("");
                param2Field.setVisible(false);
                param2Label.setVisible(false);
                break;
        }
        
        if (!param2Label.getText().isEmpty()) {
            param2Field.setVisible(true);
            param2Label.setVisible(true);
        }
        
        revalidate();
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw coordinate axes
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawLine(0, 350, getWidth(), 350);
        g2d.drawLine(400, 0, 400, getHeight());
        
        // Draw original shape
        g2d.setColor(Color.BLUE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawPolygon(originalShape);
        g2d.setColor(new Color(0, 0, 255, 50));
        g2d.fillPolygon(originalShape);
        
        // Draw transformed shape
        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawPolygon(transformedShape);
        g2d.setColor(new Color(255, 0, 0, 50));
        g2d.fillPolygon(transformedShape);
        
        // Draw legend
        g2d.setColor(Color.BLACK);
        g2d.drawString("Blue: Original Shape", 20, 620);
        g2d.drawString("Red: Transformed Shape", 20, 640);
        
        // Draw transformation matrix (simplified display)
        displayTransformationInfo(g2d);
    }
    
    private void displayTransformationInfo(Graphics2D g2d) {
        String selected = (String) transformationType.getSelectedItem();
        g2d.setColor(Color.BLACK);
        g2d.drawString("Transformation: " + selected, 400, 620);
        
        try {
            switch (selected) {
                case "Translation":
                    double tx = Double.parseDouble(param1Field.getText());
                    double ty = Double.parseDouble(param2Field.getText());
                    g2d.drawString(String.format("TX = %.1f, TY = %.1f", tx, ty), 400, 640);
                    break;
                case "Scaling":
                    double sx = Double.parseDouble(param1Field.getText());
                    double sy = Double.parseDouble(param2Field.getText());
                    g2d.drawString(String.format("SX = %.2f, SY = %.2f", sx, sy), 400, 640);
                    break;
                case "Rotation":
                    double angle = Double.parseDouble(param1Field.getText());
                    g2d.drawString(String.format("Angle = %.1f°", angle), 400, 640);
                    break;
            }
        } catch (NumberFormatException e) {
            g2d.drawString("Invalid parameters", 400, 640);
        }
    }
    
    private void applyTransformation() {
        String selected = (String) transformationType.getSelectedItem();
        
        try {
            int[] xPoints = originalShape.xpoints.clone();
            int[] yPoints = originalShape.ypoints.clone();
            
            switch (selected) {
                case "Translation":
                    double tx = Double.parseDouble(param1Field.getText());
                    double ty = Double.parseDouble(param2Field.getText());
                    applyTranslation(xPoints, yPoints, tx, ty);
                    break;
                case "Scaling":
                    double sx = Double.parseDouble(param1Field.getText());
                    double sy = Double.parseDouble(param2Field.getText());
                    applyScaling(xPoints, yPoints, sx, sy);
                    break;
                case "Rotation":
                    double angle = Double.parseDouble(param1Field.getText());
                    double cx = Double.parseDouble(param2Field.getText());
                    double cy = Double.parseDouble(param3Field.getText());
                    applyRotation(xPoints, yPoints, angle, cx, cy);
                    break;
                case "X-Shear":
                    double shx = Double.parseDouble(param1Field.getText());
                    applyXShear(xPoints, yPoints, shx);
                    break;
                case "Y-Shear":
                    double shy = Double.parseDouble(param1Field.getText());
                    applyYShear(xPoints, yPoints, shy);
                    break;
            }
            
            transformedShape = new Polygon(xPoints, yPoints, xPoints.length);
            repaint();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid input! Please enter valid numbers.");
        }
    }
    
    private void applyTranslation(int[] xPoints, int[] yPoints, double tx, double ty) {
        for (int i = 0; i < xPoints.length; i++) {
            xPoints[i] += tx;
            yPoints[i] += ty;
        }
    }
    
    private void applyScaling(int[] xPoints, int[] yPoints, double sx, double sy) {
        for (int i = 0; i < xPoints.length; i++) {
            xPoints[i] = (int) (xPoints[i] * sx);
            yPoints[i] = (int) (yPoints[i] * sy);
        }
    }
    
    private void applyRotation(int[] xPoints, int[] yPoints, double angle, double cx, double cy) {
        double radian = Math.toRadians(angle);
        double cosTheta = Math.cos(radian);
        double sinTheta = Math.sin(radian);
        
        for (int i = 0; i < xPoints.length; i++) {
            // Translate to origin
            double x = xPoints[i] - cx;
            double y = yPoints[i] - cy;
            
            // Rotate
            double newX = x * cosTheta - y * sinTheta;
            double newY = x * sinTheta + y * cosTheta;
            
            // Translate back
            xPoints[i] = (int) (newX + cx);
            yPoints[i] = (int) (newY + cy);
        }
    }
    
    private void applyXShear(int[] xPoints, int[] yPoints, double shx) {
        for (int i = 0; i < xPoints.length; i++) {
            xPoints[i] += (int) (shx * yPoints[i]);
        }
    }
    
    private void applyYShear(int[] xPoints, int[] yPoints, double shy) {
        for (int i = 0; i < xPoints.length; i++) {
            yPoints[i] += (int) (shy * xPoints[i]);
        }
    }
    
    private void resetShape() {
        int[] xPoints = {300, 350, 250};
        int[] yPoints = {200, 300, 300};
        originalShape = new Polygon(xPoints, yPoints, 3);
        transformedShape = new Polygon(xPoints, yPoints, 3);
        repaint();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == transformationType) {
            updateParameterLabels();
        } else {
            applyTransformation();
        }
    }
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("2D Transformations");
        Transformations2D panel = new Transformations2D();
        
        frame.add(panel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
