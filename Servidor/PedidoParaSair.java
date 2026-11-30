// O cliente manda este comunicado quando termina de usar o servidor.
// E ele que libera o servidor para atender um proximo cliente (por isso
// o servidor fica preso no join ate receber isto ou a conexao cair).
public class PedidoParaSair extends Comunicado
{
    private static final long serialVersionUID = 1L;
}
