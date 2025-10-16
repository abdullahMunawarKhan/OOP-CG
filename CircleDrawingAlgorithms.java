import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class CircleDrawingAlgorithms extends JPanel implements ActionListener {
    private int centerX = 300, centerY = 300, radius = 100;
    private int algorithm = 1; // 1=DDA, 2=Bresenham, 3=Midpoint
    private int style = 1; // 1=Solid, 2=Dotted, 3=Dashed
    
    private JComboBox<String> algorithmBox, styleBox;
    private JTextField radiusField;
    
    public CircleDrawingAlgorithms() {
        setPreferredSize(new Dimension(800, 700));
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        
        setupControls();
    }
    
    private void setupControls() {
        JPanel controlPanel = new JPanel(new FlowLayout());
        
        controlPanel.add(new JLabel("Algorithm:"));
        algorithmBox = new JComboBox<>(new String[]{"DDA Circle", "Bresenham Circle", "Midpoint Circle"});
        algorithmBox.addActionListener(this);
        controlPanel.add(algorithmBox);
        
        controlPanel.add(new JLabel("Style:"));
        styleBox = new JComboBox<>(new String[]{"Solid", "Dotted", "Dashed"});
        styleBox.addActionListener(this);
        controlPanel.add(styleBox);
        
        controlPanel.add(new JLabel("Radius:"));
        radiusField = new JTextField("100", 5);
        radiusField.addActionListener(this);
        controlPanel.add(radiusField);
        
        JButton drawButton = new JButton("Draw Circle");
        drawButton.addActionListener(this);
        controlPanel.add(drawButton);
        
        add(controlPanel, BorderLayout.NORTH);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        // Draw axes
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawLine(0, centerY, getWidth(), centerY);
        g2d.drawLine(centerX, 0, centerX, getHeight() - 50);
        
        // Draw circle based on selected algorithm
        g2d.setColor(Color.BLACK);
        switch (algorithm) {
            case 1:
                drawCircleDDA(g2d, centerX, centerY, radius, style);
                break;
            case 2:
                drawCircleBresenham(g2d, centerX, centerY, radius, style);
                break;
            case 3:
                drawCircleMidpoint(g2d, centerX, centerY, radius, style);
                break;
        }
        
        // Display algorithm info
        g2d.setColor(Color.BLUE);
        g2d.drawString("Algorithm: " + algorithmBox.getSelectedItem(), 10, getHeight() - 30);
        g2d.drawString("Style: " + styleBox.getSelectedItem(), 200, getHeight() - 30);
        g2d.drawString("Radius: " + radius, 350, getHeight() - 30);
    }
    
    // DDA Circle Drawing Algorithm
    private void drawCircleDDA(Graphics2D g2d, int xc, int yc, int r, int style) {
        double angleStep = 1.0; // 1 degree increment
        
        for (double angle = 0; angle < 360; angle += angleStep) {
            double radian = Math.toRadians(angle);
            int x = (int) (r * Math.cos(radian));
            int y = (int) (r * Math.sin(radian));
            
            if (shouldPlotPixel((int) angle, style)) {
                plotPixel(g2d, xc + x, yc + y);
            }
        }
    }
    
    // Bresenham's Circle Drawing Algorithm
    private void drawCircleBresenham(Graphics2D g2d, int xc, int yc, int r, int style) {
        int x = 0, y = r;
        int d = 3 - 2 * r;
        int pixelCount = 0;
        
        while (x <= y) {
            if (shouldPlotPixel(pixelCount, style)) {
                plotCirclePoints(g2d, xc, yc, x, y);
            }
            pixelCount++;
            
            if (d < 0) {
                d = d + 4 * x + 6;
            } else {
                d = d + 4 * (x - y) + 10;
                y--;
            }
            x++;
        }
    }
    
    // Midpoint Circle Drawing Algorithm
    private void drawCircleMidpoint(Graphics2D g2d, int xc, int yc, int r, int style) {
        int x = 0, y = r;
        int p = 1 - r;
        int pixelCount = 0;
        
        while (x <= y) {
            if (shouldPlotPixel(pixelCount, style)) {
                plotCirclePoints(g2d, xc, yc, x, y);
            }
            pixelCount++;
            
            if (p < 0) {
                p = p + 2 * x + 3;
            } else {
                p = p + 2 * (x - y) + 5;
                y--;
            }
            x++;
        }
    }
    
    private void plotCirclePoints(Graphics2D g2d, int xc, int yc, int x, int y) {
        // Plot 8 symmetrical points
        plotPixel(g2d, xc + x, yc + y);
        plotPixel(g2d, xc - x, yc + y);
        plotPixel(g2d, xc + x, yc - y);
        plotPixel(g2d, xc - x, yc - y);
        plotPixel(g2d, xc + y, yc + x);
        plotPixel(g2d, xc - y, yc + x);
        plotPixel(g2d, xc + y, yc - x);
        plotPixel(g2d, xc - y, yc - x);
    }
    
    private boolean shouldPlotPixel(int index, int style) {
        switch (style) {
            case 1: // Solid
                return true;
            case 2: // Dotted
                return index % 3 == 0;
            case 3: // Dashed
                return (index % 8) < 5;
            default:
                return true;
        }
    }
    
    private void plotPixel(Graphics2D g2d, int x, int y) {
        g2d.fillRect(x, y, 2, 2);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        algorithm = algorithmBox.getSelectedIndex() + 1;
        style = styleBox.getSelectedIndex() + 1;
        
        try {
            radius = Integer.parseInt(radiusField.getText());
            if (radius <= 0 || radius > 250) {
                radius = 100;
                radiusField.setText("100");
                JOptionPane.showMessageDialog(this, "Radius should be between 1 and 250");
            }
        } catch (NumberFormatException ex) {
            radius = 100;
            radiusField.setText("100");
            JOptionPane.showMessageDialog(this, "Invalid radius value");
        }
        
        repaint();
    }
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("Circle Drawing Algorithms");
        CircleDrawingAlgorithms panel = new CircleDrawingAlgorithms();
        
        frame.add(panel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
