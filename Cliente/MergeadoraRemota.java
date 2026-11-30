// Thread que pede para UM servidor juntar duas partes ja ordenadas. Na fase
// final a gente junta os pedacos de duas em duas (igual as rodadas de
// juntadoras da Atividade 1), so que agora quem junta sao os servidores.
// Em cada rodada varias MergeadoraRemota rodam ao mesmo tempo, cada uma
// usando um servidor diferente.
public class MergeadoraRemota extends Thread
{
    private ConversaComServidor conversa;
    private byte[]              parteA;
    private byte[]              parteB;

    private byte[]  resultado = null;
    private boolean deuCerto  = false;

    public MergeadoraRemota (ConversaComServidor conversa, byte[] parteA, byte[] parteB)
    {
        this.conversa = conversa;
        this.parteA   = parteA;
        this.parteB   = parteB;
    }

    public void run ()
    {
        try
        {
            System.out.println ("  -> Pedindo para "+this.conversa+" juntar "+
                                this.parteA.length+" + "+this.parteB.length+" elementos...");

            this.resultado = this.conversa.mergear (this.parteA, this.parteB);
            this.deuCerto  = true;

            System.out.println ("  <- "+this.conversa+" devolveu a parte juntada.");
        }
        catch (Exception erro)
        {
            System.err.println ("  !! Falha ao juntar com "+this.conversa+": "+erro.getMessage());
        }
    }

    public boolean deuCerto ()
    {
        return this.deuCerto;
    }

    public byte[] getResultado ()
    {
        return this.resultado;
    }
}
