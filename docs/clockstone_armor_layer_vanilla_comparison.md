# Clockstone armor layer textures: comparison with vanilla

Research for redrawing the Clockstone gear that is a recolor of vanilla art.
The item textures (tools, boots, leggings and so on) were compared separately.
This document covers the worn-armor textures only.

## Method

Each layer was compared with the vanilla armor layers of the same Minecraft
version (1.21.1 `models/armor/*_layer_N.png`, 1.21.11
`entity/equipment/humanoid*/*.png`, both taken from the client jar).

- IoU: overlap of the non-transparent pixel masks.
- Correlation: Pearson correlation of the pixel brightness over the pixels
  that both textures cover.

The armor UV layout is fixed by the model, so a high IoU is expected for any
armor texture. Brightness correlation is the meaningful number. Items whose
correlation is 0.9 or higher are treated as recolors, as in the item texture
comparison.

## Result

| Texture | Closest vanilla | IoU | Correlation | Verdict |
|---|---|---|---|---|
| `clockstone` layer 1 (body) | iron | 0.94 | 0.66 | Partly redrawn, still close |
| `enhanced_clockstone` layer 1 (body) | iron | 0.94 | 0.62 | Partly redrawn, still close |
| `clockstone` layer 2 (leggings) | iron | 1.00 | 0.97 | Recolor |
| `enhanced_clockstone` layer 2 (leggings) | iron | 1.00 | 0.96 | Recolor |

Other vanilla materials (gold, diamond, netherite, chainmail) score lower.

The two shipped layouts hold the same pixels:

| 1.21.1 | 1.21.2+ |
|---|---|
| `textures/models/armor/<name>_layer_1.png` | `textures/entity/equipment/humanoid/<name>.png` |
| `textures/models/armor/<name>_layer_2.png` | `textures/entity/equipment/humanoid_leggings/<name>.png` |

IoU and correlation between each pair are 1.00, so redrawing one file means
copying it to the other.

## What to redraw

- Layer 2 (leggings) of both materials: redraw. It is an iron recolor.
- Layer 1 (body) of both materials: correlation 0.6 to 0.7 is below the
  recolor line but still shares most of the vanilla shading. Redraw it with the
  item textures so the set looks consistent.
- Keep `clockstone` and `enhanced_clockstone` visually distinct.
