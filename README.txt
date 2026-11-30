MERGE SORT DISTRIBUIDO - 2a Atividade de Programacao Paralela e Distribuida
Grupo 01 - Eduardo Sanvido, Laura Nogueira, Nando Balzaneli
Prof. Andre Carvalho

--------------------------------------------------------------------------
O QUE E
--------------------------------------------------------------------------
E a Atividade 1 (merge sort paralelo) virada em sistema distribuido:

  - O CLIENTE pergunta o tamanho do vetor e se e para digitar ou sortear
    os valores (essa parte saiu da main da Atividade 1).
  - Os SERVIDORES ficam no ar, cada um na sua maquina/porta. Cada servidor
    recebe um PEDACO do vetor e ordena esse pedaco em paralelo, usando os
    nucleos da propria maquina (exatamente como a Atividade 1 fazia).
  - O tamanho do pedaco de cada servidor e proporcional ao poder da maquina
    dele (quantos nucleos tem). O cliente pergunta isso para cada servidor
    antes de dividir.
  - Depois que os pedacos voltam ordenados, o cliente junta tudo pedindo
    MERGEAMENTO aos servidores, de duas partes em duas partes, em rodadas.

--------------------------------------------------------------------------
COMO COMPILAR (uma vez em cada pasta)
--------------------------------------------------------------------------
    cd Servidor
    javac *.java

    cd Cliente
    javac *.java

--------------------------------------------------------------------------
COMO EXECUTAR
--------------------------------------------------------------------------
1) Suba um ou mais servidores, um por terminal (pode ser em maquinas
   diferentes). O argumento e a porta:

    cd Servidor
    java Servidor 3001
    java Servidor 3002
    java Servidor 3003

   Para desligar um servidor, digite "desativar" no terminal dele.

2) Rode o cliente passando os servidores como host:porta:

    cd Cliente
    java Cliente localhost:3001 localhost:3002 localhost:3003

   Em maquinas diferentes, troque "localhost" pelo IP de cada servidor:

    java Cliente 192.168.0.10:3001 192.168.0.11:3001 192.168.0.12:3001

   O cliente vai perguntar o tamanho do vetor e a forma de preencher.

--------------------------------------------------------------------------
OBSERVACAO SOBRE O TEMPO
--------------------------------------------------------------------------
Quando tudo roda numa maquina so (ou com vetores pequenos), o tempo
distribuido pode ficar PARECIDO ou ate maior que o sequencial, porque o
custo de mandar o vetor pela rede (serializacao) pesa mais do que a
ordenacao em si. O ganho aparece quando os servidores estao em maquinas
diferentes de verdade, dividindo a memoria e o processamento.
