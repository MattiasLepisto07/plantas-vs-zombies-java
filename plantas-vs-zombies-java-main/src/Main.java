import javax.swing.ImageIcon;
import javax.swing.JFrame;

public class Main {
    public static void main(String[] args) {
        JFrame ventana = new JFrame("Plantas vs Zombies");
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setResizable(false);

        java.net.URL iconUrl = Main.class.getResource("/img/girasol.png");
        if (iconUrl != null) {
            ventana.setIconImage(new ImageIcon(iconUrl).getImage());
        }

        PanelJuego panel = new PanelJuego();
        ventana.add(panel);
        ventana.pack();

        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }
}