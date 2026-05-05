package pentabyte.endereza2.enums;

public enum Infraccion {
    CERO(0),
    UNO(1),
    DOS(2),
    TRES(3);

    private final int valor;

    Infraccion(int valor) {
        this.valor = valor;
    }

    public int getValor() {
        return valor;
    }
}
