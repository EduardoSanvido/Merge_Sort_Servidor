import java.util.*;

/**
 * TRABALHO DE PROGRAMACAO PARALELA E DISTRIBUIDA - 2a ATIVIDADE
 * Prof. Andre Carvalho
 * GRUPO 01
 * - Eduardo Sanvido Apolinario | 24013995
 * - Laura Nogueira Pereira      | 24013968
 * - Nando Balzaneli Porzia      | 24014674
 *
 * Responsavel por este modulo (CLIENTE): Laura Nogueira Pereira
 *
 * O CLIENTE ficou com a parte que saiu da main da Atividade 1: perguntar o
 * tamanho do vetor e se e para digitar ou sortear os valores. Depois ele:
 *   1) pergunta a cada servidor quantos nucleos ele tem;
 *   2) divide o vetor em pedacos PROPORCIONAIS a esse poder;
 *   3) manda cada pedaco para um servidor ordenar (todos ao mesmo tempo);
 *   4) junta os pedacos ordenados de volta (pedindo o mergeamento aos
 *      servidores, de duas em duas partes, em rodadas).
 *
 * Os servidores sao informados na linha de comando como host:porta, exemplo:
 *   java Cliente localhost:3001 localhost:3002 localhost:3003
 */
public class Cliente
{
    public static void main (String[] args)
    {
        System.out.println ("=========================================================");
        System.out.println ("        CLIENTE - MERGE SORT DISTRIBUIDO (GRUPO 01)       ");
        System.out.println ("=========================================================");

        if (args.length < 1)
        {
            System.err.println ("Uso esperado: java Cliente host:porta [host:porta ...]");
            System.err.println ("Exemplo:      java Cliente localhost:3001 localhost:3002\n");
            return;
        }

        // ---- lê os servidores passados na linha de comando ----
        int quantosServidores = args.length;
        ConversaComServidor[] conversas = new ConversaComServidor[quantosServidores];
        try
        {
            for (int i=0; i<quantosServidores; i++)
            {
                String[] hostEPorta = args[i].split(":");
                if (hostEPorta.length != 2)
                    throw new Exception();
                conversas[i] = new ConversaComServidor (hostEPorta[0],
                                                        Integer.parseInt(hostEPorta[1]));
            }
        }
        catch (Exception erro)
        {
            System.err.println ("Informe cada servidor no formato host:porta!\n");
            return;
        }

        // ---- pergunta o tamanho do vetor (parte que veio da Atividade 1) ----
        int tamanho = 0;
        System.out.print ("\nDigite o tamanho do vetor (ex: 10000000): ");
        try
        {
            tamanho = Teclado.getUmInt();
            if (tamanho < 1) throw new Exception();
        }
        catch (Exception erro)
        {
            System.err.println ("Tamanho invalido!\n");
            return;
        }

        byte[] vetorOriginal = new byte[tamanho];

        // ---- pergunta como preencher (manual ou aleatorio) ----
        System.out.println ("\nForma de preenchimento do vetor:");
        System.out.println ("1 - Preenchimento Manual");
        System.out.println ("2 - Preenchimento Automatico (Aleatorio)");
        System.out.print   ("Escolha (1 ou 2): ");

        int opc = 2;
        try
        {
            opc = Teclado.getUmInt();
        }
        catch (Exception erro) {}

        if (opc == 1)
        {
            System.out.println ("Digite os valores (byte, de -128 a 127):");
            for (int i=0; i<tamanho; i++)
            {
                System.out.print ("Elemento ["+i+"]: ");
                try
                {
                    vetorOriginal[i] = Teclado.getUmByte();
                }
                catch (Exception erro)
                {
                    System.err.println ("Valor invalido, assumindo 0.");
                    vetorOriginal[i] = 0;
                }
            }
        }
        else
        {
            System.out.println ("[LOG] Preenchendo o vetor com bytes aleatorios...");
            new Random().nextBytes (vetorOriginal);
            System.out.println ("[LOG] Vetor preenchido.");
        }

        // =====================================================================
        // FASE 1: conectar e descobrir o poder de cada servidor
        // =====================================================================
        System.out.println ("\n[FASE 1] Conectando nos servidores e medindo o poder de cada um...");
        int[] nucleos = new int[quantosServidores];
        try
        {
            for (int i=0; i<quantosServidores; i++)
            {
                conversas[i].conectar ();
                nucleos[i] = conversas[i].perguntarPoder ();
                System.out.println ("  "+conversas[i]+" -> "+nucleos[i]+" nucleo(s)");
            }
        }
        catch (Exception erro)
        {
            System.err.println ("Nao consegui falar com algum servidor: "+erro.getMessage());
            System.err.println ("Confira se todos os servidores estao no ar.\n");
            return;
        }

        // =====================================================================
        // FASE 2: dividir o vetor em pedacos proporcionais ao poder
        // =====================================================================
        System.out.println ("\n[FASE 2] Dividindo o vetor proporcionalmente ao poder de cada maquina...");
        byte[][] pedacos = dividirProporcional (vetorOriginal, nucleos);
        for (int i=0; i<quantosServidores; i++)
            System.out.println ("  "+conversas[i]+" vai receber "+pedacos[i].length+" elementos.");

        // =====================================================================
        // FASE 3: mandar cada pedaco para um servidor ordenar (em paralelo)
        // =====================================================================
        System.out.println ("\n[FASE 3] Mandando os pedacos para ordenar (todos ao mesmo tempo)...");
        long inicioDistribuido = System.currentTimeMillis();

        OrdenadoraRemota[] ordenadoras = new OrdenadoraRemota[quantosServidores];
        for (int i=0; i<quantosServidores; i++)
        {
            ordenadoras[i] = new OrdenadoraRemota (conversas[i], pedacos[i]);
            ordenadoras[i].start();
        }

        // junta os pedacos ordenados que voltaram (descartando os vazios)
        List<byte[]> partesOrdenadas = new ArrayList<byte[]>();
        for (int i=0; i<quantosServidores; i++)
        {
            try
            {
                ordenadoras[i].join();
            }
            catch (InterruptedException erro) {}

            if (!ordenadoras[i].deuCerto())
            {
                System.err.println ("\nUm servidor falhou na ordenacao; o resultado ficaria incompleto!\n");
                encerrarTodos (conversas);
                return;
            }

            byte[] parte = ordenadoras[i].getResultado();
            if (parte.length > 0)
                partesOrdenadas.add (parte);
        }

        // =====================================================================
        // FASE 4: juntar os pedacos ordenados, de duas em duas, em rodadas
        //         (quem junta sao os servidores, via PedidoDeMergeamento)
        // =====================================================================
        System.out.println ("\n[FASE 4] Juntando os pedacos ordenados (mergeamento distribuido)...");

        int rodada = 1;
        while (partesOrdenadas.size() > 1)
        {
            System.out.println ("--- Rodada de merge #"+rodada+" ("+partesOrdenadas.size()+" partes) ---");
            List<MergeadoraRemota> mergeadoras = new ArrayList<MergeadoraRemota>();

            int usados = 0;
            int i = 0;
            for (; i+1 < partesOrdenadas.size(); i += 2)
            {
                // cada merge da rodada vai para um servidor diferente
                ConversaComServidor servidor = conversas[usados % quantosServidores];
                usados++;

                MergeadoraRemota m =
                new MergeadoraRemota (servidor, partesOrdenadas.get(i), partesOrdenadas.get(i+1));
                mergeadoras.add (m);
                m.start();
            }

            // se sobrou uma parte sem par, ela passa direto para a proxima rodada
            byte[] sobra = null;
            if (i < partesOrdenadas.size())
                sobra = partesOrdenadas.get(i);

            List<byte[]> proximas = new ArrayList<byte[]>();
            for (MergeadoraRemota m : mergeadoras)
            {
                try
                {
                    m.join();
                }
                catch (InterruptedException erro) {}

                if (!m.deuCerto())
                {
                    System.err.println ("\nUm servidor falhou no mergeamento; nao da para terminar!\n");
                    encerrarTodos (conversas);
                    return;
                }
                proximas.add (m.getResultado());
            }
            if (sobra != null)
                proximas.add (sobra);

            partesOrdenadas = proximas;
            rodada++;
        }

        long fimDistribuido = System.currentTimeMillis();
        double tempoDistribuido = (fimDistribuido - inicioDistribuido) / 1000.0;

        byte[] vetorOrdenado = partesOrdenadas.isEmpty() ? new byte[0] : partesOrdenadas.get(0);

        // ---- terminamos de usar os servidores: avisa e fecha ----
        encerrarTodos (conversas);

        // =====================================================================
        // COMPARATIVO: ordenacao sequencial local (so para medir o ganho)
        // =====================================================================
        System.out.println ("\n[EXTRA] Rodando a ordenacao sequencial local so para comparar o tempo...");
        byte[] vetorSequencial = vetorOriginal.clone();
        long inicioSeq = System.currentTimeMillis();
        mergeSortSequencial (vetorSequencial, 0, vetorSequencial.length - 1);
        long fimSeq = System.currentTimeMillis();
        double tempoSequencial = (fimSeq - inicioSeq) / 1000.0;

        // =====================================================================
        // RESULTADOS
        // =====================================================================
        boolean ordenado = estaOrdenado (vetorOrdenado);
        boolean confere  = Arrays.equals (vetorOrdenado, vetorSequencial);

        System.out.println ("\n=========================================================");
        System.out.println ("                        RESULTADOS                         ");
        System.out.println ("=========================================================");
        System.out.printf  ("Tamanho do Vetor: %,d elementos%n", tamanho);
        System.out.printf  ("Servidores usados: %d%n", quantosServidores);
        System.out.printf  ("Tempo Sequencial (local):     %.4f segundos%n", tempoSequencial);
        System.out.printf  ("Tempo Distribuido (servidores): %.4f segundos%n", tempoDistribuido);
        if (tempoDistribuido > 0)
            System.out.printf ("Aceleracao (Speedup): %.2fx%n", (tempoSequencial / tempoDistribuido));
        System.out.println ("Vetor realmente ordenado? " + (ordenado ? "SIM" : "NAO"));
        System.out.println ("Bate com a ordenacao sequencial? " + (confere ? "SIM" : "NAO"));

        // ---- exibir o vetor ordenado (igual a Atividade 1) ----
        System.out.println ("\nExibicao do vetor ordenado:");
        System.out.println ("1 - Imprimir vetor COMPLETO");
        System.out.println ("2 - Imprimir APENAS UMA PARTE");
        System.out.println ("3 - Sair");
        System.out.print   ("Escolha: ");

        int opcImp = 3;
        try
        {
            opcImp = Teclado.getUmInt();
        }
        catch (Exception erro) {}

        if (opcImp == 1)
        {
            imprimirVetor (vetorOrdenado, vetorOrdenado.length);
        }
        else if (opcImp == 2)
        {
            System.out.print ("Quantos elementos da frente deseja exibir? ");
            int limite = 0;
            try
            {
                limite = Teclado.getUmInt();
            }
            catch (Exception erro) {}
            imprimirVetor (vetorOrdenado, limite);
        }

        System.out.println ("\n[CLIENTE] Programa finalizado com sucesso!");
    }

    // ---------------------------------------------------------------------
    // Divide o vetor em pedacos proporcionais ao numero de nucleos de cada
    // servidor. O ultimo pedaco leva o que sobrar da divisao (mesma ideia
    // que o professor usou no Coordenador do Somador Distribuido).
    // ---------------------------------------------------------------------
    private static byte[][] dividirProporcional (byte[] vetor, int[] nucleos)
    {
        int quantos = nucleos.length;
        int somaNucleos = 0;
        for (int n : nucleos)
            somaNucleos += n;

        byte[][] pedacos = new byte[quantos][];
        int inicio = 0;

        for (int i=0; i<quantos; i++)
        {
            int tam;
            if (i == quantos - 1)
                tam = vetor.length - inicio;              // o ultimo leva o resto
            else
                tam = (int)((long) vetor.length * nucleos[i] / somaNucleos);

            pedacos[i] = Arrays.copyOfRange (vetor, inicio, inicio + tam);
            inicio += tam;
        }
        return pedacos;
    }

    // avisa todos os servidores que terminamos e fecha as conexoes
    private static void encerrarTodos (ConversaComServidor[] conversas)
    {
        for (ConversaComServidor c : conversas)
            if (c != null)
                c.encerrar ();
    }

    // confere se o vetor ficou mesmo em ordem crescente
    private static boolean estaOrdenado (byte[] vetor)
    {
        for (int i=1; i<vetor.length; i++)
            if (vetor[i-1] > vetor[i])
                return false;
        return true;
    }

    // merge sort sequencial comum, so para o comparativo de tempo
    private static void mergeSortSequencial (byte[] vetor, int esq, int dir)
    {
        if (esq < dir)
        {
            int meio = esq + (dir - esq) / 2;
            mergeSortSequencial (vetor, esq, meio);
            mergeSortSequencial (vetor, meio + 1, dir);
            intercalarSeq (vetor, esq, meio, dir);
        }
    }

    private static void intercalarSeq (byte[] vetor, int esq, int meio, int dir)
    {
        int n1 = meio - esq + 1;
        int n2 = dir - meio;

        byte[] L = new byte[n1];
        byte[] R = new byte[n2];

        System.arraycopy (vetor, esq,      L, 0, n1);
        System.arraycopy (vetor, meio + 1, R, 0, n2);

        int i = 0, j = 0, k = esq;
        while (i < n1 && j < n2)
        {
            if (L[i] <= R[j]) vetor[k++] = L[i++];
            else              vetor[k++] = R[j++];
        }
        while (i < n1) vetor[k++] = L[i++];
        while (j < n2) vetor[k++] = R[j++];
    }

    private static void imprimirVetor (byte[] vetor, int limite)
    {
        int qtd = Math.min (vetor.length, limite);
        System.out.print ("[ ");
        for (int i=0; i<qtd; i++)
            System.out.print (vetor[i] + (i < qtd - 1 ? ", " : ""));
        if (limite < vetor.length)
            System.out.print (", ... (" + (vetor.length - limite) + " elementos restantes)");
        System.out.println (" ]");
    }
}
