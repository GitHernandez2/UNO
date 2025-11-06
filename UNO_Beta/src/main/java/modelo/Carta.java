package modelo;

public class Carta {
    public enum Color { ROJO, AMARILLO, VERDE, AZUL, COMODIN }
    public enum Tipo { NUMERO, TOMA_DOS, REVERSA, SALTA, CAMBIO_COLOR, TOMA_CUATRO }

    private final Color color;
    private final Tipo tipo;
    private final int numero; // -1 para no numéricas, 0-9 para numéricas

    public Carta(Color color, Tipo tipo, int numero) {
        this.color = color;
        this.tipo = tipo;
        this.numero = numero;
    }

    public Color getColor() { return color; }
    public Tipo getTipo() { return tipo; }
    public int getNumero() { return numero; }

    @Override
    public String toString() {
        if (color == Color.COMODIN) {
            return tipo.toString().replace("_", " ");
        }
        if (tipo == Tipo.NUMERO) {
            return color + " " + numero;
        } else {
            return color + " " + tipo.toString().replace("_", " ");
        }
    }
}