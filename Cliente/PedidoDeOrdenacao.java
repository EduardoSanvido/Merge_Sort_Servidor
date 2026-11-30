// Pedido de ORDENACAO: o cliente manda um pedaco do vetor (bytes) e pede
// para o servidor ordenar esse pedaco usando os processadores dele em
// paralelo (o mesmo merge sort paralelo da Atividade 1).
public class PedidoDeOrdenacao extends Comunicado
{
    private static final long serialVersionUID = 1L;

    private byte[] vetor;

    public PedidoDeOrdenacao (byte[] vetor)
    {
        this.vetor = vetor;
    }

    public byte[] getVetor ()
    {
        return this.vetor;
    }

    public String toString ()
    {
        return ("ordenar pedaco de "+this.vetor.length+" elementos");
    }
}
