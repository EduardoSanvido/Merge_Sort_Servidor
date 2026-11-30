// Resposta do servidor tanto para o PedidoDeOrdenacao quanto para o
// PedidoDeMergeamento. Carrega o vetor resultante (ja ordenado ou ja
// intercalado). O campo "tipo" serve so para o servidor avisar o que
// ele terminou de fazer ("ordenacao pronta" ou "mergeamento pronto").
public class Resultado extends Comunicado
{
    private static final long serialVersionUID = 1L;

    private byte[] vetor;
    private String tipo;

    public Resultado (byte[] vetor, String tipo)
    {
        this.vetor = vetor;
        this.tipo  = tipo;
    }

    public byte[] getVetor ()
    {
        return this.vetor;
    }

    public String getTipo ()
    {
        return this.tipo;
    }

    public String toString ()
    {
        return (this.tipo+" pronto(a) - "+this.vetor.length+" elementos");
    }
}
