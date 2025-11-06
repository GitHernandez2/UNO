package modelo;

import java.util.ArrayList;
import java.util.List;

public class Jugador {
    private final String nombre;
    private final List<Carta> mano;

    public Jugador(String nombre) {
        this.nombre = nombre;
        this.mano = new ArrayList<>();
    }

    public void tomarCarta(Carta carta) { mano.add(carta); }
    public void jugarCarta(Carta carta) { mano.remove(carta); }

    public List<Carta> getMano() { return mano; }
    public String getNombre() { return nombre; }
}