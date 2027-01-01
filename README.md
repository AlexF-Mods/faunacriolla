# Fauna Criolla (`faunacriolla`)

Fabric, Minecraft 26.3, Java 25. Fauna nativa colombiana. Hay que tenerlo en cliente y servidor.

- **Chigüiro (`chiguiro`)**: pacífico, en ríos, playas y manglares. Se domestica con caña de azúcar, sandía o manzana, se sienta o sigue a su dueño e irradia Regeneración leve. **Si oye un picó o un tocadiscos, se acerca y baila en dos patas.**
- **Oso de anteojos (`oso_anteojos`)**: neutral, en montañas y laderas. Come bayas dulces, panales y bambú, y defiende a sus crías. Si lo alimentas a menos de 12 bloques de un árbol, **se para en dos patas y lo sacude**: hasta 64 hojas sueltan lo que darían al romperlas (brotes, palos, manzanas o lo que agregue otro mod), sin dañar el árbol, y un nido de abejas lleno suelta 3 panales sin enojarlas. Descansa un minuto entre sacudidas; en ese tiempo la comida sirve para criarlo. Los árboles de hojas puestas a mano no cuentan.
- **Cóndor de los Andes (`condor`)**: planea en círculos sobre las cumbres y muda **plumas de cóndor**, que reparan élitros con clic derecho y sirven para fabricar flechas.
- **Rana dardo venenosa (`rana_dardo`)**: selvas, tres colores. Envenena al contacto sin sigilo. Con un frasco se le extrae **toxina** y con una flecha se impregna un **dardo tóxico**.
- **Jaguar (`jaguar`)**: solitario, en selvas. Acecha agazapado y salta sobre gallinas, conejos, cerdos y chigüiros. Se domestica con carne o pescado; domesticado sigue y defiende a su dueño y **hace brillar a los monstruos cercanos**.
- **Tucán (`tucan`)**: selvas. Se domestica con fruta, incluidas las de `gastronomia`. Con la vida completa, a cambio de otra fruta suelta **semillas** (cacao, melón, calabaza, brotes de selva y, rara vez, antorchiflor) cada 2 minutos.
- **Caimán (`caiman`)**: ríos, pantanos y manglares. En tierra no molesta, pero **ataca a quien nada** a menos de 10 bloques y lo hunde girando; salir del agua lo detiene. Suelta **escamas**.
- **Manatí (`manati`)**: ríos, manglares y océanos cálidos. Con pasto marino, algas o nenúfares da **Respiración acuática** (1 min) y **Gracia del delfín** (30 s) a quien lo alimenta y a los que nadan cerca, una vez por minuto.
- **Mono capuchino (`mono_capuchino`)**: selvas, en grupos. Se domestica con fruta. Domesticado y cerca de su dueño, **recoge los cultivos maduros**, los deja sembrados y le entrega la cosecha: cultivos comunes, cacao, bayas y los frutales de `gastronomia`. Sentado no trabaja.
- **Piraña (`pirana`)**: ríos, selvas y manglares, en cardumen. No toca a quien está sano; **a quien entra herido al agua lo atacan todas**. La carne que cae al agua las distrae y la dejan **en los huesos** (más o menos un hueso por cada dos piezas). Se come cruda o frita y se puede llevar en un balde.
- **Anaconda (`anaconda`)**: selvas, pantanos y manglares. Tranquila si no la golpean. Caza enroscándose; **quien queda atrapado casi no se mueve hasta que le hace 6 de daño** o pasan 4,5 segundos. Con pollo, conejo o cerdo crudos **muda la piel**, como mucho cada 5 minutos.
- **Oso hormiguero (`oso_hormiguero`)**: sabanas y llanuras. Se domestica con ojos de araña o panal. **Caza arañas, lepismas y endermitas**, ignora el veneno y las telarañas, y se para en dos patas para amenazar. La cría viaja en su lomo.
- **Colibrí (`colibri`)**: selvas, bosques de flores, praderas y cerezos. Con azúcar **poliniza la flor más cercana y nace otra igual**, cada 30 segundos. No multiplica la rosa del Wither, la antorchiflor ni el diente de león dorado.

Hay un logro por observar cada animal, uno por verlos todos y otros por domesticar, alimentar al manatí, al colibrí y al oso de anteojos, comer piraña frita y fabricar las botas y el pantalón.

## Recetas

| Resultado | Ingredientes |
|---|---|
| 6 flechas | pedernal, palo y pluma de cóndor (en columna) |
| 3 dardos tóxicos | toxina, pluma de cóndor y palo |
| 4 dardos tóxicos | toxina y 4 flechas |
| Botas de caimán | 4 escamas de caimán, en cuadrado de 2×2. Aceleran el nado y se reparan con escamas |
| Pantalón de anaconda | 3 pieles de anaconda y 4 de cuero, con forma de pantalón y las pieles arriba en el centro y abajo. Permite moverse más rápido agachado y se repara con pieles |
| Piraña frita | piraña cruda, en horno, ahumador o fogata |

## Configuración

`config/faunacriolla.json` se crea en el primer arranque. Los valores fuera de rango se corrigen; un archivo dañado se guarda como `.bak` y se regenera.

| Clave | Por defecto | Rango | Qué hace |
|---|---|---|---|
| `chiguiroAuraRadius` | `6.0` | 2–24 | Radio del aura del chigüiro, en bloques |
| `jaguarSenseRadius` | `16` | 4–32 | Distancia a la que un jaguar domesticado señala monstruos, en bloques |
| `caimanAmbushesSwimmers` | `true` | `true` / `false` | Si el caimán ataca a los jugadores que nadan cerca |
| `piranasAttackWounded` | `true` | `true` / `false` | Si las pirañas atacan a los jugadores heridos que están en el agua |
| `monoHarvestRadius` | `8` | 0–16 | Distancia a la que un mono domesticado busca cultivos, en bloques. Con `0` no cosecha |

El mono tampoco cosecha si la regla de juego `mob_griefing` está desactivada.

Lo que come, caza o recoge cada animal se cambia con un datapack, con estas etiquetas de `faunacriolla`:

- **Ítem:** `jaguar_food`, `tucan_food`, `caiman_food`, `manati_food`, `oso_anteojos_food`, `mono_food`, `anaconda_food`, `oso_hormiguero_food`, `colibri_food` y `pirana_bait`.
- **Entidad:** `jaguar_prey`, `caiman_prey`, `anaconda_prey` y `oso_hormiguero_prey`.
- **Bloque:** `mono_picks` (plantas que el mono recoge sin romper) y `colibri_flowers`.

## Viene de `mitosyfauna`

Este contenido estaba en `mitosyfauna` 1.x. Los mundos guardados con los ids viejos cargan solos: `LegacyIds` registra un alias por cada entidad e ítem. Las opciones que tuvieras en `config/mitosyfauna.json` se copian la primera vez. No se puede combinar con `mitosyfauna` anterior a 2.0.0.

## Desarrollo

```bash
./gradlew test
```

## Licencia

CC0-1.0.

Los sonidos de los animales se generaron con IA (Stable Audio 3 Small SFX, mediante SFX Forge); no son grabaciones.
