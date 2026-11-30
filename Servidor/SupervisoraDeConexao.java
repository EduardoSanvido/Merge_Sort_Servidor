import java.io.*;
import java.net.*;
import java.util.*;

// Atende UM cliente do comeco ao fim. Fica num laco recebendo comunicados e
// respondendo cada um. E a mesma ideia da Supervisora do professor, mas em
// vez de somar numeros ela sabe ordenar um pedaco (em paralelo) e juntar
// duas partes ja ordenadas.
//
// A thread so termina quando o cliente manda PedidoParaSair (ou a conexao
// cai). Como a AceitadoraDeConexao da um join nesta thread, enquanto este
// cliente nao sair o servidor NAO atende ninguem mais - era isso que o
// enunciado pediu (um cliente por vez).
public class SupervisoraDeConexao extends Thread
{
    private Parceiro            usuario;
    private Socket              conexao;
    private ArrayList<Parceiro> usuarios;

    public SupervisoraDeConexao (Socket conexao, ArrayList<Parceiro> usuarios)
    throws Exception
    {
        if (conexao==null)
            throw new Exception ("Conexao ausente");

        if (usuarios==null)
            throw new Exception ("Usuarios ausentes");

        this.conexao  = conexao;
        this.usuarios = usuarios;
    }

    public void run ()
    {
        ObjectOutputStream transmissor;
        try
        {
            transmissor =
            new ObjectOutputStream (this.conexao.getOutputStream());
        }
        catch (Exception erro)
        {
            return;
        }

        ObjectInputStream receptor=null;
        try
        {
            receptor =
            new ObjectInputStream (this.conexao.getInputStream());
        }
        catch (Exception erro)
        {
            try
            {
                transmissor.close();
            }
            catch (Exception falha) {}
            return;
        }

        try
        {
            this.usuario = new Parceiro (this.conexao, receptor, transmissor);
        }
        catch (Exception erro)
        {} // sei que passei os parametros corretos

        try
        {
            synchronized (this.usuarios)
            {
                this.usuarios.add (this.usuario);
            }

            for(;;)
            {
                Comunicado comunicado = this.usuario.envie ();

                if (comunicado==null)
                    return;

                else if (comunicado instanceof PedidoDePoderComputacional)
                {
                    int nucleos = Runtime.getRuntime().availableProcessors();
                    System.out.println ("[SERVIDOR] Perguntaram meu poder: "+nucleos+" nucleo(s).");
                    this.usuario.receba (new PoderComputacional (nucleos));
                }

                else if (comunicado instanceof PedidoDeOrdenacao)
                {
                    PedidoDeOrdenacao pedido = (PedidoDeOrdenacao)comunicado;
                    System.out.println ("[SERVIDOR] Pedido de ordenacao: "+pedido);

                    long t0 = System.currentTimeMillis();
                    byte[] ordenado = OrdenadorParalelo.ordenar (pedido.getVetor());
                    long t1 = System.currentTimeMillis();

                    System.out.println ("[SERVIDOR] Ordenacao pronta em "+(t1 - t0)+" ms.");
                    this.usuario.receba (new Resultado (ordenado, "ordenacao"));
                }

                else if (comunicado instanceof PedidoDeMergeamento)
                {
                    PedidoDeMergeamento pedido = (PedidoDeMergeamento)comunicado;
                    System.out.println ("[SERVIDOR] Pedido de mergeamento: "+pedido);

                    long t0 = System.currentTimeMillis();
                    byte[] juntado = OrdenadorParalelo.intercalar (pedido.getParteA(), pedido.getParteB());
                    long t1 = System.currentTimeMillis();

                    System.out.println ("[SERVIDOR] Mergeamento pronto em "+(t1 - t0)+" ms.");
                    this.usuario.receba (new Resultado (juntado, "mergeamento"));
                }

                else if (comunicado instanceof PedidoParaSair)
                {
                    synchronized (this.usuarios)
                    {
                        this.usuarios.remove (this.usuario);
                    }
                    this.usuario.adeus();
                    System.out.println ("[SERVIDOR] O cliente encerrou o uso. Pronto para o proximo.\n");
                    return;
                }
            }
        }
        catch (Exception erro)
        {
            // se der qualquer erro de comunicacao, tira o usuario da lista e
            // fecha os streams antes de a thread morrer
            synchronized (this.usuarios)
            {
                this.usuarios.remove (this.usuario);
            }
            try
            {
                transmissor.close ();
                receptor   .close ();
            }
            catch (Exception falha) {}
            return;
        }
    }
}
