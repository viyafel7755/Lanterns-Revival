# Lanterns Revival — Projeto independente

Minecraft 1.20.1 · Forge 47.2.0 · Java 17 · Curios API 5.14.1

Projeto independente: não exige Foi1y’s Lantern Corps e não incorpora código ou recursos do mod original.

## Estado atual (0.8.1-dev) — somente a Tropa Azul tem habilidades

### Recrutamento e entrega
- Anel Azul e Bateria Azul não possuem receitas. Ao ser recrutado pela Tropa Azul, o jogador recebe os dois itens **caindo do céu como meteoros**, com rastro de partículas na cor azul. O voo dura cerca de 10 segundos, começando bem alto e longe do jogador. Eles param à frente do jogador, flutuam por cerca de 1,5 segundo e então são entregues.
- A entrega acontece uma única vez por jogador. Se o inventário estiver cheio, o item cai aos pés do jogador. Se algo falhar, os itens são entregues diretamente após 30 segundos.
- Passivas da Tropa Azul: +20% de cura recebida e −15% de dano recebido.

### Anel Azul
- Vai no slot de anel da Curios (tag `curios:ring`). Chega com 10000/10000 de energia.
- **Tecla V** (remapeável): liga e desliga o anel. Ligar custa 100 de energia e exige o anel equipado; desligar é gratuito. O anel também desliga sozinho se sair do slot.
- A imunidade temporária de 10 segundos foi removida do mod. Por enquanto, o anel ligado é apenas um estado; as habilidades ativas ainda serão definidas.

### Bateria Azul
- Clique direito com o anel equipado: recarrega o anel por completo (10000).
- Não é consumida. Depois de usada, fica 5 minutos em cooldown (o ícone mostra o cooldown e o tooltip mostra o tempo restante). Se o anel já estiver cheio, nada é gasto.
- Ao recarregar, o juramento da Tropa aparece na barra de ação (acima da barra de itens), na cor do anel, uma linha a cada 2 segundos. O texto fica em `assets/lanterns_revival/lang/*.json`, nas chaves `oath.lanterns_revival.blue.1` a `.4` (o texto incluído é original e pode ser trocado).

## Comandos de teste (Minecraft 1.20.1, requer operador)
- `/lanterns escolher` — escolhe a tropa com maior afinidade; se não houver afinidade ou houver empate, sorteia.
- `/lanterns escolher azul` — força a Tropa Azul e inicia a entrega, se ainda não foi feita. Aceita também `green`, `verde`, etc., que só registram a escolha.
- `/lanterns resetar` — limpa o estado de entrega e do anel da Tropa Azul para ver a entrega de novo (itens já no inventário não são removidos).

## Compilação
O projeto usa Java 17 e Gradle 8.1.1 (ForgeGradle 6.0). Não há Gradle Wrapper; o workflow `.github/workflows/build.yml` compila e publica o `.jar` como artefato (aba Actions, execução, seção Artifacts). A dependência Curios 5.14.1 de compilação está em `libs/`; no jogo, a Curios deve estar instalada na pasta `mods` e não vai dentro do JAR do Lanterns Revival.

## Limitações
Versão de desenvolvimento. Voo, construtos, aura, uniforme visual, progressão e as outras seis tropas ainda não estão implementados. Veja o `CHANGELOG.md` para o histórico.
