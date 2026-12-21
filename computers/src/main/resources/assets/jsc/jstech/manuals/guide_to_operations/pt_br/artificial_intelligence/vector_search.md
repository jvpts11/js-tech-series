---
section: artificial_intelligence
order: 70
icon: jsc:ai_rack
---
# AI Vector Search

O Prophet Database busca itens por vetor: itens parecidos com este, pelas receitas e pelas tags. Faça um índice vetorial sobre uma tabela de itens, nomeando o modelo de embedding que transforma itens em vetores:

CREATE VECTOR INDEX items_vec ON items (item) USING MODEL 'items-embed'

Enquanto esse modelo estiver carregado numa máquina da rede, VECTOR_DISTANCE(item, 'diamond_pickaxe') diz quão longe dois itens estão, zero para o mesmo, e uma consulta ordenada por ela mostra a distância de cada linha e o que a fez parecida: QUERY item, qty FROM items ORDER BY VECTOR_DISTANCE(item, 'diamond_pickaxe') FETCH FIRST 6. VECTOR_EMBEDDING(item) dá o próprio vetor de um item, um valor VECTOR. Sem modelo carregado, a consulta espera por um.

O Prophet IQL Developer lista os seus índices vetoriais na árvore dele; a página de um índice mostra a tabela, o modelo e onde está carregado, os itens e o tamanho, com Rebuild (ALTER INDEX items_vec REBUILD) e Drop (DROP INDEX items_vec). Só o Prophet Database busca por vetor.
