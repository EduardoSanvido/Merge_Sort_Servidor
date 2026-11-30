# Relatório — Merge Sort Distribuído (2ª Atividade)

**Programação Paralela e Distribuída — Prof. André Carvalho**
**Grupo 01**
- Eduardo Sanvido Apolinário | 24013995
- Laura Nogueira Pereira | 24013968
- Nando Balzaneli Porzia | 24014674

---

## 1. Ideia geral

Na Atividade 1 a gente fez um merge sort paralelo: um programa só que quebrava
o vetor em faixas, ordenava cada faixa numa thread e depois juntava tudo de
duas em duas. Nesta atividade a gente pegou esse mesmo programa e separou ele
em duas partes, virando um sistema distribuído:

- A parte de **perguntar o tamanho do vetor** e **decidir digitar ou sortear**
  os valores saiu da `main` e foi para o programa **CLIENTE**.
- O que sobrou (a ordenação paralela em si) virou o programa **SERVIDOR**, que
  pode ser colocado em várias máquinas. Cada servidor recebe um pedaço do vetor
  e ordena esse pedaço usando os processadores da máquina dele, do mesmo jeito
  que a Atividade 1 fazia.

O cliente fala com vários servidores ao mesmo tempo (uma thread para cada um),
manda um pedaço para cada, e no final junta os pedaços pedindo o mergeamento
de volta aos servidores.

## 2. Como o vetor é dividido (proporcional ao poder da máquina)

O enunciado pede que os pedaços tenham tamanho proporcional ao poder
computacional de cada máquina. Para isso, antes de dividir, o cliente pergunta
a cada servidor quantos núcleos ele tem (mensagem `PedidoDePoderComputacional`,
respondida com `PoderComputacional`, que carrega o `availableProcessors()`
daquela máquina).

Com os números em mãos, o cliente divide o vetor na proporção dos núcleos.
Por exemplo, com três máquinas de 4, 2 e 2 núcleos (total 8), elas recebem
4/8, 2/8 e 2/8 do vetor. O último pedaço leva a sobra da divisão, para não
perder nenhum elemento (foi o mesmo jeito que o professor usou no Coordenador
do Somador Distribuído).

## 3. As fases do cliente

1. **Descobrir o poder** — conecta em cada servidor e pergunta os núcleos.
2. **Dividir** — monta um pedaço proporcional para cada servidor.
3. **Ordenar** — dispara uma thread (`OrdenadoraRemota`) por servidor; todas
   mandam o pedaço ao mesmo tempo e esperam ele voltar ordenado (`join`).
4. **Juntar** — com os pedaços ordenados, junta de duas em duas em rodadas,
   mandando `PedidoDeMergeamento` para os servidores. Cada rodada reduz pela
   metade a quantidade de partes, até sobrar uma só (o vetor final ordenado).
   É a mesma lógica das "juntadoras 2 a 2" da Atividade 1, só que agora quem
   junta são os servidores.

No fim o cliente avisa cada servidor que terminou (`PedidoParaSair`) e fecha a
conexão. Ele ainda roda uma ordenação sequencial local só para comparar o tempo
e confere se o resultado distribuído ficou mesmo ordenado (e se bate com o
sequencial).

## 4. O servidor (um cliente por vez)

- A `main` do `Servidor` inicia a thread `AceitadoraDeConexao` e fica esperando
  o comando **"desativar"** ser digitado para encerrar.
- A `AceitadoraDeConexao` aceita uma conexão, cria a `SupervisoraDeConexao`,
  inicia ela e **dá um `join`** nela. Por causa desse `join`, enquanto o cliente
  atual não terminar, o servidor **não aceita outro** — é o "um cliente por vez"
  que o enunciado pediu. Quando o cliente manda `PedidoParaSair`, a supervisora
  acaba, o `join` libera e o servidor volta a aceitar o próximo cliente.
- A `SupervisoraDeConexao` fica num laço atendendo os comunicados:
  - `PedidoDePoderComputacional` → responde `PoderComputacional`;
  - `PedidoDeOrdenacao` → ordena o pedaço em paralelo e responde `Resultado`;
  - `PedidoDeMergeamento` → junta duas partes e responde `Resultado`;
  - `PedidoParaSair` → encerra a conexão.

A ordenação paralela de dentro do servidor (`OrdenadorParalelo`, `WorkerOrdenador`,
`WorkerJuntador`, `Bloco`, `ListBlocos`) é o código da Atividade 1, só reorganizado
para o servidor poder chamar `OrdenadorParalelo.ordenar(pedaco)`.

## 5. Mensagens do protocolo (todas herdam de `Comunicado`)

| Mensagem | Quem manda | Para quê |
|---|---|---|
| `PedidoDePoderComputacional` | Cliente | perguntar os núcleos do servidor |
| `PoderComputacional` | Servidor | responder a quantidade de núcleos |
| `PedidoDeOrdenacao` | Cliente | mandar um pedaço para ordenar |
| `PedidoDeMergeamento` | Cliente | mandar duas partes para juntar |
| `Resultado` | Servidor | devolver o vetor pronto (ordenação ou mergeamento) |
| `PedidoParaSair` | Cliente | avisar que terminou de usar o servidor |
| `ComunicadoDeDesligamento` | Servidor | avisar que o servidor vai sair do ar |

A classe `Parceiro` (a que embrulha o socket e os streams) é a mesma dos
exemplos do professor.

## 6. Divisão do trabalho (cada um entregou uma parte)

**Nando Balzaneli — Protocolo de comunicação**
Desenhou as mensagens e o módulo de comunicação: `Comunicado`,
`PedidoDePoderComputacional`, `PoderComputacional`, `PedidoDeOrdenacao`,
`PedidoDeMergeamento`, `Resultado`, `PedidoParaSair`, `ComunicadoDeDesligamento`
e a classe `Parceiro`. Essas classes aparecem nas duas pastas (Servidor e
Cliente) porque as duas pontas precisam das mesmas classes para conseguir
trocar as mensagens — igual o professor faz nos exemplos dele.

**Eduardo Sanvido — Servidor**
`Servidor` (main + comando desativar), `AceitadoraDeConexao` (com o `join`),
`SupervisoraDeConexao` (atende os pedidos) e o motor de ordenação paralela
reaproveitado da Atividade 1 (`OrdenadorParalelo`, `WorkerOrdenador`,
`WorkerJuntador`, `Bloco`, `ListBlocos`).

**Laura Nogueira — Cliente**
`Cliente` (pergunta tamanho/preenchimento, divisão proporcional e orquestração
das fases), `ConversaComServidor` (conexão persistente com cada servidor),
`OrdenadoraRemota` e `MergeadoraRemota` (as threads que falam com os servidores
em paralelo) e a juntada final.

A classe `Teclado` é a utilitária fornecida pelo professor, usada nas duas pontas.

## 7. Observação sobre o tempo

Testando tudo numa máquina só, o tempo distribuído às vezes fica igual ou até
maior que o sequencial. Isso acontece porque o vetor é de `byte` (comparar é
muito barato) e mandar os pedaços pela rede (serializar e transmitir) acaba
custando mais do que a ordenação em si. O ganho de verdade aparece quando os
servidores estão em máquinas diferentes, cada uma com sua própria memória e
seus próprios núcleos trabalhando ao mesmo tempo. O que importa para esta
atividade é que o sistema distribui o trabalho corretamente e devolve o vetor
ordenado — e isso a gente conferiu no próprio cliente (ele checa se o resultado
está ordenado e se bate com o sequencial).
