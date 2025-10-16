import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Transformations3D extends JPanel implements ActionListener {
    private Point3D[] triangleVertices;
    private Point3D[] rhombusVertices;
    private Point3D[] transformedTriangle;
    private Point3D[] transformedRhombus;
    
    private JComboBox<String> shapeBox, transformBox;
    private JTextField param1Field, param2Field, param3Field;
    private JLabel param1Label, param2Label, param3Label;
    
    private double[][] projectionMatrix = {
        {1, 0, 0},
        {0, 1, 0}
    };
    
    public Transformations3D() {
        setPreferredSize(new Dimension(900, 700));
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        
        initialize3DShapes();
        setupControls();
    }
    
    private void initialize3DShapes() {
        // 3D Equilateral Triangle vertices
        triangleVertices = new Point3D[3];
        triangleVertices[0] = new Point3D(300, 200, 0);
        triangleVertices[1] = new Point3D(350, 300, 50);
        triangleVertices[2] = new Point3D(250, 300, -30);
        
        // 3D Rhombus vertices
        rhombusVertices = new Point3D[4];
        rhombusVertices[0] = new Point3D(500, 150, 0);
        rhombusVertices[1] = new Point3D(550, 200, 40);
        rhombusVertices[2] = new Point3D(500, 250, 0);
        rhombusVertices[3] = new Point3D(450, 200, -40);
        
        // Initialize transformed shapes
        transformedTriangle = clonePoints(triangleVertices);
        transformedRhombus = clonePoints(rhombusVertices);
    }
    
    private Point3D[] clonePoints(Point3D[] original) {
        Point3D[] clone = new Point3D[original.length];
        for (int i = 0; i < original.length; i++) {
            clone[i] = new Point3D(original[i].x, original[i].y, original[i].z);
        }
        return clone;
    }
    
    private void setupControls() {
        JPanel controlPanel = new JPanel(new GridLayout(4, 1));
        
        // Shape selection
        JPanel shapePanel = new JPanel(new FlowLayout());
        shapePanel.add(new JLabel("Shape:"));
        shapeBox = new JComboBox<>(new String[]{"Triangle", "Rhombus", "Both"});
        shapeBox.addActionListener(this);
        shapePanel.add(shapeBox);
        
        // Transformation selection
        JPanel transformPanel = new JPanel(new FlowLayout());
        transformPanel.add(new JLabel("Transformation:"));
        transformBox = new JComboBox<>(new String[]{
            "Translation", "Scaling", "X-Rotation", "Y-Rotation", "Z-Rotation", "Shear-XY", "Shear-XZ"
        });
        transformBox.addActionListener(this);
        transformPanel.add(transformBox);
        
        // Parameter input
        JPanel paramPanel = new JPanel(new FlowLayout());
        param1Label = new JLabel("TX:");
        paramPanel.add(param1Label);
        param1Field = new JTextField("50", 5);
        paramPanel.add(param1Field);
        
        param2Label = new JLabel("TY:");
        paramPanel.add(param2Label);
        param2Field = new JTextField("30", 5);
        paramPanel.add(param2Field);
        
        param3Label = new JLabel("TZ:");
        paramPanel.add(param3Label);
        param3Field = new JTextField("20", 5);
        paramPanel.add(param3Field);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton applyButton = new JButton("Apply Transformation");
        applyButton.addActionListener(this);
        buttonPanel.add(applyButton);
        
        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(e -> resetShapes());
        buttonPanel.add(resetButton);
        
        controlPanel.add(shapePanel);
        controlPanel.add(transformPanel);
        controlPanel.add(paramPanel);
        controlPanel.add(buttonPanel);
        
        add(controlPanel, BorderLayout.NORTH);
        updateParameterLabels();
    }
    
    private void updateParameterLabels() {
        String selected = (String) transformBox.getSelectedItem();
        
        switch (selected) {
            case "Translation":
                param1Label.setText("TX:");
                param2Label.setText("TY:");
                param3Label.setText("TZ:");
                param1Field.setText("50");
                param2Field.setText("30");
                param3Field.setText("20");
                break;
            case "Scaling":
                param1Label.setText("SX:");
                param2Label.setText("SY:");
                param3Label.setText("SZ:");
                param1Field.setText("1.5");
                param2Field.setText("1.2");
                param3Field.setText("1.8");
                break;
            case "X-Rotation":
            case "Y-Rotation":
            case "Z-Rotation":
                param1Label.setText("Angle:");
                param2Label.setText("CX:");
                param3Label.setText("CY:");
                param1Field.setText("45");
                param2Field.setText("400");
                param3Field.setText("250");
                break;
            case "Shear-XY":
                param1Label.setText("Shxy:");
                param2Label.setText("Shyx:");
                param3Label.setText("");
                param1Field.setText("0.3");
                param2Field.setText("0.2");
                param3Field.setText("");
                break;
            case "Shear-XZ":
                param1Label.setText("Shxz:");
                param2Label.setText("Shzx:");
                param3Label.setText("");
                param1Field.setText("0.3");
                param2Field.setText("0.2");
                param3Field.setText("");
                break;
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw coordinate system
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawLine(0, 350, getWidth(), 350); // X-axis
        g2d.drawLine(450, 0, 450, getHeight()); // Y-axis
        
        // Draw original shapes
        g2d.setColor(Color.BLUE);
        g2d.setStroke(new BasicStroke(2));
        drawShape(g2d, triangleVertices, "Original Triangle");
        drawShape(g2d, rhombusVertices, "Original Rhombus");
        
        // Draw transformed shapes
        g2d.setColor(Color.RED);
        drawShape(g2d, transformedTriangle, "Transformed Triangle");
        drawShape(g2d, transformedRhombus, "Transformed Rhombus");
        
        // Draw legend and info
        drawLegendAndInfo(g2d);
    }
    
    private void drawShape(Graphics2D g2d, Point3D[] vertices, String label) {
        // Project 3D points to 2D
        Point[] projectedPoints = new Point[vertices.length];
        for (int i = 0; i < vertices.length; i++) {
            projectedPoints[i] = project3DTo2D(vertices[i]);
        }
        
        // Draw the shape
        for (int i = 0; i < projectedPoints.length; i++) {
            int next = (i + 1) % projectedPoints.length;
            g2d.drawLine(projectedPoints[i].x, projectedPoints[i].y,
                        projectedPoints[next].x, projectedPoints[next].y);
        }
        
        // Draw vertices
        for (Point p : projectedPoints) {
            g2d.fillOval(p.x - 2, p.y - 2, 4, 4);
        }
    }
    
    private Point project3DTo2D(Point3D p3d) {
        // Simple orthographic projection (ignore Z coordinate for display)
        // Can be enhanced with perspective projection
        return new Point((int) p3d.x, (int) p3d.y);
    }
    
    private void drawLegendAndInfo(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        g2d.drawString("Blue: Original Shapes", 20, 600);
        g2d.drawString("Red: Transformed Shapes", 20, 620);
        
        String transform = (String) transformBox.getSelectedItem();
        g2d.drawString("Current Transformation: " + transform, 20, 650);
    }
    
    private void applyTransformation() {
        String shape = (String) shapeBox.getSelectedItem();
        String transform = (String) transformBox.getSelectedItem();
        
        try {
            switch (shape) {
                case "Triangle":
                    transformedTriangle = apply3DTransform(triangleVertices, transform);
                    break;
                case "Rhombus":
                    transformedRhombus = apply3DTransform(rhombusVertices, transform);
                    break;
                case "Both":
                    transformedTriangle = apply3DTransform(triangleVertices, transform);
                    transformedRhombus = apply3DTransform(rhombusVertices, transform);
                    break;
            }
            repaint();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid input! Please enter valid numbers.");
        }
    }
    
    private Point3D[] apply3DTransform(Point3D[] original, String transform) {
        Point3D[] result = clonePoints(original);
        
        double param1 = Double.parseDouble(param1Field.getText());
        double param2 = Double.parseDouble(param2Field.getText());
        double param3 = param3Field.getText().isEmpty() ? 0 : Double.parseDouble(param3Field.getText());
        
        switch (transform) {
            case "Translation":
                for (Point3D p : result) {
                    p.x += param1;
                    p.y += param2;
                    p.z += param3;
                }
                break;
                
            case "Scaling":
                for (Point3D p : result) {
                    p.x *= param1;
                    p.y *= param2;
                    p.z *= param3;
                }
                break;
                
            case "X-Rotation":
                applyXRotation(result, Math.toRadians(param1));
                break;
                
            case "Y-Rotation":
                applyYRotation(result, Math.toRadians(param1));
                break;
                
            case "Z-Rotation":
                applyZRotation(result, Math.toRadians(param1));
                break;
                
            case "Shear-XY":
                for (Point3D p : result) {
                    double newX = p.x + param1 * p.y;
                    double newY = param2 * p.x + p.y;
                    p.x = newX;
                    p.y = newY;
                }
                break;
                
            case "Shear-XZ":
                for (Point3D p : result) {
                    double newX = p.x + param1 * p.z;
                    double newZ = param2 * p.x + p.z;
                    p.x = newX;
                    p.z = newZ;
                }
                break;
        }
        
        return result;
    }
    
    private void applyXRotation(Point3D[] points, double angle) {
        double cosA = Math.cos(angle);
        double sinA = Math.sin(angle);
        
        for (Point3D p : points) {
            double newY = p.y * cosA - p.z * sinA;
            double newZ = p.y * sinA + p.z * cosA;
            p.y = newY;
            p.z = newZ;
        }
    }
    
    private void applyYRotation(Point3D[] points, double angle) {
        double cosA = Math.cos(angle);
        double sinA = Math.sin(angle);
        
        for (Point3D p : points) {
            double newX = p.x * cosA + p.z * sinA;
            double newZ = -p.x * sinA + p.z * cosA;
            p.x = newX;
            p.z = newZ;
        }
    }
    
    private void applyZRotation(Point3D[] points, double angle) {
        double cosA = Math.cos(angle);
        double sinA = Math.sin(angle);
        
        for (Point3D p : points) {
            double newX = p.x * cosA - p.y * sinA;
            double newY = p.x * sinA + p.y * cosA;
            p.x = newX;
            p.y = newY;
        }
    }
    
    private void resetShapes() {
        initialize3DShapes();
        repaint();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == transformBox) {
            updateParameterLabels();
        } else {
            applyTransformation();
        }
    }
    
    // 3D Point class
    private static class Point3D {
        double x, y, z;
        
        Point3D(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("3D Transformations on Triangle and Rhombus");
        Transformations3D panel = new Transformations3D();
        
        frame.add(panel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
