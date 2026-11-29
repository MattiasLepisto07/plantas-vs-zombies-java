import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
import javax.swing.ImageIcon;

public abstract class Entidad {
    protected int x, y;
    protected int ancho, alto;
    protected int vida;
    protected int vidaMaxima;
    protected Image imagen;

    public Entidad(int x, int y, int ancho, int alto, int vida, String nombreArchivo) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.vida = vida;
        this.vidaMaxima = vida;
        this.imagen = cargarImagenDesdeRuta(nombreArchivo);
    }

    protected Image cargarImagenDesdeRuta(String nombreArchivo) {
        java.net.URL url = getClass().getResource("/img/" + nombreArchivo);
        if (url != null) {
            return new ImageIcon(url).getImage();
        }
        return null;
    }

    public void recibirDanio(int danio) {
        this.vida -= danio;
    }

    public boolean estaVivo() {
        return this.vida > 0;
    }

    public Rectangle getHitbox() {
        return new Rectangle(x, y, ancho, alto);
    }

    public abstract void actualizar();
    public abstract void dibujar(Graphics g);

    public int getX() { return x; }
    public int getY() { return y; }
    public int getVida() { return vida; }
}