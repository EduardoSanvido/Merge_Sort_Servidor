import java.io.*;
import java.net.*;

// Guarda a conversa do cliente com UM servidor. A gente abre a conexao uma
// vez no comeco e reaproveita ela a sessao inteira: primeiro para perguntar
// o poder da maquina, depois para mandar o pedaco ordenar e, na fase final,
// para pedir mergeamentos. No fim manda o PedidoParaSair e fecha.
//
// Faz o papel do "Cliente" do Fazedor de Continhas, mas o cliente tem uma
// destas para cada servidor e conversa com todas ao mesmo tempo.
public class ConversaComServidor
{
    private String   host;
    private int      porta;
    private Socket   conexao;
    private Parceiro parceiro;

    public ConversaComServidor (String host, int porta)
    {
        this.host  = host;
        this.porta = porta;
    }

    // abre o socket e monta o Parceiro (os dois streams)
    public void conectar () throws Exception
    {
        this.conexao = new Socket (this.host, this.porta);

        ObjectOutputStream transmissor =
        new ObjectOutputStream (this.conexao.getOutputStream());

        ObjectInputStream receptor =
        new ObjectInputStream (this.conexao.getInputStream());

        this.parceiro = new Parceiro (this.conexao, receptor, transmissor);
    }

    // pergunta quantos nucleos o servidor tem (para a divisao proporcional)
    public int perguntarPoder () throws Exception
    {
        this.parceiro.receba (new PedidoDePoderComputacional());

        Comunicado resposta = this.parceiro.envie();
        if (resposta instanceof PoderComputacional)
            return ((PoderComputacional)resposta).getNucleos();

        // se veio outra coisa (ex: o servidor avisou que vai desligar)
        throw new Exception ("Resposta inesperada ao perguntar o poder");
    }

    // manda o pedaco e espera ele voltar ordenado
    public byte[] ordenar (byte[] pedaco) throws Exception
    {
        this.parceiro.receba (new PedidoDeOrdenacao(pedaco));

        Comunicado resposta = this.parceiro.envie();
        if (resposta instanceof Resultado)
            return ((Resultado)resposta).getVetor();

        if (resposta instanceof ComunicadoDeDesligamento)
            throw new Exception ("O servidor "+this+" foi desativado no meio do trabalho");

        throw new Exception ("Resposta inesperada para a ordenacao");
    }

    // manda duas partes ja ordenadas e espera a parte unica ordenada voltar
    public byte[] mergear (byte[] a, byte[] b) throws Exception
    {
        this.parceiro.receba (new PedidoDeMergeamento(a, b));

        Comunicado resposta = this.parceiro.envie();
        if (resposta instanceof Resultado)
            return ((Resultado)resposta).getVetor();

        if (resposta instanceof ComunicadoDeDesligamento)
            throw new Exception ("O servidor "+this+" foi desativado no meio do trabalho");

        throw new Exception ("Resposta inesperada para o mergeamento");
    }

    // avisa o servidor que terminamos e fecha a conexao
    public void encerrar ()
    {
        try
        {
            this.parceiro.receba (new PedidoParaSair());
            this.parceiro.adeus  ();
        }
        catch (Exception erro)
        {} // se ja caiu, tudo bem, a sessao acabou mesmo
    }

    public String toString ()
    {
        return (this.host+":"+this.porta);
    }
}
