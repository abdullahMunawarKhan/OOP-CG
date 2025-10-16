import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LineDrawingPattern extends JPanel {
    private Graphics2D g2d;
    
    public LineDrawingPattern() {
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.WHITE);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g2d = (Graphics2D) g;
        
        // Draw outer rectangle using DDA with dotted and thick style
        drawRectangleDDA(100, 100, 400, 300, true, true); // Dotted and thick
        
        // Calculate midpoints for diamond
        int[] midPoints = {250, 100, 500, 200, 250, 400, 100, 200}; // x1,y1, x2,y2, x3,y3, x4,y4
        
        // Draw diamond using Bresenham with dashed and solid style
        drawDiamondBresenham(midPoints, true); // Dashed
        
        // Draw inner rectangle connecting diamond midpoints
        int[] innerRect = {200, 150, 350, 150, 350, 250, 200, 250};
        drawRectangleDDA(200, 150, 350, 250, false, false); // Normal style
    }
    
    // DDA Line Drawing Algorithm
    private void drawLineDDA(int x1, int y1, int x2, int y2, boolean dotted, boolean thick) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        
        float xInc = (float) dx / steps;
        float yInc = (float) dy / steps;
        
        float x = x1;
        float y = y1;
        
        for (int i = 0; i <= steps; i++) {
            if (dotted) {
                // Dotted style - plot every 3rd pixel
                if (i % 3 == 0) {
                    plotPixel(Math.round(x), Math.round(y), thick);
                }
            } else {
                plotPixel(Math.round(x), Math.round(y), thick);
            }
            x += xInc;
            y += yInc;
        }
    }
    
    // Bresenham's Line Drawing Algorithm
    private void drawLineBresenham(int x1, int y1, int x2, int y2, boolean dashed) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int sx = (x1 < x2) ? 1 : -1;
        int sy = (y1 < y2) ? 1 : -1;
        int err = dx - dy;
        
        int x = x1, y = y1;
        int dashCounter = 0;
        
        while (true) {
            if (dashed) {
                // Dashed style - draw 5 pixels, skip 3
                if ((dashCounter % 8) < 5) {
                    plotPixel(x, y, false);
                }
                dashCounter++;
            } else {
                plotPixel(x, y, false);
            }
            
            if (x == x2 && y == y2) break;
            
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x += sx;
            }
            if (e2 < dx) {
                err += dx;
                y += sy;
            }
        }
    }
    
    private void drawRectangleDDA(int x1, int y1, int x2, int y2, boolean dotted, boolean thick) {
        // Draw four sides of rectangle
        drawLineDDA(x1, y1, x2, y1, dotted, thick); // Top
        drawLineDDA(x2, y1, x2, y2, dotted, thick); // Right
        drawLineDDA(x2, y2, x1, y2, dotted, thick); // Bottom
        drawLineDDA(x1, y2, x1, y1, dotted, thick); // Left
    }
    
    private void drawDiamondBresenham(int[] points, boolean dashed) {
        // Draw four sides of diamond
        for (int i = 0; i < 6; i += 2) {
            int nextIndex = (i + 2) % 8;
            drawLineBresenham(points[i], points[i + 1], 
                            points[nextIndex], points[nextIndex + 1], dashed);
        }
        // Close the diamond
        drawLineBresenham(points[6], points[7], points[0], points[1], dashed);
    }
    
    private void plotPixel(int x, int y, boolean thick) {
        g2d.setColor(Color.BLACK);
        if (thick) {
            // Thick line - draw 3x3 square
            g2d.fillRect(x - 1, y - 1, 3, 3);
        } else {
            g2d.fillRect(x, y, 1, 1);
        }
    }
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("Pattern Drawing - DDA & Bresenham");
        LineDrawingPattern panel = new LineDrawingPattern();
        
        frame.add(panel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
