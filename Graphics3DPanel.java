import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

// 3D Point class
class Point3D {
    double x, y, z, w; // Homogeneous coordinates
    
    public Point3D(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = 1.0;
    }
    
    public Point3D(double x, double y, double z, double w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }
    
    // Convert from homogeneous to cartesian
    public void normalize() {
        if (w != 0 && w != 1.0) {
            x /= w;
            y /= w;
            z /= w;
            w = 1.0;
        }
    }
    
    public Point3D clone() {
        return new Point3D(x, y, z, w);
    }
}

// 4x4 Matrix for transformations
class Matrix4x4 {
    double[][] m = new double[4][4];
    
    public Matrix4x4() {
        identity();
    }
    
    public void identity() {
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                m[i][j] = (i == j) ? 1.0 : 0.0;
            }
        }
    }
    
    public static Point3D multiply(Matrix4x4 mat, Point3D point) {
        Point3D result = new Point3D(0, 0, 0, 0);
        
        result.x = mat.m[0][0] * point.x + mat.m[0][1] * point.y + 
                   mat.m[0][2] * point.z + mat.m[0][3] * point.w;
        result.y = mat.m[1][0] * point.x + mat.m[1][1] * point.y + 
                   mat.m[1][2] * point.z + mat.m[1][3] * point.w;
        result.z = mat.m[2][0] * point.x + mat.m[2][1] * point.y + 
                   mat.m[2][2] * point.z + mat.m[2][3] * point.w;
        result.w = mat.m[3][0] * point.x + mat.m[3][1] * point.y + 
                   mat.m[3][2] * point.z + mat.m[3][3] * point.w;
        
        return result;
    }
    
    public static Matrix4x4 multiply(Matrix4x4 a, Matrix4x4 b) {
        Matrix4x4 result = new Matrix4x4();
        
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result.m[i][j] = 0;
                for (int k = 0; k < 4; k++) {
                    result.m[i][j] += a.m[i][k] * b.m[k][j];
                }
            }
        }
        
        return result;
    }
    
    // Translation matrix
    public static Matrix4x4 translation(double tx, double ty, double tz) {
        Matrix4x4 mat = new Matrix4x4();
        mat.m[0][3] = tx;
        mat.m[1][3] = ty;
        mat.m[2][3] = tz;
        return mat;
    }
    
    // Scaling matrix
    public static Matrix4x4 scaling(double sx, double sy, double sz) {
        Matrix4x4 mat = new Matrix4x4();
        mat.m[0][0] = sx;
        mat.m[1][1] = sy;
        mat.m[2][2] = sz;
        return mat;
    }
    
    // Rotation about X-axis
    public static Matrix4x4 rotationX(double angle) {
        Matrix4x4 mat = new Matrix4x4();
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        
        mat.m[1][1] = cos;
        mat.m[1][2] = -sin;
        mat.m[2][1] = sin;
        mat.m[2][2] = cos;
        
        return mat;
    }
    
    // Rotation about Y-axis
    public static Matrix4x4 rotationY(double angle) {
        Matrix4x4 mat = new Matrix4x4();
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        
        mat.m[0][0] = cos;
        mat.m[0][2] = sin;
        mat.m[2][0] = -sin;
        mat.m[2][2] = cos;
        
        return mat;
    }
    
    // Rotation about Z-axis
    public static Matrix4x4 rotationZ(double angle) {
        Matrix4x4 mat = new Matrix4x4();
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        
        mat.m[0][0] = cos;
        mat.m[0][1] = -sin;
        mat.m[1][0] = sin;
        mat.m[1][1] = cos;
        
        return mat;
    }
    
    // Perspective projection matrix
    public static Matrix4x4 perspectiveProjection(double fov, double aspect, 
                                                  double near, double far) {
        Matrix4x4 mat = new Matrix4x4();
        double tanHalfFOV = Math.tan(fov / 2.0);
        
        mat.m[0][0] = 1.0 / (aspect * tanHalfFOV);
        mat.m[1][1] = 1.0 / tanHalfFOV;
        mat.m[2][2] = -(far + near) / (far - near);
        mat.m[2][3] = -(2.0 * far * near) / (far - near);
        mat.m[3][2] = -1.0;
        mat.m[3][3] = 0.0;
        
        return mat;
    }
}

// Triangle (polygon) class
class Triangle {
    Point3D[] vertices = new Point3D[3];
    Color color;
    
    public Triangle(Point3D v1, Point3D v2, Point3D v3, Color color) {
        vertices[0] = v1;
        vertices[1] = v2;
        vertices[2] = v3;
        this.color = color;
    }
    
    // Calculate normal vector for backface culling
    public Point3D getNormal() {
        // Edge vectors
        double ux = vertices[1].x - vertices[0].x;
        double uy = vertices[1].y - vertices[0].y;
        double uz = vertices[1].z - vertices[0].z;
        
        double vx = vertices[2].x - vertices[0].x;
        double vy = vertices[2].y - vertices[0].y;
        double vz = vertices[2].z - vertices[0].z;
        
        // Cross product
        double nx = uy * vz - uz * vy;
        double ny = uz * vx - ux * vz;
        double nz = ux * vy - uy * vx;
        
        // Normalize
        double length = Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (length > 0) {
            nx /= length;
            ny /= length;
            nz /= length;
        }
        
        return new Point3D(nx, ny, nz);
    }
    
    // Calculate average Z for depth sorting
    public double getAverageZ() {
        return (vertices[0].z + vertices[1].z + vertices[2].z) / 3.0;
    }
}

// 3D Mesh (collection of triangles)
class Mesh3D {
    List<Triangle> triangles;
    String name;
    
    public Mesh3D(String name) {
        this.name = name;
        this.triangles = new ArrayList<>();
    }
    
    public void addTriangle(Triangle triangle) {
        triangles.add(triangle);
    }
    
    // Create a cube mesh
    public static Mesh3D createCube(double size, Color color) {
        Mesh3D cube = new Mesh3D("Cube");
        double s = size / 2;
        
        // Define 8 vertices of cube
        Point3D[] v = new Point3D[8];
        v[0] = new Point3D(-s, -s, -s);
        v[1] = new Point3D(s, -s, -s);
        v[2] = new Point3D(s, s, -s);
        v[3] = new Point3D(-s, s, -s);
        v[4] = new Point3D(-s, -s, s);
        v[5] = new Point3D(s, -s, s);
        v[6] = new Point3D(s, s, s);
        v[7] = new Point3D(-s, s, s);
        
        // Define 12 triangles (2 per face)
        // Front face
        cube.addTriangle(new Triangle(v[4], v[5], v[6], color));
        cube.addTriangle(new Triangle(v[4], v[6], v[7], color));
        
        // Back face
        cube.addTriangle(new Triangle(v[1], v[0], v[3], color));
        cube.addTriangle(new Triangle(v[1], v[3], v[2], color));
        
        // Top face
        cube.addTriangle(new Triangle(v[3], v[7], v[6], color));
        cube.addTriangle(new Triangle(v[3], v[6], v[2], color));
        
        // Bottom face
        cube.addTriangle(new Triangle(v[0], v[1], v[5], color));
        cube.addTriangle(new Triangle(v[0], v[5], v[4], color));
        
        // Right face
        cube.addTriangle(new Triangle(v[1], v[2], v[6], color));
        cube.addTriangle(new Triangle(v[1], v[6], v[5], color));
        
        // Left face
        cube.addTriangle(new Triangle(v[0], v[4], v[7], color));
        cube.addTriangle(new Triangle(v[0], v[7], v[3], color));
        
        return cube;
    }
    
    // Create a pyramid mesh
    public static Mesh3D createPyramid(double size, Color color) {
        Mesh3D pyramid = new Mesh3D("Pyramid");
        double s = size / 2;
        
        Point3D apex = new Point3D(0, s * 1.5, 0);
        Point3D base1 = new Point3D(-s, -s, -s);
        Point3D base2 = new Point3D(s, -s, -s);
        Point3D base3 = new Point3D(s, -s, s);
        Point3D base4 = new Point3D(-s, -s, s);
        
        // Base
        pyramid.addTriangle(new Triangle(base1, base2, base3, color));
        pyramid.addTriangle(new Triangle(base1, base3, base4, color));
        
        // Sides
        pyramid.addTriangle(new Triangle(base1, base2, apex, color));
        pyramid.addTriangle(new Triangle(base2, base3, apex, color));
        pyramid.addTriangle(new Triangle(base3, base4, apex, color));
        pyramid.addTriangle(new Triangle(base4, base1, apex, color));
        
        return pyramid;
    }
}

// Main 3D rendering panel
class Graphics3DPanel extends JPanel implements ActionListener {
    private Mesh3D currentMesh;
    private double rotationX = 0.3, rotationY = 0.3, rotationZ = 0;
    private double scale = 100;
    private Timer animationTimer;
    private boolean autoRotate = false;
    
    private JComboBox<String> meshSelector;
    private JSlider rotXSlider, rotYSlider, rotZSlider, scaleSlider;
    private JCheckBox autoRotateCheck, wireframeCheck, backfaceCullingCheck;
    
    public Graphics3DPanel() {
        setPreferredSize(new Dimension(1000, 800));
        setBackground(Color.BLACK);
        setLayout(new BorderLayout());
        
        currentMesh = Mesh3D.createCube(2.0, Color.CYAN);
        
        setupControls();
        setupAnimationTimer();
    }
    
    private void setupControls() {
        JPanel controlPanel = new JPanel(new GridLayout(6, 1));
        controlPanel.setBackground(Color.DARK_GRAY);
        
        // Mesh selection
        JPanel meshPanel = new JPanel(new FlowLayout());
        meshPanel.setBackground(Color.DARK_GRAY);
        meshPanel.add(new JLabel("Mesh:"));
        meshSelector = new JComboBox<>(new String[]{"Cube", "Pyramid"});
        meshSelector.addActionListener(this);
        meshPanel.add(meshSelector);
        
        // Rotation sliders
        JPanel rotPanel = new JPanel(new FlowLayout());
        rotPanel.setBackground(Color.DARK_GRAY);
        rotPanel.add(new JLabel("Rot X:"));
        rotXSlider = new JSlider(-180, 180, 30);
        rotXSlider.addChangeListener(e -> {
            rotationX = Math.toRadians(rotXSlider.getValue());
            repaint();
        });
        rotPanel.add(rotXSlider);
        
        JPanel rotPanel2 = new JPanel(new FlowLayout());
        rotPanel2.setBackground(Color.DARK_GRAY);
        rotPanel2.add(new JLabel("Rot Y:"));
        rotYSlider = new JSlider(-180, 180, 30);
        rotYSlider.addChangeListener(e -> {
            rotationY = Math.toRadians(rotYSlider.getValue());
            repaint();
        });
        rotPanel2.add(rotYSlider);
        
        JPanel rotPanel3 = new JPanel(new FlowLayout());
        rotPanel3.setBackground(Color.DARK_GRAY);
        rotPanel3.add(new JLabel("Rot Z:"));
        rotZSlider = new JSlider(-180, 180, 0);
        rotZSlider.addChangeListener(e -> {
            rotationZ = Math.toRadians(rotZSlider.getValue());
            repaint();
        });
        rotPanel3.add(rotZSlider);
        
        // Scale slider
        JPanel scalePanel = new JPanel(new FlowLayout());
        scalePanel.setBackground(Color.DARK_GRAY);
        scalePanel.add(new JLabel("Scale:"));
        scaleSlider = new JSlider(50, 200, 100);
        scaleSlider.addChangeListener(e -> {
            scale = scaleSlider.getValue();
            repaint();
        });
        scalePanel.add(scaleSlider);
        
        // Checkboxes
        JPanel optionsPanel = new JPanel(new FlowLayout());
        optionsPanel.setBackground(Color.DARK_GRAY);
        autoRotateCheck = new JCheckBox("Auto Rotate", false);
        autoRotateCheck.setForeground(Color.WHITE);
        autoRotateCheck.addActionListener(this);
        optionsPanel.add(autoRotateCheck);
        
        wireframeCheck = new JCheckBox("Wireframe", false);
        wireframeCheck.setForeground(Color.WHITE);
        wireframeCheck.addActionListener(e -> repaint());
        optionsPanel.add(wireframeCheck);
        
        backfaceCullingCheck = new JCheckBox("Backface Culling", true);
        backfaceCullingCheck.setForeground(Color.WHITE);
        backfaceCullingCheck.addActionListener(e -> repaint());
        optionsPanel.add(backfaceCullingCheck);
        
        controlPanel.add(meshPanel);
        controlPanel.add(rotPanel);
        controlPanel.add(rotPanel2);
        controlPanel.add(rotPanel3);
        controlPanel.add(scalePanel);
        controlPanel.add(optionsPanel);
        
        add(controlPanel, BorderLayout.NORTH);
    }
    
    private void setupAnimationTimer() {
        animationTimer = new Timer(30, e -> {
            if (autoRotate) {
                rotationY += 0.02;
                repaint();
            }
        });
        animationTimer.start();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Create transformation pipeline
        Matrix4x4 worldMatrix = new Matrix4x4();
        
        // Apply transformations
        Matrix4x4 rotX = Matrix4x4.rotationX(rotationX);
        Matrix4x4 rotY = Matrix4x4.rotationY(rotationY);
        Matrix4x4 rotZ = Matrix4x4.rotationZ(rotationZ);
        Matrix4x4 scaleMatrix = Matrix4x4.scaling(scale, scale, scale);
        
        worldMatrix = Matrix4x4.multiply(scaleMatrix, worldMatrix);
        worldMatrix = Matrix4x4.multiply(rotX, worldMatrix);
        worldMatrix = Matrix4x4.multiply(rotY, worldMatrix);
        worldMatrix = Matrix4x4.multiply(rotZ, worldMatrix);
        
        // Transform and render triangles
        List<Triangle> transformedTriangles = new ArrayList<>();
        
        for (Triangle tri : currentMesh.triangles) {
            Triangle transformedTri = new Triangle(
                Matrix4x4.multiply(worldMatrix, tri.vertices[0].clone()),
                Matrix4x4.multiply(worldMatrix, tri.vertices[1].clone()),
                Matrix4x4.multiply(worldMatrix, tri.vertices[2].clone()),
                tri.color
            );
            
            // Backface culling
            if (backfaceCullingCheck.isSelected()) {
                Point3D normal = transformedTri.getNormal();
                Point3D camera = new Point3D(0, 0, -1);
                
                // Dot product with camera direction
                double dot = normal.x * camera.x + normal.y * camera.y + normal.z * camera.z;
                
                if (dot < 0) {
                    transformedTriangles.add(transformedTri);
                }
            } else {
                transformedTriangles.add(transformedTri);
            }
        }
        
        // Sort triangles by depth (painter's algorithm)
        transformedTriangles.sort((t1, t2) -> 
            Double.compare(t2.getAverageZ(), t1.getAverageZ()));
        
        // Render triangles
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2 + 50;
        
        for (Triangle tri : transformedTriangles) {
            int[] xPoints = new int[3];
            int[] yPoints = new int[3];
            
            for (int i = 0; i < 3; i++) {
                xPoints[i] = centerX + (int) tri.vertices[i].x;
                yPoints[i] = centerY - (int) tri.vertices[i].y;
            }
            
            if (wireframeCheck.isSelected()) {
                g2d.setColor(Color.WHITE);
                g2d.drawPolygon(xPoints, yPoints, 3);
            } else {
                // Shading based on Z-depth
                float depth = (float) (1.0 - (tri.getAverageZ() / 300.0));
                depth = Math.max(0.2f, Math.min(1.0f, depth));
                
                Color shadedColor = new Color(
                    (int) (tri.color.getRed() * depth),
                    (int) (tri.color.getGreen() * depth),
                    (int) (tri.color.getBlue() * depth)
                );
                
                g2d.setColor(shadedColor);
                g2d.fillPolygon(xPoints, yPoints, 3);
                
                g2d.setColor(Color.BLACK);
                g2d.drawPolygon(xPoints, yPoints, 3);
            }
        }
        
        // Draw info
        g2d.setColor(Color.WHITE);
        g2d.drawString("3D Graphics Pipeline - " + currentMesh.name, 20, getHeight() - 40);
        g2d.drawString("Triangles: " + transformedTriangles.size(), 20, getHeight() - 20);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == meshSelector) {
            String selected = (String) meshSelector.getSelectedItem();
            if (selected.equals("Cube")) {
                currentMesh = Mesh3D.createCube(2.0, Color.CYAN);
            } else if (selected.equals("Pyramid")) {
                currentMesh = Mesh3D.createPyramid(2.0, Color.MAGENTA);
            }
            repaint();
        } else if (e.getSource() == autoRotateCheck) {
            autoRotate = autoRotateCheck.isSelected();
        }
    }
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("3D Graphics Pipeline & Polygonal Modelling");
        Graphics3DPanel panel = new Graphics3DPanel();
        
        frame.add(panel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
