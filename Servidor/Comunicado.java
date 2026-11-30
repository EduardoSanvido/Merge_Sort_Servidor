import java.io.*;

// Classe base de todas as mensagens que trafegam entre o CLIENTE e o SERVIDOR.
// Toda mensagem do nosso protocolo herda daqui (exatamente como o professor
// mostrou no Fazedor de Continhas). Precisa ser Serializable para poder ser
// mandada pelo socket com ObjectOutputStream.
public class Comunicado implements Serializable, Cloneable
{
    private static final long serialVersionUID = 1L;
}
