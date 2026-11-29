import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class PanelJuego extends JPanel implements ActionListener {
    private Timer timer;
    private Image fondoTablero;

    private int soles;
    private int plantaSeleccionada; // 0: ninguna, 1: girasol, 2: lanzaguisantes, 3: nuez
    private Planta[][] cuadricula;
    private ArrayList<Zombie> zombies;
    private ArrayList<Proyectil> proyectiles;

    // Variables de las oleadas
    private int oleadaActual;
    private int zombiesPorGenerar;
    private int zombiesEliminados;
    private int totalZombiesOleada;
    private int intervaloSpawn;
    private int probCono;
    private int probRapido;

    private int contadorSpawn;
    private int contadorSoles;
    private int timerBanner;

    private boolean juegoTerminado;
    private boolean victoria;
    private String mensajeFinal;

    private Random random = new Random();

    public PanelJuego() {
        setPreferredSize(new Dimension(900, 600));
        cargarFondo();
        configurarMouse();
        reiniciarJuego();

        timer = new Timer(33, this);
        timer.start();
    }

    private void reiniciarJuego() {
        soles = 150;
        plantaSeleccionada = 0;
        cuadricula = new Planta[5][9];
        zombies = new ArrayList<>();
        proyectiles = new ArrayList<>();

        contadorSoles = 0;
        juegoTerminado = false;
        victoria = false;
        mensajeFinal = "";

        iniciarOleada(1);
    }

    private void iniciarOleada(int num) {
        oleadaActual = num;
        zombiesEliminados = 0;
        contadorSpawn = 0;
        timerBanner = 75;

        if (num == 1) {
            totalZombiesOleada = 5;
            intervaloSpawn = 140;
            probCono = 20;
            probRapido = 15;
        } else if (num == 2) {
            totalZombiesOleada = 8;
            intervaloSpawn = 105;
            probCono = 40;
            probRapido = 25;
        } else {
            totalZombiesOleada = 12;
            intervaloSpawn = 75;
            probCono = 60;
            probRapido = 30;
        }
        zombiesPorGenerar = totalZombiesOleada;
    }

    private void cargarFondo() {
        java.net.URL url = getClass().getResource("/img/tablero.png");
        if (url != null) {
            fondoTablero = new ImageIcon(url).getImage();
        }
    }

    private void configurarMouse() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int mx = e.getX();
                int my = e.getY();

                // Boton reintentar cuando termina el juego
                if (juegoTerminado) {
                    if (mx >= 350 && mx <= 550 && my >= 340 && my <= 395) {
                        reiniciarJuego();
                        repaint();
                    }
                    return;
                }

                // Cartas de arriba
                if (my >= 10 && my <= 90) {
                    if (mx >= 150 && mx <= 240 && soles >= 50) {
                        plantaSeleccionada = 1;
                    } else if (mx >= 250 && mx <= 340 && soles >= 100) {
                        plantaSeleccionada = 2;
                    } else if (mx >= 350 && mx <= 440 && soles >= 50) {
                        plantaSeleccionada = 3;
                    }
                }

                // Poner planta en el tablero
                if (mx >= 165 && mx < 831 && my >= 115 && my < 540 && plantaSeleccionada != 0) {
                    int col = (mx - 165) / 74;
                    int fila = (my - 115) / 85;

                    if (cuadricula[fila][col] == null) {
                        if (plantaSeleccionada == 1 && soles >= 50) {
                            cuadricula[fila][col] = new Girasol(fila, col);
                            soles -= 50;
                        } else if (plantaSeleccionada == 2 && soles >= 100) {
                            cuadricula[fila][col] = new Lanzaguisantes(fila, col);
                            soles -= 100;
                        } else if (plantaSeleccionada == 3 && soles >= 50) {
                            cuadricula[fila][col] = new Nuez(fila, col);
                            soles -= 50;
                        }
                        plantaSeleccionada = 0;
                    }
                }
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (juegoTerminado) return;

        if (timerBanner > 0) {
            timerBanner--;
        }

        // Soles del cielo
        contadorSoles++;
        if (contadorSoles >= 180) {
            soles += 25;
            contadorSoles = 0;
        }

        // Aparecer zombies
        contadorSpawn++;
        if (zombiesPorGenerar > 0 && contadorSpawn >= intervaloSpawn) {
            int fila = random.nextInt(5);
            int dado = random.nextInt(100);
            if (dado < probCono) {
                zombies.add(new ZombieCono(fila));
            } else if (dado < probCono + probRapido) {
                zombies.add(new ZombieRapido(fila));
            } else {
                zombies.add(new ZombieNormal(fila));
            }
            zombiesPorGenerar--;
            contadorSpawn = 0;
        }

        // Actualizar plantas
        for (int f = 0; f < 5; f++) {
            for (int c = 0; c < 9; c++) {
                Planta p = cuadricula[f][c];
                if (p != null) {
                    p.actualizar();
                    if (p instanceof Girasol && ((Girasol) p).recolectarSol()) {
                        soles += 25;
                    } else if (p instanceof Lanzaguisantes && hayZombieEnFila(f)) {
                        if (((Lanzaguisantes) p).puedeDisparar()) {
                            proyectiles.add(new Proyectil(p.getX() + 50, p.getY() + 20, f));
                        }
                    }
                    if (!p.estaVivo()) {
                        cuadricula[f][c] = null;
                    }
                }
            }
        }

        // Actualizar proyectiles
        for (int i = proyectiles.size() - 1; i >= 0; i--) {
            Proyectil proj = proyectiles.get(i);
            proj.actualizar();

            for (int j = 0; j < zombies.size(); j++) {
                Zombie z = zombies.get(j);
                if (!z.estaMuriendo() && z.getFila() == proj.getFila() && proj.getHitbox().intersects(z.getHitbox())) {
                    z.recibirDanio(proj.getDanio());
                    proj.desactivar();
                    break;
                }
            }

            if (!proj.isActivo()) {
                proyectiles.remove(i);
            }
        }

        // Actualizar zombies
        for (int i = zombies.size() - 1; i >= 0; i--) {
            Zombie z = zombies.get(i);
            boolean chocando = false;

            if (!z.estaMuriendo()) {
                for (int c = 0; c < 9; c++) {
                    Planta p = cuadricula[z.getFila()][c];
                    if (p != null && z.getHitbox().intersects(p.getHitbox())) {
                        chocando = true;
                        z.setAtacando(true);
                        p.recibirDanio(z.getDanioAtaque());
                        break;
                    }
                }
                if (!chocando) {
                    z.setAtacando(false);
                }
            }

            z.actualizar();

            if (!z.estaMuriendo() && z.getX() < 145) {
                juegoTerminado = true;
                victoria = false;
                mensajeFinal = "¡DERROTA! Los zombies entraron a tu casa.";
            }

            if (z.listoParaEliminar()) {
                zombies.remove(i);
                zombiesEliminados++;
            }
        }

        // Revisar si termino la oleada
        if (!juegoTerminado && zombiesEliminados >= totalZombiesOleada) {
            if (oleadaActual < 3) {
                iniciarOleada(oleadaActual + 1);
            } else {
                juegoTerminado = true;
                victoria = true;
                mensajeFinal = "¡VICTORIA! Sobreviviste las 3 oleadas.";
            }
        }

        repaint();
    }

    private boolean hayZombieEnFila(int fila) {
        for (int i = 0; i < zombies.size(); i++) {
            Zombie z = zombies.get(i);
            if (!z.estaMuriendo() && z.getFila() == fila && z.getX() < 890) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (fondoTablero != null) {
            g.drawImage(fondoTablero, 0, 0, 900, 600, null);
        }

        // Barra superior
        g.setColor(new Color(101, 67, 33));
        g.fillRect(0, 0, 900, 100);

        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Soles: " + soles, 20, 55);

        dibujarCarta(g, 150, "Girasol", "50", plantaSeleccionada == 1);
        dibujarCarta(g, 250, "Lanzag.", "100", plantaSeleccionada == 2);
        dibujarCarta(g, 350, "Nuez", "50", plantaSeleccionada == 3);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("Oleada: " + oleadaActual + " / 3", 620, 38);
        g.drawString("Zombies restantes: " + (totalZombiesOleada - zombiesEliminados), 620, 68);

        // Dibujar plantas, zombies y proyectiles
        for (int f = 0; f < 5; f++) {
            for (int c = 0; c < 9; c++) {
                if (cuadricula[f][c] != null) {
                    cuadricula[f][c].dibujar(g);
                }
            }
        }
        for (int i = 0; i < zombies.size(); i++) {
            zombies.get(i).dibujar(g);
        }
        for (int i = 0; i < proyectiles.size(); i++) {
            proyectiles.get(i).dibujar(g);
        }

        // Aviso de oleada
        if (!juegoTerminado && timerBanner > 0) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 250, 900, 80);
            g.setFont(new Font("Arial", Font.BOLD, 34));

            if (oleadaActual == 3) {
                g.setColor(Color.RED);
                g.drawString("¡OLEADA FINAL (3 / 3)!", 255, 302);
            } else {
                g.setColor(Color.YELLOW);
                g.drawString("¡OLEADA " + oleadaActual + " / 3!", 315, 302);
            }
        }

        // Pantalla final
        if (juegoTerminado) {
            g.setColor(new Color(0, 0, 0, 195));
            g.fillRect(0, 0, 900, 600);

            g.setFont(new Font("Arial", Font.BOLD, 44));
            if (victoria) {
                g.setColor(Color.GREEN);
                g.drawString("¡GANASTE!", 325, 230);
            } else {
                g.setColor(Color.RED);
                g.drawString("¡FIN DEL JUEGO!", 270, 230);
            }

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.drawString(mensajeFinal, 215, 285);

            g.setColor(new Color(46, 160, 67));
            g.fillRect(350, 340, 200, 55);
            g.setColor(Color.WHITE);
            g.drawRect(350, 340, 200, 55);

            g.setFont(new Font("Arial", Font.BOLD, 22));
            g.drawString("Reintentar", 395, 375);
        }
    }

    private void dibujarCarta(Graphics g, int x, String nombre, String costo, boolean seleccionada) {
        if (seleccionada) {
            g.setColor(Color.GREEN);
        } else {
            g.setColor(Color.LIGHT_GRAY);
        }
        g.fillRect(x, 10, 90, 80);
        g.setColor(Color.BLACK);
        g.drawRect(x, 10, 90, 80);
        g.setFont(new Font("Arial", Font.BOLD, 12));
        g.drawString(nombre, x + 10, 35);
        g.drawString("Costo: " + costo, x + 10, 65);
    }
}