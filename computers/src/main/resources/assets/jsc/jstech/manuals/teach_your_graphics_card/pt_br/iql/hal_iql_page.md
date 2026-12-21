---
section: hal_iql_parts
order: 630
---
# As instruções

A linguagem de consultas da rede também fala IA, em qualquer prompt de IQL e a partir do Sigma.

SAMPLE 64 diamond FROM srv-2 INTO 'C:/data/diamonds.ds' pega um dataset; SAMPLE STOCK OF iron_ingot INTO 'iron.ds' e SAMPLE PLANS OF sales INTO 'plans.ds' leem um estoque e os planos de um banco de dados. TRAIN MODEL 'diamond-forge' ON 'diamonds.ds' AT ai-1 CHECKPOINT EVERY 10m ensina um modelo na máquina nomeada, na mais rápida quando nenhuma é. INFER 16 diamond INTO srv-3 USING MODEL 'diamond-forge' gera itens com um modelo já carregado. LOAD MODEL 'diamond-forge' ON ai-1 e UNLOAD MODEL 'diamond-forge' FROM ai-1 o põem na memória de uma máquina e o tiram de novo. Cada uma aceita PRIORITY LOW, MEDIUM ou HIGH.

TRAIN, INFER e LOAD são Operations próprias, no registro do Mainframe e no seu terminal, mas não ocupam lugar nas filas dele: o trabalho é das máquinas. A partir do Sigma, Operations.Sample, Train, Infer, Load e Unload fazem o mesmo nos seus programas.
