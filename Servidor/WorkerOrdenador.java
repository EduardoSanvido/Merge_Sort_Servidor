// Thread ordenadora da Atividade 1. Cada uma ordena, sozinha, a sua faixa
// [inicio..fim] do vetor usando merge sort recursivo. Varias delas rodam ao
// mesmo tempo, uma por nucleo da maquina do servidor.
public class WorkerOrdenador extends Thread
{
    private final byte[] vetor;
    private final int    inicio;
    private final int    fim;
    private final int    idThread;

    public WorkerOrdenador (byte[] vetor, int inicio, int fim, int idThread)
    {
        super ("Thread-Ordenadora-" + idThread);
        this.vetor    = vetor;
        this.inicio   = inicio;
        this.fim      = fim;
        this.idThread = idThread;
    }

    public void run ()
    {
        try
        {
            mergeSort (this.inicio, this.fim);
        }
        catch (Exception e) {}
    }

    private void mergeSort (int esq, int dir)
    {
        if (esq < dir)
        {
            int meio = esq + (dir - esq) / 2;
            mergeSort (esq, meio);
            mergeSort (meio + 1, dir);
            intercalar (esq, meio, dir);
        }
    }

    private void intercalar (int esq, int meio, int dir)
    {
        int n1 = meio - esq + 1;
        int n2 = dir - meio;

        byte[] L = new byte[n1];
        byte[] R = new byte[n2];

        System.arraycopy (this.vetor, esq,      L, 0, n1);
        System.arraycopy (this.vetor, meio + 1, R, 0, n2);

        int i = 0, j = 0, k = esq;

        while (i < n1 && j < n2)
        {
            if (L[i] <= R[j])
                this.vetor[k++] = L[i++];
            else
                this.vetor[k++] = R[j++];
        }

        while (i < n1) this.vetor[k++] = L[i++];
        while (j < n2) this.vetor[k++] = R[j++];
    }
}
