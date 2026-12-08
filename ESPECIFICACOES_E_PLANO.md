# Especificações e Plano de Implementação

## Objetivo

Implementar um simulador de busca de recursos em uma rede P2P não estruturada. A rede é criada a partir de um arquivo de configuração e deve permitir comparar algoritmos pelo total de mensagens trocadas até encontrar o recurso ou encerrar a busca.

## Entrada e modelo da rede

Aceitar um arquivo de configuração em formato próprio, JSON ou YAML. O formato mínimo contém:

```text
NUM_NODES: 12
MIN_NEIGHBORS: 2
MAX_NEIGHBORS: 4
RESOURCES:
  N1: R1, R2, R3
EDGES:
  N1, N2
```

Representar a rede como um grafo não direcionado: cada nó possui um identificador, recursos locais e vizinhos. Uma operação de busca recebe `node_id`, `resource_id`, `ttl` e `algo`.

Algoritmos aceitos:

- `FLOODING`: encaminha a consulta a todos os vizinhos, respeitando TTL e evitando processar a mesma consulta repetidamente.
- `RANDOM_WALK`: encaminha a consulta para um único vizinho escolhido aleatoriamente a cada salto.
- `INFORMED_FLOODING` e `INFORMED_RANDOM_WALK`: variantes que consultam um cache local de localização de recursos antes de propagar a consulta.

O TTL deve diminuir a cada salto. Ao chegar a zero, a mensagem não é retransmitida.

## Validações obrigatórias

Antes de aceitar a configuração, verificar que:

1. O grafo é conectado, sem rede particionada.
2. O grau de cada nó está entre `MIN_NEIGHBORS` e `MAX_NEIGHBORS`.
3. Todo nó possui ao menos um recurso.
4. Não existem laços, isto é, arestas como `N1, N1`.

Também rejeitar IDs duplicados, nós referidos por arestas inexistentes e arestas duplicadas. Mensagens de erro devem indicar claramente a regra violada.

## Saída e métricas

Cada busca deve informar: resultado (encontrado/não encontrado), nó que contém o recurso quando aplicável, total de mensagens trocadas e total de nós envolvidos. Para resultados reproduzíveis em `RANDOM_WALK`, a aplicação deve aceitar uma semente aleatória opcional. Registrar também o caminho percorrido facilita depuração e demonstração.

## Plano de implementação

1. Definir o formato de configuração e criar modelos `Node`, `Network`, `SearchRequest` e `SearchResult`.
2. Implementar leitor, normalização dos dados e todas as validações de rede.
3. Criar uma camada comum de simulação para TTL, contagem de mensagens, nós visitados e rastreamento de consultas.
4. Implementar `FLOODING` e cobri-lo com redes pequenas e casos de TTL esgotado.
5. Implementar `RANDOM_WALK`, com gerador aleatório injetável para testes determinísticos.
6. Adicionar cache por nó e as duas variantes informadas; definir que descobertas atualizam o cache dos nós participantes.
7. Disponibilizar interface de linha de comando, por exemplo: `simulator search --config rede.yaml --node N1 --resource R4 --ttl 5 --algo FLOODING`.
8. Criar cenários de comparação com topologias linha, anel, estrela e malha, variando TTL e posição do recurso; gerar tabelas/gráficos de mensagens e nós envolvidos.
9. Opcional: visualizar o grafo e animar mensagens e nós envolvidos em tempo real.

## Critérios de teste

Incluir testes unitários para validação, TTL, recursos no nó inicial, recurso ausente e cada algoritmo. Os testes comparativos devem usar a mesma rede e consulta para todos os algoritmos; para passeio aleatório, repetir múltiplas execuções ou fixar sementes e relatar a metodologia.

## Entregáveis

Preparar slides com integrantes, funcionalidades e tabelas/gráficos comparativos. Demonstrar o programa ao vivo em diferentes topologias e configurações, conforme solicitado no enunciado.
