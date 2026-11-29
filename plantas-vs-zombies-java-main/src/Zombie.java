import java.awt.Graphics;

public abstract class Zombie extends Entidad {
    protected int velocidad;
    protected int danioAtaque;
    protected int fila;

    protected boolean atacando = false;
    protected boolean muriendo = false;
    protected int timerMuerte = 30;

    public Zombie(int fila, int vida, int velocidad, int danioAtaque, String nombreArchivo) {
        super(840, 115 + (fila * 85) - 5, 65, 85, vida, nombreArchivo);
        this.fila = fila;
        this.velocidad = velocidad;
        this.danioAtaque = danioAtaque;
    }

    @Override
    public void recibirDanio(int danio) {
        super.recibirDanio(danio);
        if (vida <= 0 && !muriendo) {
            muriendo = true;
            atacando = false;
        }
    }

    @Override
    public void actualizar() {
        if (muriendo) {
            timerMuerte--;
            return;
        }

        if (!atacando) {
            x -= velocidad;
        }
    }

    public boolean estaMuriendo() { return muriendo; }
    public boolean listoParaEliminar() { return muriendo && timerMuerte <= 0; }
    public void setAtacando(boolean atacando) { if (!muriendo) this.atacando = atacando; }
    public int getDanioAtaque() { return danioAtaque; }
    public int getFila() { return fila; }
}

// Zombie normal
class ZombieNormal extends Zombie {
    public ZombieNormal(int fila) {
        super(fila, 100, 1, 1, "zombie.png");
    }

    @Override
    public void dibujar(Graphics g) {
        if (imagen != null) {
            g.drawImage(imagen, x, y, ancho, alto, null);
        }
    }
}

// Zombie con cono
class ZombieCono extends Zombie {
    public ZombieCono(int fila) {
        super(fila, 220, 1, 2, "zombie_cono.png");
    }

    @Override
    public void dibujar(Graphics g) {
        if (imagen != null) {
            g.drawImage(imagen, x, y, ancho, alto, null);
        }
    }
}

// Zombie rapido
class ZombieRapido extends Zombie {
    public ZombieRapido(int fila) {
        super(fila, 75, 2, 1, "zombie_rapido.png");
    }

    @Override
    public void dibujar(Graphics g) {
        if (imagen != null) {
            g.drawImage(imagen, x, y, ancho, alto, null);
        }
    }
}