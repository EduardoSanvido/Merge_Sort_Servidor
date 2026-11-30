import java.util.ArrayList;
import java.util.List;

// Divide um vetor de tamanho "tamTotal" em "nPartes" faixas quase iguais.
// Igual a Atividade 1: as primeiras faixas ficam com 1 elemento a mais
// quando a divisao nao e exata (o resto vai sendo distribuido).
public class ListBlocos
{
    private int nPartes;
    private int tamTotal;

    public ListBlocos (int nPartes, int tamTotal)
    {
        this.nPartes  = nPartes;
        this.tamTotal = tamTotal;
    }

    public List<Bloco> gerarBlocos ()
    {
        List<Bloco> res = new ArrayList<Bloco>();
        int tamanhoBase = this.tamTotal / this.nPartes;
        int resto       = this.tamTotal % this.nPartes;

        int inicio = 0;
        for (int i=0; i<this.nPartes; i++)
        {
            int tamanhoAtual = tamanhoBase + (i < resto ? 1 : 0);
            int fim = inicio + tamanhoAtual - 1;
            res.add (new Bloco(inicio, fim));
            inicio = fim + 1;
        }
        return res;
    }
}
