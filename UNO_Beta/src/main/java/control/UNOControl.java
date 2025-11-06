package control;

import modelo.*;
import java.util.List;
import java.util.stream.Collectors;

public class UNOControl {
    private final List<Jugador> jugadores;
    private final Baraja baraja;
    private int turnoActual;
    private int direccion; // 1 (normal), -1 (reversa)

    // CAMPOS DE ESTADO DEL JUEGO
    private Carta ultimaCartaJugada;
    private Carta.Color colorEfectivo; // Color que debe seguirse

    public UNOControl(List<String> nombresJugadores) {
        baraja = new Baraja();
        jugadores = nombresJugadores.stream()
                .map(Jugador::new)
                .collect(Collectors.toList());
        turnoActual = 0;
        direccion = 1;

        repartirInicial();

        this.ultimaCartaJugada = baraja.getUltimaCartaDescarte();
        this.colorEfectivo = ultimaCartaJugada.getColor();
    }

    private void repartirInicial() {
        for (Jugador j : jugadores) {
            for (int i = 0; i < 7; i++) {
                j.tomarCarta(baraja.robarCarta());
            }
        }
        // Colocar la primera carta de descarte (no debe ser comodín)
        Carta primera = baraja.robarCarta();
        while (primera.getTipo() == Carta.Tipo.CAMBIO_COLOR || primera.getTipo() == Carta.Tipo.TOMA_CUATRO) {
            baraja.descartarCarta(primera);
            primera = baraja.robarCarta();
        }
        baraja.descartarCarta(primera);
    }

    /**
     * Lógica central de validación de UNO.
     */
    public boolean cartaValida(Carta jugada) {
        // 1. Comodines siempre válidos
        if (jugada.getColor() == Carta.Color.COMODIN) {
            return true;
        }

        // 2. Coincidencia de Color Efectivo
        if (jugada.getColor() == this.colorEfectivo) {
            return true;
        }

        // 3. Coincidencia de Símbolo/Número (solo si la última carta jugada NO fue comodín)
        // Tras un comodín, sólo se puede seguir por color.
        if (ultimaCartaJugada.getColor() != Carta.Color.COMODIN) {
            // Coincidencia de Símbolo (Toma Dos, Salta, Reversa)
            if (jugada.getTipo() != Carta.Tipo.NUMERO && jugada.getTipo() == ultimaCartaJugada.getTipo()) {
                return true;
            }
            // Coincidencia de Número
            if (jugada.getTipo() == Carta.Tipo.NUMERO && jugada.getNumero() == ultimaCartaJugada.getNumero()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Usa Streams y lambdas para filtrar cartas jugables.
     */
    public List<Carta> getCartasJugables(Jugador jugador) {
        return jugador.getMano().stream()
                .filter(this::cartaValida)
                .collect(Collectors.toList());
    }

    /**
     * Juega una carta y aplica sus efectos.
     */
    public boolean jugarCarta(Carta carta, Carta.Color colorElegido) {
        Jugador jugador = getJugadorActual();
        Jugador jugadorQueJuega = getJugadorActual();

        //Mover carta y actualizar estado
        jugador.jugarCarta(carta);
        baraja.descartarCarta(carta);
        this.ultimaCartaJugada = carta;

        // Mover carta y actualizar estado
        jugadorQueJuega.jugarCarta(carta);
        baraja.descartarCarta(carta);
        this.ultimaCartaJugada = carta;

        //Establecer el color efectivo para el siguiente turno
        if (carta.getColor() == Carta.Color.COMODIN) {
            this.colorEfectivo = colorElegido;
        } else {
            this.colorEfectivo = carta.getColor();
        }


        // Aplicar efectos
        aplicarEfecto(carta);

        // Verificar si hay ganador
        return jugador.getMano().isEmpty();
    }

    private void aplicarEfecto(Carta carta) {
        switch (carta.getTipo()) {
            case REVERSA:
                direccion *= -1;
                avanzarTurno();
                break;

            case SALTA:
                // Aplicamos el efecto de salto inmediatamente.
                //    El turno pasa al siguiente jugador, saltando al que sigue.
                avanzarTurno();
                avanzarTurno();
                break;

            case TOMA_DOS:
                // Avanzamos el turno para identificar al jugador que roba.
                avanzarTurno();
                Jugador siguienteDos = getJugadorActual();

                // Hace que robe 2 cartas.
                siguienteDos.tomarCarta(baraja.robarCarta());
                siguienteDos.tomarCarta(baraja.robarCarta());
                avanzarTurno();
                avanzarTurno();
                break;

            case TOMA_CUATRO:
                // Avanzamos el turno para identificar al jugador que roba.
                avanzarTurno();
                Jugador siguienteCuatro = getJugadorActual();

                // Hace que robe 4 cartas.
                for(int i = 0; i < 4; i++) siguienteCuatro.tomarCarta(baraja.robarCarta());

                // Aplicamos el salto de turno: el turno pasa al siguiente jugador.
                avanzarTurno();
                break;

            default:
                // Las cartas NUMERO y CAMBIO_COLOR no tienen efectos de turno.
                break;
        }

        // Este avance final asegura que el turno siempre pase al siguiente jugador
        // si no se aplicó un salto directo (como en SALTA y TOMA_CUATRO).
        // Si la carta fue TOMA_CUATRO o SALTA, ya se avanzó el turno y el flujo continúa al jugador correcto.
        if (carta.getTipo() != Carta.Tipo.SALTA && carta.getTipo() != Carta.Tipo.TOMA_CUATRO) {
            avanzarTurno();
        }
    }

    private void avanzarTurno() {
        turnoActual = (turnoActual + direccion + jugadores.size()) % jugadores.size();
    }


    public void robarYPasarTurno() {
        getJugadorActual().tomarCarta(baraja.robarCarta());
        avanzarTurno();
    }

    public Jugador getJugadorActual() { return jugadores.get(turnoActual); }
    public Carta.Color getColorEfectivo() { return colorEfectivo; }
    public Carta getUltimaCarta() { return baraja.getUltimaCartaDescarte(); }
    public List<Jugador> getJugadores() { return jugadores; }
}