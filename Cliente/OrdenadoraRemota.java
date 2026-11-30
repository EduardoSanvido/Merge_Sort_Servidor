// Thread que fala com UM servidor para mandar ordenar um pedaco. A gente cria
// uma destas por servidor e dispara todas juntas (start) para que todos os
// servidores ordenem ao mesmo tempo; depois a main espera todas (join).
//
// E o mesmo papel da ConversaComTrabalhador do exemplo do professor: uma
// thread por servidor, todas em paralelo.
public class OrdenadoraRemota extends Thread
{
    private ConversaComServidor conversa;
    private byte[]              pedaco;

    private byte[]  resultado = null;
    private boolean deuCerto  = false;

    public OrdenadoraRemota (ConversaComServidor conversa, byte[] pedaco)
    {
        this.conversa = conversa;
        this.pedaco   = pedaco;
    }

    public void run ()
    {
        try
        {
            System.out.println ("  -> Mandando "+this.pedaco.length+
                                " elementos para "+this.conversa+" ordenar...");

            this.resultado = this.conversa.ordenar (this.pedaco);
            this.deuCerto  = true;

            System.out.println ("  <- "+this.conversa+" devolveu o pedaco ordenado.");
        }
        catch (Exception erro)
        {
            System.err.println ("  !! Falha ao ordenar com "+this.conversa+": "+erro.getMessage());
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
