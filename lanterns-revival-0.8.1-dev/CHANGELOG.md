# Changelog

## 0.5.0-dev
- Removidas as receitas do Anel Azul e da Bateria Azul.
- Recrutamento Azul inicia a entrega dos dois itens por entidades visíveis que voam até o portador.
- Itens são adicionados ao inventário quando chegam; entrega protegida contra repetição.
- Atualizada documentação e versão do projeto.

## 0.4.0-dev
- Registro inicial de itens e estados do Anel Azul/Bateria Azul.

## 0.6.0-dev
- Entrega do Anel Azul e da Bateria com rastreamento individual e prevenção de duplicatas.
- Itens seguem voando até o portador escolhido.
- Inventário cheio: recompensa cai aos pés do jogador.
- Anel ativa proteção contra dano por 10 segundos ao ser entregue.
- Recuperação de recompensa caso a entidade do item seja descarregada ou desapareça.


## 0.7.0-dev
- Adicionada dependência Curios API 5.14.0 para Forge 1.20.1.
- Anel Azul atribuído ao slot Curios `ring`.
- Ativação manual pela tecla V com validação no servidor.
- Ativação consome 100 de energia e concede proteção por 10 segundos.
- Entrega do anel não ativa mais a proteção automaticamente.
- Bateria recarrega o anel equipado no slot Curios.


## 0.7.1-dev
- Alinhada a dependência de compilação com o Curios API 5.14.1 fornecido para Minecraft 1.20.1.
- Incluído o JAR da API em `libs/` para que o projeto compile contra a mesma versão usada no ambiente de teste.
- Atualizada a dependência declarada em `mods.toml` para exigir Curios 5.14.1 ou superior.
- Mantida a ativação manual pela tecla V, a validação no servidor e o anel equipado no slot `ring`.

## 0.8.1-dev
- **Entrega mais demorada (Etapa E)**: o meteoro agora voa por tempo fixo de 10 segundos (antes cerca de 2 s), começando a 110 blocos de altura e 25 a 40 blocos de distância horizontal, e desacelera ao se aproximar do jogador. A flutuação à frente do jogador continua em 1,5 s.
- Rastro mais longo, visível de até 300 blocos.
- Tempo limite de segurança da entrega aumentado de 20 para 30 segundos.
- Versão atualizada para 0.8.1-dev.

## 0.8.0-dev
- **Entrega em meteoro**: anel e bateria caem do céu com rastro de partículas na cor da Tropa, param à frente do jogador, flutuam cerca de 1,5 s e são entregues. A queda é simulada por partículas e o item real surge só no ponto de parada (entidades de item travariam em terreno). Tempo limite de segurança aumentado para 20 s.
- **Tecla V liga e desliga o anel**. Ligar custa 100 de energia; desligar é gratuito. O anel desliga sozinho ao sair do slot da Curios.
- **Imunidade de 10 segundos removida** (código, mensagens, tooltip e documentação).
- **Energia base do anel: 10000** (anéis antigos mantêm a energia salva).
- **Bateria reutilizável**: recarrega o anel por completo, não é mais consumida e tem cooldown de 5 minutos (guardado na bateria, com overlay de cooldown e tempo no tooltip). Com o anel cheio, nada é gasto.
- **Juramento da Tropa** na barra de ação, na cor do anel, ao recarregar (4 linhas, uma a cada 2 s). Texto original nos arquivos de idioma, trocável.
- Novo "tema por tropa" (`CorpsTheme`) com cor e chaves do juramento; hoje só a Azul está registrada.
- Novo comando de teste `/lanterns resetar`.
- Versão atualizada para 0.8.0-dev.

## 0.7.1-dev — Etapa 0 (base compilável)
- Corrigido o import de `StringArgumentType` (Brigadier: `com.mojang.brigadier.arguments`).
- `sendParticles` agora é chamado em `ServerLevel` (a classe `Level` não possui esse método).
- Adicionado workflow do GitHub Actions para gerar o `.jar`.
- README e CHANGELOG: removidas sequências `\n` literais.
- Testado no Minecraft pelo usuário: entrega, slot da Curios, tecla V e bateria funcionaram.
