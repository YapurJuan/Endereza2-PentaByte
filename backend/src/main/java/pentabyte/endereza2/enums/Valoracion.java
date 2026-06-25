package pentabyte.endereza2.enums;

public enum Valoracion {
    UNA_ESTRELLA(1),
    DOS_ESTRELLAS(2),
    TRES_ESTRELLAS(3),
    CUATRO_ESTRELLAS(4),
    CINCO_ESTRELLAS(5);

    private final int valor;

    Valoracion(int valor) {
        this.valor = valor;
    }
    public static Valoracion desdeInt(int numeroEstrellas) throws IllegalArgumentException {
        for (Valoracion v : Valoracion.values()) {
            if (v.getValor() == numeroEstrellas) {
                return v;
            }
        }
        throw new IllegalArgumentException("Valoración inválida: " + numeroEstrellas + ". Debe ser entre 1 y 5.");
    }
    public int getValor() {
        return valor;
    }
}
