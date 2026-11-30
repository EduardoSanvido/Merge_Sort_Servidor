import java.util.*;

/**
 * TRABALHO DE PROGRAMACAO PARALELA E DISTRIBUIDA - 2a ATIVIDADE
 * Prof. Andre Carvalho
 * GRUPO 01
 * - Eduardo Sanvido Apolinario | 24013995
 * - Laura Nogueira Pereira      | 24013968
 * - Nando Balzaneli Porzia      | 24014674
 *
 * Responsavel por este modulo (SERVIDOR): Eduardo Sanvido Apolinario
 *
 * O SERVIDOR e o que sobrou do programa da Atividade 1 depois que tiramos a
 * parte de perguntar o tamanho e preencher o vetor (isso foi para o CLIENTE).
 * Ele fica no ar esperando um cliente mandar um pedaco do vetor para ordenar
 * (em paralelo, usando os nucleos da maquina) ou duas partes para juntar.
 *
 * A main so inicia a AceitadoraDeConexao e fica esperando o comando
 * "desativar" ser digitado para encerrar o servidor.
 */
public class Servidor
{
    public static String PORTA_PADRAO = "3001";

    public static void main (String[] args)
    {
        if (args.length>1)
        {
            System.err.println ("Uso esperado: java Servidor [PORTA]\n");
            return;
        }

        String porta = Servidor.PORTA_PADRAO;

        if (args.length==1)
            porta = args[0];

        // lista dos clientes conectados no momento (na pratica, no maximo um,
        // porque atendemos um por vez). Serve para avisa-lo no "desativar".
        ArrayList<Parceiro> usuarios = new ArrayList<Parceiro>();

        AceitadoraDeConexao aceitadoraDeConexao=null;
        try
        {
            aceitadoraDeConexao = new AceitadoraDeConexao (porta, usuarios);
            aceitadoraDeConexao.start();
        }
        catch (Exception erro)
        {
            System.err.println ("Escolha uma porta apropriada e liberada para uso!\n");
            return;
        }

        int nucleos = Runtime.getRuntime().availableProcessors();
        System.out.println ("=========================================================");
        System.out.println ("  SERVIDOR DE ORDENACAO ATIVO na porta "+porta);
        System.out.println ("  Nucleos disponiveis nesta maquina: "+nucleos);
        System.out.println ("=========================================================");
        System.out.println ("Para encerrar, digite o comando \"desativar\".\n");

        for(;;)
        {
            System.out.print ("> ");

            String comando=null;
            try
            {
                comando = Teclado.getUmString();
            }
            catch (Exception erro) {}

            if (comando!=null && comando.toLowerCase().equals("desativar"))
            {
                // avisa quem estiver conectado que o servidor vai cair
                synchronized (usuarios)
                {
                    ComunicadoDeDesligamento aviso = new ComunicadoDeDesligamento();

                    for (Parceiro usuario:usuarios)
                    {
                        try
                        {
                            usuario.receba (aviso);
                            usuario.adeus  ();
                        }
                        catch (Exception erro) {}
                    }
                }

                System.out.println ("O servidor foi desativado!\n");
                System.exit(0);
            }
            else
                System.err.println ("Comando invalido! (use \"desativar\")\n");
        }
    }
}
