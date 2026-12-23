package seamcarving.demos;

import edu.princeton.cs.algs4.Picture;
import seamcarving.DijkstraSeamFinder;
import seamcarving.DynamicProgrammingSeamFinder;
import seamcarving.SeamCarver;
import seamcarving.energy.DualGradientEnergyFunction;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.List;

import static seamcarving.Utils.Orientation.VERTICAL;
import static seamcarving.demos.PictureUtils.loadPicture;

public class SeamCarverVisualizer {
    /** Which seams to remove; BOTH picks the lower-energy direction each time. */
    private enum Mode { HORIZONTAL, VERTICAL, BOTH }

    protected static final String IMAGE_NAME = "Scenic Medium.jpeg";
    protected static final int NUM_PIXELS = 200;
    private static final Mode MODE = Mode.VERTICAL;
    JFrame frame;

    public void visualizeHorizontalCarve(SeamCarver sc, int N) {
        for (int i = 0; i < N; i++) {
            List<Integer> minSeam = sc.findHorizontalSeam();
            Picture p = sc.picture();
            paintHorizontalSeam(p, minSeam);
            show(p);
            sc.removeHorizontalSeam(minSeam);
        }

        show(sc.picture());
    }

    public void visualizeVerticalCarve(SeamCarver sc, int N) {
        for (int i = 0; i < N; i++) {
            List<Integer> minSeam = sc.findVerticalSeam();
            Picture p = sc.picture();
            paintVerticalSeam(p, minSeam);
            show(p);
            sc.removeVerticalSeam(minSeam);
        }

        show(sc.picture());
        sc.picture().save("output.png");
    }

    /** Removes N seams, each time choosing the direction whose best seam has less energy. */
    public void visualizeBothCarve(SeamCarver sc, int N) {
        for (int i = 0; i < N; i++) {
            SeamCarver.Seam minSeam = sc.findLowestEnergySeam();
            Picture p = sc.picture();
            if (minSeam.orientation() == VERTICAL) {
                paintVerticalSeam(p, minSeam.path());
            } else {
                paintHorizontalSeam(p, minSeam.path());
            }
            show(p);
            sc.removeSeam(minSeam);
        }

        show(sc.picture());
        sc.picture().save("output.png");
    }

    private void paintHorizontalSeam(Picture p, List<Integer> seam) {
        for (int i = 0; i < seam.size(); i++) {
            p.set(i, seam.get(i), new Color(255, 0, 0));
        }
    }

    private void paintVerticalSeam(Picture p, List<Integer> seam) {
        for (int i = 0; i < seam.size(); i++) {
            p.set(seam.get(i), i, new Color(255, 0, 0));
        }
    }

    public void show(Picture img) {
        if (frame == null) {
            frame = new JFrame();

            JMenuBar menuBar = new JMenuBar();
            JMenu menu = new JMenu("File");
            menuBar.add(menu);
            JMenuItem menuItem1 = new JMenuItem(" Save...   ");
            menuItem1.addActionListener(img);
            menuItem1.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S,
                    Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
            menu.add(menuItem1);
            frame.setJMenuBar(menuBar);

            frame.setContentPane(img.getJLabel());
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setTitle("Output");
            frame.setResizable(false);
            frame.pack();
            frame.setVisible(true);
         }

         // draw
         frame.setContentPane(img.getJLabel());
         frame.revalidate();
         frame.repaint();
    }

    public static void main(String[] args) {
        Picture samplePicture = loadPicture(IMAGE_NAME);

        SeamCarver sc = new SeamCarver(samplePicture,
            new DualGradientEnergyFunction(),
            new DijkstraSeamFinder());

        SeamCarverVisualizer scv = new SeamCarverVisualizer();
        switch (MODE) {
            case HORIZONTAL -> scv.visualizeHorizontalCarve(sc, NUM_PIXELS);
            case VERTICAL -> scv.visualizeVerticalCarve(sc, NUM_PIXELS);
            case BOTH -> scv.visualizeBothCarve(sc, NUM_PIXELS);
        }
    }
}
