import java.net.*;
import java.util.*;

// Fica aceitando conexoes na porta do servidor. Para cada cliente que chega
// ela cria uma SupervisoraDeConexao, inicia essa thread e DA UM JOIN nela.
//
// Esse join e o detalhe importante do enunciado: enquanto a supervisora do
// cliente atual nao terminar, esta thread fica parada no join e NAO aceita
// outro cliente. Assim o servidor atende um cliente de cada vez. So depois
// que o cliente manda PedidoParaSair (a supervisora acaba) e que o accept
// volta a rodar para pegar o proximo.
public class AceitadoraDeConexao extends Thread
{
    private ServerSocket        pedido;
    private ArrayList<Parceiro> usuarios;

    public AceitadoraDeConexao (String porta, ArrayList<Parceiro> usuarios)
    throws Exception
    {
        if (porta==null)
            throw new Exception ("Porta ausente");

        try
        {
            this.pedido = new ServerSocket (Integer.parseInt(porta));
        }
        catch (Exception erro)
        {
            throw new Exception ("Porta invalida");
        }

        if (usuarios==null)
            throw new Exception ("Usuarios ausentes");

        this.usuarios = usuarios;
    }

    public void run ()
    {
        for(;;)
        {
            Socket conexao=null;
            try
            {
                conexao = this.pedido.accept();
            }
            catch (Exception erro)
            {
                continue;
            }

            SupervisoraDeConexao supervisoraDeConexao=null;
            try
            {
                supervisoraDeConexao = new SupervisoraDeConexao (conexao, this.usuarios);
            }
            catch (Exception erro)
            {} // sei que passei parametros corretos para o construtor

            supervisoraDeConexao.start();

            // espera este cliente terminar antes de aceitar o proximo
            try
            {
                supervisoraDeConexao.join();
            }
            catch (InterruptedException erro) {}
        }
    }
}
