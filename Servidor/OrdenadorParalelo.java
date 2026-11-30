import java.util.List;
import java.util.ArrayList;

// Esta classe concentra a logica de ordenacao paralela da Atividade 1.
// Na Atividade 1 isso tudo ficava dentro da main; aqui a gente juntou em
// um lugar so para o servidor poder chamar "OrdenadorParalelo.ordenar(pedaco)"
// quando chega um PedidoDeOrdenacao.
//
// A ideia e a mesma de antes:
//   1) quebra o pedaco em faixas (uma por nucleo, menos um para a main);
//   2) dispara uma Thread ordenadora por faixa e espera todas (join);
//   3) junta as faixas de duas em duas, em rodadas, usando Threads juntadoras.
public class OrdenadorParalelo
{
    // Ordena o vetor recebido (no proprio vetor) usando os nucleos da maquina.
    public static byte[] ordenar (byte[] vetor)
    {
        int tamanho = vetor.length;

        // pedaco vazio ou de 1 elemento ja esta ordenado
        if (tamanho <= 1)
            return vetor;

        int numProcessadores     = Runtime.getRuntime().availableProcessors();
        int numThreadsOrdenadoras = Math.max (1, numProcessadores - 1);

        // nao adianta ter mais threads do que elementos
        if (numThreadsOrdenadoras > tamanho)
            numThreadsOrdenadoras = tamanho;

        List<Bloco> blocos = new ListBlocos(numThreadsOrdenadoras, tamanho).gerarBlocos();

        // ---- FASE 1: ordenar cada faixa em paralelo ----
        WorkerOrdenador[] ordenadoras = new WorkerOrdenador[numThreadsOrdenadoras];
        for (int i=0; i<numThreadsOrdenadoras; i++)
        {
            Bloco b = blocos.get(i);
            ordenadoras[i] = new WorkerOrdenador (vetor, b.inicio, b.fim, i + 1);
            ordenadoras[i].start();
        }

        for (int i=0; i<numThreadsOrdenadoras; i++)
        {
            try
            {
                ordenadoras[i].join();
            }
            catch (InterruptedException e) {}
        }

        // ---- FASE 2: juntar as faixas de duas em duas, em rodadas ----
        List<Bloco> blocosAtuais = blocos;
        int idJuntador = 1;

        while (blocosAtuais.size() > 1)
        {
            List<Bloco>          proximos   = new ArrayList<Bloco>();
            List<WorkerJuntador> juntadoras = new ArrayList<WorkerJuntador>();

            for (int i=0; i<blocosAtuais.size(); i += 2)
            {
                if (i + 1 < blocosAtuais.size())
                {
                    Bloco b1 = blocosAtuais.get(i);
                    Bloco b2 = blocosAtuais.get(i + 1);

                    WorkerJuntador j =
                    new WorkerJuntador (vetor, b1.inicio, b1.fim, b2.fim, idJuntador++);
                    juntadoras.add (j);
                    j.start();

                    proximos.add (new Bloco(b1.inicio, b2.fim));
                }
                else
                {
                    // bloco sobrando (numero impar), passa direto para a proxima rodada
                    proximos.add (blocosAtuais.get(i));
                }
            }

            for (WorkerJuntador j : juntadoras)
            {
                try
                {
                    j.join();
                }
                catch (InterruptedException e) {}
            }

            blocosAtuais = proximos;
        }

        return vetor;
    }

    // Intercala duas partes que JA ESTAO ordenadas em uma unica parte
    // ordenada. E o que o servidor faz quando chega um PedidoDeMergeamento.
    // Juntar duas listas ordenadas e naturalmente sequencial (percorre as
    // duas uma vez so), entao aqui nao usamos varias threads.
    public static byte[] intercalar (byte[] a, byte[] b)
    {
        byte[] resultado = new byte[a.length + b.length];

        int i = 0, j = 0, k = 0;

        while (i < a.length && j < b.length)
        {
            if (a[i] <= b[j])
                resultado[k++] = a[i++];
            else
                resultado[k++] = b[j++];
        }

        while (i < a.length) resultado[k++] = a[i++];
        while (j < b.length) resultado[k++] = b[j++];

        return resultado;
    }
}
