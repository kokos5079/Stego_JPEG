import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Preliminary visual and statistical analysis of the blue channel. */
public class StegoAnalysis {
    public static String analyze(BufferedImage image) {
        if (image == null) throw new IllegalArgumentException("Изображение не прочитано");
        long[] histogram = new long[256];
        long total = (long) image.getWidth() * image.getHeight();
        long ones = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int blue = image.getRGB(x, y) & 255;
                histogram[blue]++;
                ones += blue & 1;
            }
        }
        double chi = 0;
        int pairs = 0;
        for (int i = 0; i < 256; i += 2) {
            double sum = (double) histogram[i] + histogram[i + 1];
            // Expected frequency in each category must be at least five.
            if (sum < 10) continue;
            double diff = (double) histogram[i] - histogram[i + 1];
            chi += diff * diff / sum;
            pairs++;
        }
        String statistic = pairs == 0 ? "Недостаточно данных" : String.format(
                "Хи-квадрат: %.3f%nЧисло учитываемых пар: %d%nХи-квадрат / число пар: %.3f", chi, pairs, chi / pairs);
        return String.format("Размер: %d x %d%nНулевых LSB: %d%nЕдиничных LSB: %d%nДоля единиц: %.2f%%%n%s%n%nМалые различия частот могут быть признаком LSB-замены, но не доказывают её. Порог не установлен.",
                image.getWidth(), image.getHeight(), total - ones, ones, 100.0 * ones / total, statistic);
    }

    public static BufferedImage bitPlane(BufferedImage image) {
        BufferedImage plane = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_BYTE_BINARY);
        for (int y = 0; y < image.getHeight(); y++)
            for (int x = 0; x < image.getWidth(); x++)
                plane.setRGB(x, y, (image.getRGB(x, y) & 1) == 0 ? 0xFF000000 : 0xFFFFFFFF);
        return plane;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Изображения", "jpg", "jpeg", "png", "bmp"));
            if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return;
            try {
                File file = chooser.getSelectedFile();
                BufferedImage image = ImageIO.read(file);
                String report = analyze(image);
                JTextArea text = new JTextArea(report, 10, 48);
                text.setEditable(false);
                JLabel preview = new JLabel(new ImageIcon(bitPlane(image)));
                JScrollPane scroll = new JScrollPane(preview);
                scroll.setPreferredSize(new java.awt.Dimension(600, 350));
                JPanel panel = new JPanel(new java.awt.BorderLayout());
                panel.add(new JScrollPane(text), java.awt.BorderLayout.NORTH);
                panel.add(scroll, java.awt.BorderLayout.CENTER);
                JOptionPane.showMessageDialog(null, panel, "Стегоанализ: " + file.getName(), JOptionPane.PLAIN_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}