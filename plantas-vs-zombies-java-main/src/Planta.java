import java.awt.Graphics;

public abstract class Planta extends Entidad {
    protected int costoSoles;
    protected int fila, columna;
    protected int contadorTiempo = 0;

    public Planta(int fila, int columna, int vida, int costoSoles, String nombreArchivo) {
        super(165 + (columna * 74) + 5, 115 + (fila * 85) + 8, 64, 70, vida, nombreArchivo);
        this.fila = fila;
        this.columna = columna;
        this.costoSoles = costoSoles;
    }

    public int getFila() { return fila; }
    public int getColumna() { return columna; }
}

// Girasol
class Girasol extends Planta {
    private boolean solListo = false;

    public Girasol(int fila, int columna) {
        super(fila, columna, 100, 50, "girasol.png");
    }

    @Override
    public void actualizar() {
        contadorTiempo++;
        if (contadorTiempo >= 150) {
            solListo = true;
            contadorTiempo = 0;
        }
    }

    public boolean recolectarSol() {
        if (solListo) {
            solListo = false;
            return true;
        }
        return false;
    }

    @Override
    public void dibujar(Graphics g) {
        if (imagen != null) {
            g.drawImage(imagen, x, y, ancho, alto, null);
        }
    }
}

// Lanzaguisantes
class Lanzaguisantes extends Planta {
    private boolean listoParaDisparar = false;

    public Lanzaguisantes(int fila, int columna) {
        super(fila, columna, 120, 100, "lanzaguisantes.png");
    }

    @Override
    public void actualizar() {
        contadorTiempo++;
        if (contadorTiempo >= 60) {
            listoParaDisparar = true;
            contadorTiempo = 0;
        }
    }

    public boolean puedeDisparar() {
        if (listoParaDisparar) {
            listoParaDisparar = false;
            return true;
        }
        return false;
    }

    @Override
    public void dibujar(Graphics g) {
        if (imagen != null) {
            g.drawImage(imagen, x, y, ancho, alto, null);
        }
    }
}

// Nuez
class Nuez extends Planta {
    public Nuez(int fila, int columna) {
        super(fila, columna, 450, 50, "nuez.png");
    }

    @Override
    public void actualizar() {
    }

    @Override
    public void dibujar(Graphics g) {
        if (imagen != null) {
            g.drawImage(imagen, x, y, ancho, alto, null);
        }
    }
}