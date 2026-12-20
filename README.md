# Lanterns Revival — Projeto independente

Minecraft 1.20.1 · Forge 47.2.0 · Java 17

Projeto independente: não exige Foi1y’s Lantern Corps e não incorpora código ou recursos do mod original.

## Desenvolvimento 0.5.0-dev — entrega da Tropa Azul
- Anel Azul e Bateria Azul não possuem receitas de fabricação.
- Ao ser recrutado pela Tropa Azul, o jogador recebe uma cena de entrega: os dois itens surgem a alguns blocos de distância, voam em direção ao portador com partículas e são colocados no inventário ao chegar.
- A entrega é marcada no dado persistente do jogador para não ser repetida em recrutamentos posteriores.
- Se o inventário estiver cheio, o item é derrubado pelo próprio jogador no local da entrega.
- A bateria é usada para recarregar o anel; a forma de uso foi atualizada na versão 0.7.0-dev.
- Os modos Apoio, Escudo e Construto ainda não existem no código; as habilidades completas continuam em desenvolvimento.

## Limitações importantes
Este ZIP contém código-fonte de desenvolvimento, não um JAR validado. O ambiente de preparação não possui Gradle/ForgeGradle e dependências para compilar e iniciar o Minecraft. A implementação da animação usa entidades de item guiadas por tick do servidor; precisa ser compilada e testada em Forge 1.20.1 real. Voo, construtos ativos, aura, uniforme visual e progressão final ainda não estão implementados.

## Compilação
Importe no Gradle com Java 17 e execute `gradle build` ou use o Gradle Wrapper da sua instalação de desenvolvimento. O projeto ainda não inclui Gradle Wrapper; o workflow `.github/workflows/build.yml` compila com Gradle 8.1.1 e JDK 17 e publica o `.jar` como artefato do GitHub Actions (aba Actions, execução, seção Artifacts). A dependência Curios 5.14.1 usada na compilação está em `libs/`; Forge 1.20.1-47.2.0 é resolvido pelos repositórios configurados.

### Entrega do Anel Azul (0.6.0-dev)
O anel e a bateria não são fabricáveis. Ao ser escolhido pela Tropa Azul, ambos voam até o jogador e são entregues uma única vez. Se o inventário estiver cheio, o item cai aos pés do portador. Ao receber o anel, ele não ativa automaticamente; a ativação manual pela tecla V foi adicionada na versão 0.7.0-dev. Esta versão ainda precisa ser compilada e testada em uma instalação real do Forge 1.20.1.


## Desenvolvimento 0.7.1-dev — Curios 5.14.1 e ativação manual
- Curios API 5.14.1 passa a ser a dependência de compilação incluída em `libs/`; no jogo, Curios continua sendo uma dependência obrigatória instalada na pasta `mods`. O anel azul entra no slot `ring` por meio da tag `curios:ring`.
- O anel chega com 1000/1000 de energia e não ativa automaticamente ao ser entregue.
- A tecla **V** solicita a ativação ao servidor. O servidor confirma se o jogador foi escolhido pela Tropa Azul, se o anel está equipado no slot da Curios e se há pelo menos 100 unidades de energia.
- Cada ativação consome 100 unidades e concede proteção contra dano por 10 segundos (200 ticks).
- A Bateria Azul recarrega até 500 unidades no anel equipado; use a bateria com o anel no slot da Curios.
- A tecla pode ser remapeada nas configurações de Controles do Minecraft.

Esta é uma versão de desenvolvimento: ainda precisa ser compilada e testada em Forge 1.20.1 com Curios 5.14.1 instalado. O JAR da Curios incluído em `libs/` serve apenas para a compilação; não deve ser colocado dentro do JAR do Lanterns Revival.

## Comandos de teste (Minecraft 1.20.1)

Com permissões de operador/cheats, use:

- `/lanterns escolher` — escolhe a tropa com maior afinidade registrada; se não houver afinidade ou houver empate, sorteia entre as candidatas.
- `/lanterns escolher azul` — força a seleção da Tropa Azul e inicia a entrega do anel e da bateria, caso ainda não tenham sido entregues.
- `/lanterns escolher green`, `/lanterns escolher verde`, etc. — força a seleção de uma das tropas reconhecidas.

Nesta versão de testes, somente a Tropa Azul possui habilidades jogáveis implementadas. As demais escolhas registram a tropa selecionada e avisam que seus poderes ainda serão desenvolvidos.
