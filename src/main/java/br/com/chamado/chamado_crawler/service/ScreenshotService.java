package br.com.chamado.chamado_crawler.service;

import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class ScreenshotService {

    public File captureScreen() throws AWTException, IOException {
        Robot robot = new Robot();

        SelectionWindow frame = new SelectionWindow();
        frame.setVisible(true);

        while (frame.isVisible()) {
            try {
                Thread.sleep(50);

            } catch (InterruptedException i) {}
        }

        Rectangle selection = frame.getSelectedRectangle();
        BufferedImage captura = robot.createScreenCapture(selection);


        if (selection == null || selection.width == 0 || selection.height == 0) {
            throw new IllegalStateException("Nenhuma área selecionada!");
        }


        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        Path baseDir = Paths.get(System.getProperty("user.dir"));
        Path pasta = baseDir.resolve(Paths.get("Chamados", "capturas"));

        if (!Files.exists(pasta)) {
            Files.createDirectories(pasta);
        }

        File arquivoImagem = pasta.resolve("captura_" + timestamp + ".png").toFile();

        ImageIO.write(captura, "png", arquivoImagem);

        return arquivoImagem;
    }

    private static class SelectionWindow extends JWindow {
        private Point startPoint;
        private Rectangle selectedRectangle;

        public SelectionWindow() {
            setAlwaysOnTop(true);
            setBackground(new Color(0, 0, 0, 0)); // Transparência total
            setBounds(GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds());

            JPanel panel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();

                    // Camada escura transparente sobre a tela
                    g2.setColor(new Color(0, 0, 0, 80));
                    g2.fillRect(0, 0, getWidth(), getHeight());

                    // Retângulo de seleção azul transparente
                    if (selectedRectangle != null) {
                        g2.setColor(new Color(0, 0, 255, 100));
                        g2.fill(selectedRectangle);
                        g2.setColor(Color.BLUE);
                        g2.draw(selectedRectangle);
                    }

                    g2.dispose();
                }
            };
            panel.setOpaque(false);
            setContentPane(panel);

            panel.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    startPoint = e.getPoint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    selectedRectangle = makeRectangle(startPoint, e.getPoint());
                    setVisible(false);
                }
            });

            panel.addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    selectedRectangle = makeRectangle(startPoint, e.getPoint());
                    panel.repaint();
                }
            });
        }

        private Rectangle makeRectangle(Point p1, Point p2) {
            int x = Math.min(p1.x, p2.x);
            int y = Math.min(p1.y, p2.y);
            int width = Math.abs(p1.x - p2.x);
            int height = Math.abs(p1.y - p2.y);
            return new Rectangle(x, y, width, height);
        }

        public Rectangle getSelectedRectangle() {
            return selectedRectangle;
        }
    }
}
