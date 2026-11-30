// Thread juntadora (mergiadora) da Atividade 1. Depois que as faixas estao
// ordenadas, estas threads juntam as faixas de duas em duas. Esta recebe a
// faixa [inicio..meio] (ja ordenada) e a faixa [meio+1..fim] (ja ordenada)
// e intercala as duas em uma faixa unica ordenada.
public class WorkerJuntador extends Thread
{
    private final byte[] vetor;
    private final int    inicio;
    private final int    meio;
    private final int    fim;
    private final int    idThread;

    public WorkerJuntador (byte[] vetor, int inicio, int meio, int fim, int idThread)
    {
        super ("Thread-Juntadora-" + idThread);
        this.vetor    = vetor;
        this.inicio   = inicio;
        this.meio     = meio;
        this.fim      = fim;
        this.idThread = idThread;
    }

    public void run ()
    {
        try
        {
            intercalar ();
        }
        catch (Exception e) {}
    }

    private void intercalar ()
    {
        int n1 = this.meio - this.inicio + 1;
        int n2 = this.fim - this.meio;

        byte[] L = new byte[n1];
        byte[] R = new byte[n2];

        System.arraycopy (this.vetor, this.inicio,   L, 0, n1);
        System.arraycopy (this.vetor, this.meio + 1, R, 0, n2);

        int i = 0, j = 0, k = this.inicio;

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
