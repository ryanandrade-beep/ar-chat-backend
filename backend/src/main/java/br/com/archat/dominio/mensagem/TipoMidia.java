package br.com.archat.dominio.mensagem;

public enum TipoMidia {
    IMAGEM(true),
    DOCUMENTO(true),
    AUDIO(false),
    VIDEO(true);

    private final boolean aceitaLegenda;

    TipoMidia(boolean aceitaLegenda) {
        this.aceitaLegenda = aceitaLegenda;
    }

    public boolean aceitaLegenda() {
        return aceitaLegenda;
    }
}
