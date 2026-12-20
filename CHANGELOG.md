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

## Não lançado (Etapa 0 — base compilável, sem mudanças de mecânica)
- Corrigido o import de `StringArgumentType` (Brigadier: `com.mojang.brigadier.arguments`).
- `sendParticles` agora é chamado em `ServerLevel` (a classe `Level` não possui esse método).
- Adicionado workflow do GitHub Actions para gerar o `.jar`.
- README e CHANGELOG: removidas sequências `\n` literais e corrigida a menção aos modos Apoio/Escudo/Construto, que não existem no código.
- Ainda não compilado nem testado no Minecraft.
