# Simulador de Busca P2P

Aplicação Java para simular a localização de recursos em redes P2P não estruturadas. O projeto implementa buscas por inundação e passeio aleatório, incluindo versões que usam cache local de localização, e permite comparar as métricas entre topologias de rede.

## Requisitos

- JDK 17 ou superior
- PowerShell (comandos abaixo) ou uma IDE Java, como IntelliJ IDEA

O projeto não depende de bibliotecas externas nem de Maven/Gradle.

## Compilação

No diretório raiz, execute:

```powershell
$sourceFiles = Get-ChildItem -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $sourceFiles
```

Os arquivos compilados serão criados em `out/`.

## Arquivo de configuração

A rede é descrita em JSON. `RESOURCES` associa cada nó à sua lista de recursos; `EDGES` contém pares de nós conectados.

```json
{
  "NUM_NODES": 4,
  "MIN_NEIGHBORS": 1,
  "MAX_NEIGHBORS": 2,
  "RESOURCES": {
    "N1": ["R1"],
    "N2": ["R2"],
    "N3": ["R3"],
    "N4": ["R4"]
  },
  "EDGES": [["N1", "N2"], ["N2", "N3"], ["N3", "N4"]]
}
```

O leitor rejeita redes particionadas, graus fora dos limites, nós sem recursos, laços, arestas duplicadas e referências a nós inexistentes. Consulte [rede-valida.json](examples/rede-valida.json) e as topologias em [examples/topologies](examples/topologies).

## Executar uma busca

### Interface gráfica

Execute `br.com.p2psimulator.gui.SimulatorGui` pela IDE ou:

```powershell
java -cp out br.com.p2psimulator.gui.SimulatorGui
```

A janela permite escolher o JSON, informar nó, recurso, TTL, algoritmo e uma semente opcional.

### Linha de comando

```powershell
java -cp out br.com.p2psimulator.cli.SimulatorCli `
  --config examples/rede-valida.json `
  --node N1 --resource R4 --ttl 3 --algo FLOODING
```

Algoritmos disponíveis: `FLOODING`, `RANDOM_WALK`, `INFORMED_FLOODING` e `INFORMED_RANDOM_WALK`. Use `--seed 42` com os algoritmos aleatórios para resultados reproduzíveis.

Cada busca informa se o recurso foi encontrado, sua localização, total de mensagens, nós envolvidos e o rastro das transmissões.

## Comparações e gráficos

Gere um CSV com os quatro algoritmos. `--trials` controla as repetições de passeios aleatórios.

```powershell
java -cp out br.com.p2psimulator.comparison.ComparisonCli `
  --config examples/topologies/linha.json `
  --node N1 --resource TARGET --ttl 4 `
  --trials 30 --seed 42 --output output/linha.csv
```

Em seguida, gere gráficos SVG de mensagens, nós envolvidos e taxa de sucesso:

```powershell
java -cp out br.com.p2psimulator.chart.ChartCli `
  --input output/linha.csv --input output/anel.csv `
  --input output/estrela.csv --input output/malha.csv `
  --output-dir output/graficos
```

Os arquivos SVG podem ser visualizados no navegador e inseridos nos slides.

## Estrutura

```text
src/main/java/br/com/p2psimulator/
  model/        modelos de rede e busca
  config/       leitura e validação do JSON
  search/       algoritmos e cache
  cli/ e gui/   interfaces de uso
  comparison/   comparação e exportação CSV
  chart/        geração de gráficos SVG
src/test/java/  testes executáveis sem dependências externas
examples/       redes de exemplo
```

## Testes

Após compilar, execute os testes disponíveis, por exemplo:

```powershell
java -cp out br.com.p2psimulator.search.FloodingSearchTest
java -cp out br.com.p2psimulator.search.RandomWalkSearchTest
java -cp out br.com.p2psimulator.search.InformedSearchTest
java -cp out br.com.p2psimulator.comparison.ComparisonRunnerTest
java -cp out br.com.p2psimulator.chart.ComparisonChartGeneratorTest
```

Os testes cobrem validação da rede, TTL, métricas, os quatro algoritmos, CLI, comparações e geração de gráficos.
