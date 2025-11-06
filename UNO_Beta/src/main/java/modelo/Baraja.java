package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

public class Baraja {
    private Stack<Carta> baraja;
    private Stack<Carta> descarte;

    public Baraja() {
        baraja = new Stack<>();
        descarte = new Stack<>();
        inicializarBaraja();
        mezclar();
    }

    private void inicializarBaraja() {
        // Colores base: ROJO, AMARILLO, VERDE, AZUL
        for (Carta.Color color : Carta.Color.values()) {
            if (color == Carta.Color.COMODIN) continue;

            // Carta '0' (1 por color)
            baraja.push(new Carta(color, Carta.Tipo.NUMERO, 0));

            // Cartas de '1' a '9' (2 por color y número)
            for (int numero = 1; numero <= 9; numero++) {
                baraja.push(new Carta(color, Carta.Tipo.NUMERO, numero));
                baraja.push(new Carta(color, Carta.Tipo.NUMERO, numero));
            }

            // Cartas especiales (2 por color: TOMA_DOS, REVERSA, SALTA)
            for (int i = 0; i < 2; i++) {
                baraja.push(new Carta(color, Carta.Tipo.TOMA_DOS, -1));
                baraja.push(new Carta(color, Carta.Tipo.REVERSA, -1));
                baraja.push(new Carta(color, Carta.Tipo.SALTA, -1));
            }
        }

        // Comodines (4 de cada uno)
        for (int i = 0; i < 4; i++) {
            baraja.push(new Carta(Carta.Color.COMODIN, Carta.Tipo.CAMBIO_COLOR, -1));
            baraja.push(new Carta(Carta.Color.COMODIN, Carta.Tipo.TOMA_CUATRO, -1));
        }
    }

    public void mezclar() {
        // Mover a List para mezclar, luego volver a Stack
        List<Carta> temp = new ArrayList<>(baraja);
        Collections.shuffle(temp);
        baraja.clear();
        baraja.addAll(temp);
    }

    public Carta robarCarta() {
        if (baraja.isEmpty()) {
            // Reciclar el descarte (dejar la última carta)
            Carta ultima = descarte.pop();
            baraja.addAll(descarte);
            descarte.clear();
            descarte.push(ultima);
            mezclar();
        }
        return baraja.pop();
    }

    public void descartarCarta(Carta carta) {
        descarte.push(carta);
    }

    public Carta getUltimaCartaDescarte() {
        return descarte.peek();
    }
}