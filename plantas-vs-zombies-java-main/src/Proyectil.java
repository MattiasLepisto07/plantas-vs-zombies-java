import java.awt.Graphics;

public class Proyectil extends Entidad {
    private int velocidad = 6;
    private int danio = 25;
    private int fila;
    private boolean activo = true;

    public Proyectil(int x, int y, int fila) {
        super(x, y, 20, 20, 1, "guisante.png");
        this.fila = fila;
    }

    @Override
    public void actualizar() {
        x += velocidad;
        if (x > 900) activo = false;
    }

    @Override
    public void dibujar(Graphics g) {
        if (imagen != null) {
            g.drawImage(imagen, x, y, ancho, alto, null);
        } 
    }

    public int getDanio() { return danio; }
    public int getFila() { return fila; }
    public boolean isActivo() { return activo; }
    public void desactivar() { this.activo = false; }
}