import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class ObjectRotation extends JPanel implements ActionListener {
    private Polygon originalObject;
    private Polygon rotatedObject;
    
    private JComboBox<String> rotationTypeBox;
    private JTextField angleField, pivotXField, pivotYField;
    private JButton applyButton, resetButton;
    
    private int pivotX = 300, pivotY = 250;
    
    public ObjectRotation() {
        setPreferredSize(new Dimension(800, 700));
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        
        initializeObject();
        setupControls();
    }
    
    private void initializeObject() {
        // Create a rectangle object
        int[] xPoints = {200, 300, 300, 200};
        int[] yPoints = {200, 200, 280, 280};
        originalObject = new Polygon(xPoints, yPoints, 4);
        rotatedObject = new Polygon(xPoints, yPoints, 4);
    }
    
    private void setupControls() {
        JPanel controlPanel = new JPanel(new GridLayout(4, 1));
        
        // Rotation type selection
        JPanel typePanel = new JPanel(new FlowLayout());
        typePanel.add(new JLabel("Rotation Type:"));
        rotationTypeBox = new JComboBox<>(new String[]{
            "About Origin (0,0)", "About Center of Object", "About Arbitrary Point"
        });
        rotationTypeBox.addActionListener(this);
        typePanel.add(rotationTypeBox);
        
        // Angle input
        JPanel anglePanel = new JPanel(new FlowLayout());
        anglePanel.add(new JLabel("Rotation Angle (degrees):"));
        angleField = new JTextField("45", 8);
        anglePanel.add(angleField);
        
        // Pivot point input
        JPanel pivotPanel = new JPanel(new FlowLayout());
        pivotPanel.add(new JLabel("Pivot Point - X:"));
        pivotXField = new JTextField(String.valueOf(pivotX), 5);
        pivotPanel.add(pivotXField);
        pivotPanel.add(new JLabel("Y:"));
        pivotYField = new JTextField(String.valueOf(pivotY), 5);
        pivotPanel.add(pivotYField);
        
        // Initially disable pivot input
        updatePivotFieldsState();
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        applyButton = new JButton("Apply Rotation");
        applyButton.addActionListener(this);
        buttonPanel.add(applyButton);
        
        resetButton = new JButton("Reset Object");
        resetButton.addActionListener(e -> resetObject());
        buttonPanel.add(resetButton);
        
        controlPanel.add(typePanel);
        controlPanel.add(anglePanel);
        controlPanel.add(pivotPanel);
        controlPanel.add(buttonPanel);
        
        add(controlPanel, BorderLayout.NORTH);
    }
    
    private void updatePivotFieldsState() {
        boolean enablePivotFields = rotationTypeBox.getSelectedIndex() == 2;
        pivotXField.setEnabled(enablePivotFields);
        pivotYField.setEnabled(enablePivotFields);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw coordinate system
        drawCoordinateSystem(g2d);
        
        // Draw original object
        g2d.setColor(Color.BLUE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawPolygon(originalObject);
        g2d.setColor(new Color(0, 0, 255, 50));
        g2d.fillPolygon(originalObject);
        
        // Draw rotated object
        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawPolygon(rotatedObject);
        g2d.setColor(new Color(255, 0, 0, 50));
        g2d.fillPolygon(rotatedObject);
        
        // Draw pivot point
        drawPivotPoint(g2d);
        
        // Draw legend and transformation info
        drawLegendAndInfo(g2d);
    }
    
    private void drawCoordinateSystem(Graphics2D g2d) {
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.setStroke(new BasicStroke(1));
        
        // Main axes
        g2d.drawLine(0, 350, getWidth(), 350); // X-axis
        g2d.drawLine(50, 0, 50, getHeight() - 100); // Y-axis
        
        // Grid lines
        for (int i = 100; i < getWidth(); i += 50) {
            g2d.drawLine(i, 340, i, 360);
            g2d.drawString(String.valueOf(i - 50), i - 10, 375);
        }
        for (int i = 300; i > 0; i -= 50) {
            g2d.drawLine(40, i, 60, i);
            g2d.drawString(String.valueOf(350 - i), 15, i + 5);
        }
        
        // Axis labels
        g2d.setColor(Color.BLACK);
        g2d.drawString("X", getWidth() - 20, 370);
        g2d.drawString("Y", 60, 20);
        g2d.drawString("(0,0)", 10, 370);
    }
    
    private void drawPivotPoint(Graphics2D g2d) {
        int rotationType = rotationTypeBox.getSelectedIndex();
        Point pivot = getPivotPoint();
        
        g2d.setColor(Color.GREEN);
        g2d.fillOval(pivot.x - 4, pivot.y - 4, 8, 8);
        g2d.setColor(Color.BLACK);
        g2d.drawOval(pivot.x - 4, pivot.y - 4, 8, 8);
        
        String label = "";
        switch (rotationType) {
            case 0:
                label = "Origin (0,0)";
                break;
            case 1:
                label = "Center";
                break;
            case 2:
                label = "Pivot (" + (pivot.x - 50) + "," + (350 - pivot.y) + ")";
                break;
        }
        g2d.drawString(label, pivot.x + 10, pivot.y - 5);
    }
    
    private Point getPivotPoint() {
        int rotationType = rotationTypeBox.getSelectedIndex();
        
        switch (rotationType) {
            case 0: // About origin
                return new Point(50, 350);
            case 1: // About center of object
                Rectangle bounds = originalObject.getBounds();
                return new Point(bounds.x + bounds.width / 2, bounds.y + bounds.height / 2);
            case 2: // About arbitrary point
                return new Point(pivotX, pivotY);
            default:
                return new Point(50, 350);
        }
    }
    
    private void drawLegendAndInfo(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        g2d.drawString("Legend:", 550, 600);
        
        // Color legend
        g2d.setColor(Color.BLUE);
        g2d.fillRect(550, 610, 15, 15);
        g2d.setColor(Color.BLACK);
        g2d.drawString("Original Object", 570, 622);
        
        g2d.setColor(Color.RED);
        g2d.fillRect(550, 630, 15, 15);
        g2d.setColor(Color.BLACK);
        g2d.drawString("Rotated Object", 570, 642);
        
        g2d.setColor(Color.GREEN);
        g2d.fillOval(550, 650, 8, 8);
        g2d.setColor(Color.BLACK);
        g2d.drawString("Pivot Point", 570, 662);
        
        // Transformation info
        try {
            double angle = Double.parseDouble(angleField.getText());
            g2d.drawString("Rotation Angle: " + angle + "°", 50, 620);
            g2d.drawString("Rotation Type: " + rotationTypeBox.getSelectedItem(), 50, 640);
        } catch (NumberFormatException e) {
            g2d.drawString("Invalid angle input", 50, 620);
        }
    }
    
    private void applyRotation() {
        try {
            double angle = Double.parseDouble(angleField.getText());
            double radian = Math.toRadians(angle);
            
            Point pivot = getPivotPoint();
            
            // Convert screen coordinates to mathematical coordinates
            double px = pivot.x - 50;
            double py = 350 - pivot.y;
            
            int[] xPoints = originalObject.xpoints.clone();
            int[] yPoints = originalObject.ypoints.clone();
            
            // Apply rotation transformation
            for (int i = 0; i < xPoints.length; i++) {
                // Convert to mathematical coordinates
                double x = xPoints[i] - 50;
                double y = 350 - yPoints[i];
                
                // Apply rotation about pivot point
                Point2D rotatedPoint = rotatePoint(x, y, px, py, radian);
                
                // Convert back to screen coordinates
                xPoints[i] = (int) (rotatedPoint.x + 50);
                yPoints[i] = (int) (350 - rotatedPoint.y);
            }
            
            rotatedObject = new Polygon(xPoints, yPoints, xPoints.length);
            repaint();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid angle! Please enter a valid number.");
        }
    }
    
    private Point2D rotatePoint(double x, double y, double px, double py, double angle) {
        // Translate to origin (relative to pivot)
        double translatedX = x - px;
        double translatedY = y - py;
        
        // Apply rotation matrix
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        
        double rotatedX = translatedX * cos - translatedY * sin;
        double rotatedY = translatedX * sin + translatedY * cos;
        
        // Translate back
        rotatedX += px;
        rotatedY += py;
        
        return new Point2D(rotatedX, rotatedY);
    }
    
    private void resetObject() {
        initializeObject();
        repaint();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == rotationTypeBox) {
            updatePivotFieldsState();
            repaint();
        } else if (e.getSource() == applyButton) {
            // Update pivot coordinates if arbitrary point is selected
            if (rotationTypeBox.getSelectedIndex() == 2) {
                try {
                    pivotX = Integer.parseInt(pivotXField.getText()) + 50;
                    pivotY = 350 - Integer.parseInt(pivotYField.getText());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid pivot coordinates!");
                    return;
                }
            }
            applyRotation();
        }
    }
    
    // Helper class for 2D points with double precision
    private static class Point2D {
        double x, y;
        
        Point2D(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("2D Object Rotation - About Origin and Arbitrary Point");
        ObjectRotation panel = new ObjectRotation();
        
        frame.add(panel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
