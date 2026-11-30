// Representa uma faixa [inicio..fim] do vetor. Mesma classe que usamos na
// Atividade 1 para marcar onde cada thread trabalha.
public class Bloco
{
    public int inicio;
    public int fim;

    public Bloco (int inicio, int fim)
    {
        this.inicio = inicio;
        this.fim    = fim;
    }
}
