// Pedido de MERGEAMENTO: o cliente manda duas partes que JA ESTAO ordenadas
// e pede para o servidor intercalar as duas em uma unica parte ordenada.
// E usado na fase final, quando juntamos os pedacos que voltaram dos
// servidores (igual as "juntadoras 2 a 2" da Atividade 1, mas agora o
// trabalho de juntar tambem roda nos servidores).
public class PedidoDeMergeamento extends Comunicado
{
    private static final long serialVersionUID = 1L;

    private byte[] parteA;
    private byte[] parteB;

    public PedidoDeMergeamento (byte[] parteA, byte[] parteB)
    {
        this.parteA = parteA;
        this.parteB = parteB;
    }

    public byte[] getParteA ()
    {
        return this.parteA;
    }

    public byte[] getParteB ()
    {
        return this.parteB;
    }

    public String toString ()
    {
        return ("juntar "+this.parteA.length+" + "+this.parteB.length+" elementos");
    }
}
