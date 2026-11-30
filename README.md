# Merge Sort Distribuído

**2ª Atividade de Programação Paralela e Distribuída** — Prof. André Carvalho
**Grupo 01:** Eduardo Sanvido Apolinário, Laura Nogueira Pereira e Nando Balzaneli Porzia

O merge sort paralelo da Atividade 1, transformado num sistema **cliente-servidor distribuído** em Java puro (sockets + serialização de objetos). O cliente divide um vetor entre vários servidores, cada servidor ordena o seu pedaço usando todos os núcleos da própria máquina e, no fim, os servidores juntam as partes ordenadas até sobrar um único vetor.

---

## Sumário

- [Como funciona](#como-funciona)
- [Pré-requisitos](#pré-requisitos)
- [Início rápido](#início-rápido)
- [Compilar](#compilar)
- [Executar](#executar)
- [Rodando em 3 notebooks](#rodando-em-3-notebooks)
- [Exemplo de execução](#exemplo-de-execução)
- [Protocolo de mensagens](#protocolo-de-mensagens)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Observação sobre o tempo](#observação-sobre-o-tempo)
- [Problemas comuns](#problemas-comuns)
- [Equipe](#equipe)

---

## Como funciona

```
                         ┌──────────────────────────┐
                         │         CLIENTE          │
                         │ lê tamanho e valores     │
                         │ divide proporcionalmente │
                         └─────┬──────────┬─────────┘
          1 thread por servidor│          │(OrdenadoraRemota / MergeadoraRemota)
                 ┌─────────────┘          └─────────────┐
                 ▼                                      ▼
     ┌───────────────────────┐              ┌───────────────────────┐
     │ SERVIDOR (porta 3001) │     ...      │ SERVIDOR (porta 300N) │
     │ ordena o pedaço com   │              │ ordena o pedaço com   │
     │ threads (1 por núcleo)│              │ threads (1 por núcleo)│
     └───────────────────────┘              └───────────────────────┘
```

O cliente executa quatro fases:

1. **Descobrir o poder:** conecta em cada servidor e pergunta quantos núcleos a máquina tem (`availableProcessors()`).
2. **Dividir:** quebra o vetor em pedaços **proporcionais aos núcleos**. Com máquinas de 4, 2 e 2 núcleos, elas recebem 4/8, 2/8 e 2/8 do vetor; o último pedaço leva a sobra da divisão.
3. **Ordenar:** dispara uma thread por servidor e envia todos os pedaços ao mesmo tempo. Cada servidor ordena o seu em paralelo, com o motor da Atividade 1 (uma thread por núcleo, menos uma, e depois junção das faixas de duas em duas).
4. **Juntar:** os pedaços ordenados são intercalados de dois em dois, em rodadas, e cada intercalação da rodada vai para um servidor diferente. Cada rodada reduz as partes pela metade até sobrar uma só.

No final, o cliente avisa os servidores que terminou, roda um merge sort **sequencial local** só para comparar o tempo, mostra o speedup e confere se o resultado distribuído está ordenado e bate com o sequencial.

Cada servidor atende **um cliente por vez**: a thread que aceita conexões dá `join` na thread que atende o cliente atual, então o próximo só é aceito quando o atual manda `PedidoParaSair`.

O relatório completo, com as decisões de projeto e a divisão do trabalho, está em [RELATORIO.md](RELATORIO.md).

---

## Pré-requisitos

- **JDK** (com o `javac`) instalado e no `PATH`. Confira com:

  ```bash
  java -version
  javac -version
  ```

  O código só usa a biblioteca padrão e compila em qualquer JDK recente. Os `.class` que já estão no repositório foram gerados com o **Java 25**. Se o seu Java for mais antigo, recompile (veja [Compilar](#compilar)).
- Para rodar em **várias máquinas**: todas na mesma rede e com a porta do servidor liberada no firewall.

Não há dependências externas, Maven nem Gradle.

---

## Início rápido

Tudo numa máquina só, com dois servidores. Use **três terminais**, todos na raiz do projeto:

```bash
# Terminal 1
cd Servidor && javac *.java && java Servidor 3001

# Terminal 2
cd Servidor && java Servidor 3002

# Terminal 3
cd Cliente && javac *.java && java Cliente localhost:3001 localhost:3002
```

No cliente, digite o tamanho do vetor (por exemplo `1000000`) e escolha `2` para preencher com valores aleatórios.

---

## Compilar

Compile cada pasta separadamente, porque o cliente e o servidor são programas independentes, cada um com a sua cópia das classes do protocolo:

```bash
cd Servidor
javac *.java
cd ..

cd Cliente
javac *.java
cd ..
```

Os `.class` ficam na própria pasta, ao lado dos `.java`.

---

## Executar

### 1. Subir os servidores

Suba um servidor por terminal (ou por máquina). O único argumento é a porta, que é opcional (padrão `3001`):

```bash
cd Servidor
java Servidor 3001
```

O servidor mostra a porta e quantos núcleos a máquina tem, e fica esperando clientes:

```
=========================================================
  SERVIDOR DE ORDENACAO ATIVO na porta 3001
  Nucleos disponiveis nesta maquina: 10
=========================================================
Para encerrar, digite o comando "desativar".
```

Na mesma máquina, cada servidor precisa de uma porta diferente (`3001`, `3002`, `3003`...). Em máquinas diferentes, todos podem usar a mesma porta.

**Para desligar** um servidor, digite `desativar` no terminal dele. Se houver um cliente conectado, ele recebe um `ComunicadoDeDesligamento` antes da conexão cair.

### 2. Rodar o cliente

Passe todos os servidores no formato `host:porta`, separados por espaço:

```bash
cd Cliente
java Cliente localhost:3001 localhost:3002 localhost:3003
```

Em máquinas diferentes, use o IP de cada servidor:

```bash
java Cliente 192.168.0.10:3001 192.168.0.11:3001 192.168.0.12:3001
```

Para descobrir o IP da máquina: `ipconfig` (Windows), `ipconfig getifaddr en0` (macOS) ou `hostname -I` (Linux).

O cliente pergunta:

| Pergunta | Resposta |
| --- | --- |
| Tamanho do vetor | Inteiro maior que zero, por exemplo `10000000` |
| Forma de preenchimento | `1` para digitar cada valor (bytes de -128 a 127) ou `2` para sortear |
| Exibição do resultado | `1` imprime o vetor inteiro, `2` imprime só os primeiros N elementos, `3` sai |

Para vetores grandes, use sempre o preenchimento aleatório (`2`) e não imprima o vetor completo.

---

## Rodando em 3 notebooks

Roteiro para a apresentação, com três notebooks na mesma rede Wi-Fi.

| Notebook | O que roda |
| --- | --- |
| A | `Servidor 3001` **e** o `Cliente` (em outro terminal) |
| B | `Servidor 3001` |
| C | `Servidor 3001` |

Assim os três notebooks ordenam. Como cada servidor está numa máquina diferente, todos podem usar a mesma porta.

**1. Pegar o código e recompilar em cada notebook.** Os `.class` do repositório podem ser de um Java mais novo que o seu:

```bash
git clone https://github.com/EduardoSanvido/Merge_Sort_Servidor.git
cd Merge_Sort_Servidor/Servidor && javac *.java
cd ../Cliente && javac *.java      # só no notebook A
```

As classes do protocolo declaram `serialVersionUID`, então notebooks com versões diferentes do JDK conseguem trocar mensagens normalmente.

**2. Descobrir o IP de cada notebook:**

- macOS: `ipconfig getifaddr en0`
- Windows: `ipconfig` (procure o "Endereço IPv4" do adaptador Wi-Fi)
- Linux: `hostname -I`

**3. Subir o servidor nos três notebooks:**

```bash
cd Servidor
java -Xmx2g Servidor 3001
```

- **macOS:** quando aparecer "Permitir conexões de entrada para java?", clique em **Permitir**.
- **Windows:** no aviso do Firewall do Windows Defender, marque também **Redes públicas**, porque o Wi-Fi da faculdade costuma ser classificado como rede pública.

**4. Testar a conexão a partir do notebook A**, para cada IP:

```bash
nc -vz 192.168.0.11 3001                       # macOS/Linux
Test-NetConnection 192.168.0.11 -Port 3001     # Windows (PowerShell)
```

**5. Rodar o cliente no notebook A:**

```bash
cd Cliente
java -Xmx2g Cliente localhost:3001 192.168.0.11:3001 192.168.0.12:3001
```

Use um vetor grande, como `50000000`, com preenchimento aleatório (`2`). Com vetores pequenos o custo da rede domina e o speedup fica abaixo de 1.

> **Plano B:** muitas redes de faculdade usam *isolamento de clientes*, em que os aparelhos acessam a internet mas não enxergam uns aos outros. Se o teste do passo 4 falhar com o firewall liberado, ligue o **hotspot de um celular** e conecte os três notebooks nele. Os IPs mudam, então repita o passo 2.

---

## Exemplo de execução

Dois servidores locais e um vetor de 1.000.000 de elementos:

```
[FASE 1] Conectando nos servidores e medindo o poder de cada um...
  localhost:3001 -> 10 nucleo(s)
  localhost:3002 -> 10 nucleo(s)

[FASE 2] Dividindo o vetor proporcionalmente ao poder de cada maquina...
  localhost:3001 vai receber 500000 elementos.
  localhost:3002 vai receber 500000 elementos.

[FASE 3] Mandando os pedacos para ordenar (todos ao mesmo tempo)...
  -> Mandando 500000 elementos para localhost:3001 ordenar...
  -> Mandando 500000 elementos para localhost:3002 ordenar...
  <- localhost:3002 devolveu o pedaco ordenado.
  <- localhost:3001 devolveu o pedaco ordenado.

[FASE 4] Juntando os pedacos ordenados (mergeamento distribuido)...
--- Rodada de merge #1 (2 partes) ---
  -> Pedindo para localhost:3001 juntar 500000 + 500000 elementos...
  <- localhost:3001 devolveu a parte juntada.

=========================================================
                        RESULTADOS
=========================================================
Tamanho do Vetor: 1,000,000 elementos
Servidores usados: 2
Tempo Sequencial (local):     0.0550 segundos
Tempo Distribuido (servidores): 0.0640 segundos
Aceleracao (Speedup): 0.86x
Vetor realmente ordenado? SIM
Bate com a ordenacao sequencial? SIM
```

E no terminal do servidor:

```
[SERVIDOR] Perguntaram meu poder: 10 nucleo(s).
[SERVIDOR] Pedido de ordenacao: ordenar pedaco de 500000 elementos
[SERVIDOR] Ordenacao pronta em 41 ms.
[SERVIDOR] Pedido de mergeamento: juntar 500000 + 500000 elementos
[SERVIDOR] Mergeamento pronto em 7 ms.
[SERVIDOR] O cliente encerrou o uso. Pronto para o proximo.
```

---

## Protocolo de mensagens

Toda mensagem herda de `Comunicado` (que é `Serializable`) e trafega por `ObjectOutputStream`/`ObjectInputStream`, encapsulados na classe `Parceiro`.

| Mensagem | Quem envia | Para quê | Resposta |
| --- | --- | --- | --- |
| `PedidoDePoderComputacional` | Cliente | Perguntar os núcleos do servidor | `PoderComputacional` |
| `PoderComputacional` | Servidor | Informar a quantidade de núcleos | — |
| `PedidoDeOrdenacao` | Cliente | Enviar um pedaço para ordenar | `Resultado` |
| `PedidoDeMergeamento` | Cliente | Enviar duas partes ordenadas para intercalar | `Resultado` |
| `Resultado` | Servidor | Devolver o vetor pronto | — |
| `PedidoParaSair` | Cliente | Encerrar a sessão com o servidor | — |
| `ComunicadoDeDesligamento` | Servidor | Avisar que o servidor vai sair do ar | — |

As classes do protocolo estão **duplicadas** nas pastas `Cliente/` e `Servidor/` de propósito: as duas pontas precisam da mesma classe para desserializar as mensagens. Se alterar uma mensagem, altere nas duas pastas e recompile as duas.

---

## Estrutura do projeto

```
MergeSortDistribuido/
├── Cliente/
│   ├── Cliente.java               # main: entrada do vetor, divisão proporcional e as 4 fases
│   ├── ConversaComServidor.java   # conexão persistente com um servidor
│   ├── OrdenadoraRemota.java      # thread que manda um pedaço para ordenar
│   ├── MergeadoraRemota.java      # thread que pede a junção de duas partes
│   ├── Teclado.java               # leitura do teclado (fornecida pelo professor)
│   └── (classes do protocolo)     # Comunicado, Parceiro, Pedido*, Resultado...
├── Servidor/
│   ├── Servidor.java              # main: sobe o servidor e espera o comando "desativar"
│   ├── AceitadoraDeConexao.java   # aceita conexões, um cliente por vez (join)
│   ├── SupervisoraDeConexao.java  # atende os pedidos de um cliente
│   ├── OrdenadorParalelo.java     # merge sort paralelo da Atividade 1
│   ├── WorkerOrdenador.java       # thread que ordena uma faixa
│   ├── WorkerJuntador.java        # thread que junta duas faixas
│   ├── Bloco.java, ListBlocos.java # divisão do vetor em faixas
│   ├── Teclado.java
│   └── (classes do protocolo)
├── RELATORIO.md                   # relatório da atividade
└── README.md
```

---

## Observação sobre o tempo

Rodando tudo numa máquina só, ou com vetores pequenos, o tempo distribuído pode ficar **parecido com o sequencial ou até maior** (como no exemplo acima, speedup de 0,86x). O vetor é de `byte`, então comparar elementos é muito barato, e serializar e transmitir os pedaços pela rede custa mais do que a ordenação em si.

O ganho aparece quando os servidores estão em **máquinas diferentes de verdade**, cada uma com a sua memória e os seus núcleos, e com vetores grandes. O objetivo da atividade é distribuir o trabalho corretamente e devolver o vetor ordenado, e o cliente confere isso no final.

---

## Problemas comuns

| Problema | Solução |
| --- | --- |
| `javac: command not found` | Instale um JDK (não só o JRE) e confira se ele está no `PATH`. |
| `UnsupportedClassVersionError` | Os `.class` do repositório foram compilados com uma versão de Java mais nova que a sua. Rode `javac *.java` de novo nas duas pastas. |
| `Escolha uma porta apropriada e liberada para uso!` | A porta já está em uso (talvez por outro servidor). Use outra porta. |
| `Nao consegui falar com algum servidor` | Algum servidor não está no ar, o `host:porta` está errado ou o firewall está bloqueando a porta. |
| `Informe cada servidor no formato host:porta!` | Algum argumento do cliente está sem `:` ou com a porta inválida. Exemplo: `localhost:3001`. |
| O cliente fica parado depois de conectar | O servidor já está atendendo outro cliente (ele atende um por vez). Espere o outro terminar. |
| `InvalidClassException` ou erro ao receber uma mensagem | O cliente e o servidor estão com versões diferentes das classes do protocolo. Recompile as duas pastas. |
| Os notebooks estão no mesmo Wi-Fi mas não se conectam | A rede provavelmente isola os clientes. Use o hotspot de um celular (veja [Rodando em 3 notebooks](#rodando-em-3-notebooks)). |
| `OutOfMemoryError` com vetores muito grandes | Aumente a memória da JVM, por exemplo `java -Xmx4g Cliente ...` e `java -Xmx4g Servidor 3001`. |

---

## Equipe

| Integrante | RA | Responsável por |
| --- | --- | --- |
| Eduardo Sanvido Apolinário | 24013995 | Servidor e motor de ordenação paralela |
| Laura Nogueira Pereira | 24013968 | Cliente e orquestração das fases |
| Nando Balzaneli Porzia | 24014674 | Protocolo de comunicação |

Projeto feito para a disciplina de Programação Paralela e Distribuída, com base nos exemplos do Prof. André Carvalho (classes `Parceiro`, `Teclado` e a estrutura de Aceitadora/Supervisora).
