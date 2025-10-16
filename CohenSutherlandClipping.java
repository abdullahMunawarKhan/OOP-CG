import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class CohenSutherlandClipping extends JPanel implements ActionListener {
    private static final int INSIDE = 0; // 0000
    private static final int LEFT = 1;   // 0001
    private static final int RIGHT = 2;  // 0010
    private static final int BOTTOM = 4; // 0100
    private static final int TOP = 8;    // 1000
    
    private int xmin = 150, ymin = 100, xmax = 450, ymax = 350;
    private int x1 = 50, y1 = 50, x2 = 500, y2 = 400;
    
    private JTextField x1Field, y1Field, x2Field, y2Field;
    private JTextField xminField, yminField, xmaxField, ymaxField;
    
    public CohenSutherlandClipping() {
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        
        setupControls();
    }
    
    private void setupControls() {
        JPanel controlPanel = new JPanel(new GridLayout(3, 1));
        
        // Line coordinates panel
        JPanel linePanel = new JPanel(new FlowLayout());
        linePanel.add(new JLabel("Line: P1("));
        x1Field = new JTextField(String.valueOf(x1), 4);
        linePanel.add(x1Field);
        linePanel.add(new JLabel(","));
        y1Field = new JTextField(String.valueOf(y1), 4);
        linePanel.add(y1Field);
        linePanel.add(new JLabel(") P2("));
        x2Field = new JTextField(String.valueOf(x2), 4);
        linePanel.add(x2Field);
        linePanel.add(new JLabel(","));
        y2Field = new JTextField(String.valueOf(y2), 4);
        linePanel.add(y2Field);
        linePanel.add(new JLabel(")"));
        
        // Window coordinates panel
        JPanel windowPanel = new JPanel(new FlowLayout());
        windowPanel.add(new JLabel("Window: ("));
        xminField = new JTextField(String.valueOf(xmin), 4);
        windowPanel.add(xminField);
        windowPanel.add(new JLabel(","));
        yminField = new JTextField(String.valueOf(ymin), 4);
        windowPanel.add(yminField);
        windowPanel.add(new JLabel(") to ("));
        xmaxField = new JTextField(String.valueOf(xmax), 4);
        windowPanel.add(xmaxField);
        windowPanel.add(new JLabel(","));
        ymaxField = new JTextField(String.valueOf(ymax), 4);
        windowPanel.add(ymaxField);
        windowPanel.add(new JLabel(")"));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton clipButton = new JButton("Clip Line");
        clipButton.addActionListener(this);
        buttonPanel.add(clipButton);
        
        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(e -> resetValues());
        buttonPanel.add(resetButton);
        
        controlPanel.add(linePanel);
        controlPanel.add(windowPanel);
        controlPanel.add(buttonPanel);
        
        add(controlPanel, BorderLayout.NORTH);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw clipping window
        g2d.setColor(Color.BLUE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(xmin, ymin, xmax - xmin, ymax - ymin);
        g2d.drawString("Clipping Window", xmin + 10, ymin + 20);
        
        // Draw original line
        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{5}, 0));
        g2d.drawLine(x1, y1, x2, y2);
        g2d.drawString("Original Line", x1 + 10, y1 - 10);
        
        // Draw clipped line
        int[] clippedLine = cohenSutherlandClip(x1, y1, x2, y2, xmin, ymin, xmax, ymax);
        if (clippedLine != null) {
            g2d.setColor(Color.GREEN);
            g2d.setStroke(new BasicStroke(3));
            g2d.drawLine(clippedLine[0], clippedLine[1], clippedLine[2], clippedLine[3]);
            g2d.drawString("Clipped Line", clippedLine[0] + 10, clippedLine[1] - 10);
        } else {
            g2d.setColor(Color.BLACK);
            g2d.drawString("Line completely outside - Rejected", 50, 500);
        }
        
        // Draw region codes
        drawRegionCodes(g2d);
    }
    
    private void drawRegionCodes(Graphics2D g2d) {
        g2d.setColor(Color.GRAY);
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        
        // Draw region code grid
        String[][] regions = {
            {"1001", "1000", "1010"},
            {"0001", "0000", "0010"},
            {"0101", "0100", "0110"}
        };
        
        int regionWidth = (xmax - xmin) / 3;
        int regionHeight = (ymax - ymin) / 3;
        
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int rx = xmin - regionWidth + j * regionWidth;
                int ry = ymin - regionHeight + i * regionHeight;
                g2d.drawString(regions[i][j], rx + 10, ry + 20);
            }
        }
        
        // Show region codes for endpoints
        g2d.setColor(Color.BLACK);
        int code1 = computeRegionCode(x1, y1, xmin, ymin, xmax, ymax);
        int code2 = computeRegionCode(x2, y2, xmin, ymin, xmax, ymax);
        g2d.drawString("P1 Region Code: " + String.format("%04d", Integer.parseInt(Integer.toBinaryString(code1))), 50, 520);
        g2d.drawString("P2 Region Code: " + String.format("%04d", Integer.parseInt(Integer.toBinaryString(code2))), 50, 540);
    }
    
    // Cohen-Sutherland Line Clipping Algorithm
    private int[] cohenSutherlandClip(int x1, int y1, int x2, int y2, int xmin, int ymin, int xmax, int ymax) {
        int code1 = computeRegionCode(x1, y1, xmin, ymin, xmax, ymax);
        int code2 = computeRegionCode(x2, y2, xmin, ymin, xmax, ymax);
        
        boolean accept = false;
        
        while (true) {
            if ((code1 | code2) == 0) {
                // Trivial acceptance
                accept = true;
                break;
            } else if ((code1 & code2) != 0) {
                // Trivial rejection
                break;
            } else {
                // Calculate line intersection with clipping boundary
                int x = 0, y = 0;
                int codeOut = (code1 != 0) ? code1 : code2;
                
                if ((codeOut & TOP) != 0) {
                    // Point is above the clip rectangle
                    x = x1 + (x2 - x1) * (ymax - y1) / (y2 - y1);
                    y = ymax;
                } else if ((codeOut & BOTTOM) != 0) {
                    // Point is below the clip rectangle
                    x = x1 + (x2 - x1) * (ymin - y1) / (y2 - y1);
                    y = ymin;
                } else if ((codeOut & RIGHT) != 0) {
                    // Point is to the right of clip rectangle
                    y = y1 + (y2 - y1) * (xmax - x1) / (x2 - x1);
                    x = xmax;
                } else if ((codeOut & LEFT) != 0) {
                    // Point is to the left of clip rectangle
                    y = y1 + (y2 - y1) * (xmin - x1) / (x2 - x1);
                    x = xmin;
                }
                
                // Replace point outside clipping rectangle with intersection point
                if (codeOut == code1) {
                    x1 = x;
                    y1 = y;
                    code1 = computeRegionCode(x1, y1, xmin, ymin, xmax, ymax);
                } else {
                    x2 = x;
                    y2 = y;
                    code2 = computeRegionCode(x2, y2, xmin, ymin, xmax, ymax);
                }
            }
        }
        
        if (accept) {
            return new int[]{x1, y1, x2, y2};
        } else {
            return null;
        }
    }
    
    // Compute region code for a point
    private int computeRegionCode(int x, int y, int xmin, int ymin, int xmax, int ymax) {
        int code = INSIDE;
        
        if (x < xmin) code |= LEFT;
        else if (x > xmax) code |= RIGHT;
        
        if (y < ymin) code |= BOTTOM;
        else if (y > ymax) code |= TOP;
        
        return code;
    }
    
    private void resetValues() {
        x1 = 50; y1 = 50; x2 = 500; y2 = 400;
        xmin = 150; ymin = 100; xmax = 450; ymax = 350;
        
        x1Field.setText(String.valueOf(x1));
        y1Field.setText(String.valueOf(y1));
        x2Field.setText(String.valueOf(x2));
        y2Field.setText(String.valueOf(y2));
        xminField.setText(String.valueOf(xmin));
        yminField.setText(String.valueOf(ymin));
        xmaxField.setText(String.valueOf(xmax));
        ymaxField.setText(String.valueOf(ymax));
        
        repaint();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            x1 = Integer.parseInt(x1Field.getText());
            y1 = Integer.parseInt(y1Field.getText());
            x2 = Integer.parseInt(x2Field.getText());
            y2 = Integer.parseInt(y2Field.getText());
            xmin = Integer.parseInt(xminField.getText());
            ymin = Integer.parseInt(yminField.getText());
            xmax = Integer.parseInt(xmaxField.getText());
            ymax = Integer.parseInt(ymaxField.getText());
            
            repaint();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid input! Please enter valid integers.");
        }
    }
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("Cohen-Sutherland Line Clipping Algorithm");
        CohenSutherlandClipping panel = new CohenSutherlandClipping();
        
        frame.add(panel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
