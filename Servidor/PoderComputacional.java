// Resposta do servidor para o PedidoDePoderComputacional.
// Carrega a quantidade de processadores disponiveis na maquina do servidor.
public class PoderComputacional extends Comunicado
{
    private static final long serialVersionUID = 1L;

    private int nucleos;

    public PoderComputacional (int nucleos)
    {
        this.nucleos = nucleos;
    }

    public int getNucleos ()
    {
        return this.nucleos;
    }

    public String toString ()
    {
        return ("poder = "+this.nucleos+" nucleo(s)");
    }
}
