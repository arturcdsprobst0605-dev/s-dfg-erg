# Uncrafting Table Lite (Fabric, Minecraft 26.3)

Mesa que **desfaz receitas de criação** e devolve os materiais. Código novo, só depende de **Fabric Loader + Fabric API**
(sem mcpitanlib, Cloth Config ou Mod Menu). Precisa estar no cliente **e** no servidor (tem tela própria).

## Como usa
1. Coloque o item no slot grande. A prévia dos ingredientes aparece na grade 3x3.
2. Clique em qualquer slot da grade para desfazer. Os ingredientes vão para o seu inventário.
3. Slot do livro (opcional): com um livro nele, os encantamentos do item voltam num livro encantado.
- Precisa de itens suficientes (ex.: 4 tábuas para desfazer a receita que dá 4 tábuas).
- Receita da mesa: 8 diamantes em volta de uma bancada de trabalho.

## Config (`config/uncrafting_table_lite.json`)
- `consume_xp_levels` (0): níveis de XP gastos por uso (não cobra no criativo)
- `uncraft_damaged_item` (false): permite itens danificados
- `restore_enchantment_book` (true): devolve encantamentos em livro
- `blacklist` ([]): IDs de itens proibidos, ex. `"minecraft:tnt"`

## Compilar
JDK 25 e:
```
gradle wrapper --gradle-version 9.6.0
./gradlew build
```
Jar em `build/libs/uncrafting-table-lite-1.0.0+mc26.3.jar` (o que NÃO termina em `-sources`).

## Créditos
Ideia, layout da GUI e texturas (`uncrafting_table*.png`, `uncrafting_table_top.png`) do *Simple Uncrafting Table*
de Pitan (MIT, https://github.com/PTOM76/uncraftingtable). O código Java é novo.

## Se der erro de compilação
O arquivo mais sensível é `UncraftRecipes.java` (API de receitas, que mudou no 26.3). Os demais seguem
os exemplos oficiais da documentação do Fabric para 26.3 (menus, blocos, telas).
