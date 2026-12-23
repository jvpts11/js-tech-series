---
section: fab
order: 39
icon: jsc:chemical_reactor_vessel
covers: [jsc:coke_oven_oven_chamber, jsc:coke_oven_oven_door, jsc:coke_oven_standpipe, jsc:chemical_reactor_vessel, jsc:chemical_reactor_agitator, jsc:air_separation_unit_compressor, jsc:air_separation_unit_vaporizer, jsc:air_separation_unit_adsorber, jsc:air_separation_unit_column, jsc:air_separation_unit_terminal, jsc:chemical_reactor_terminal, jsc:coke_oven_terminal]
---
# Química e gases

A química que a cadeia pede acontece nestas máquinas, e você as alimenta com os líquidos e os gases com que trabalham pelas suas entradas.

O Forno de Coque coze carvão em coque e alcatrão de hulha, e não precisa de energia. O Reator Químico é a química da cadeia: os ácidos, as resinas e os plásticos, a alumina do minério de alumínio, o fotorresiste, o quartzo cultivado, a água ultrapura e os dois passos que fazem o titânio entre eles ([](jsc:ore_and_metal_machines)), pelas suas duas entradas de líquido e as suas duas entradas de gás. Um passo que faz dois líquidos dá cada um por uma saída própria. A Unidade de Separação de Ar separa o ar em nitrogênio, oxigênio, argônio, criptônio e hélio, pelas suas saídas de gás. O criptônio e o hélio, um millibucket de cada por passo, saem pela mesma: um cano de gás só tira dela o que uma máquina ligada a ele pede.

```table
{"caption": "O tamanho de cada máquina, a sua etapa e o seu consumo", "heads": ["Máquina", "Tamanho", "Etapa", "Consumo"], "rows": [[{"words": "Forno de Coque"}, {"words": "3 × 3 × 3"}, {"amount": 30, "unit": "s"}, {"amount": 0, "unit": "W"}], [{"words": "Reator Químico"}, {"words": "3 × 3 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 2000, "unit": "W"}], [{"words": "Unidade de Separação de Ar"}, {"words": "3 × 3 × 4"}, {"amount": 10, "unit": "s"}, {"amount": 3000, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/coke_oven
caption: O Forno de Coque, montado
height: 160
```

```recipes
type: jsc:coke_oven
```

```multiblock
id: jsc:chain/chemical_reactor
caption: O Reator Químico, montado
height: 160
```

```recipes
type: jsc:chemical_reactor
making: jscore:alumina_dust
```

```multiblock
id: jsc:chain/air_separation_unit
caption: A Unidade de Separação de Ar, montada
height: 180
```

> [!SEE] jsc:building_chain_machines, jsc:silicon_machines
