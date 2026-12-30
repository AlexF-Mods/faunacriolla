# Fauna Criolla (`faunacriolla`)

Fabric, Minecraft 26.3, Java 25. Fauna nativa colombiana. Hay que tenerlo en cliente y servidor.

- **Chigüiro (`chiguiro`)**: pacífico, en ríos, playas y manglares. Se domestica con caña de azúcar, sandía o manzana, se sienta o sigue a su dueño e irradia Regeneración leve.
- **Oso de anteojos (`oso_anteojos`)**: neutral, en montañas y laderas. Come bayas dulces, panales y bambú, y defiende a sus crías.
- **Cóndor de los Andes (`condor`)**: planea en círculos sobre las cumbres y muda **plumas de cóndor**, que reparan élitros con clic derecho y sirven para fabricar flechas.
- **Rana dardo venenosa (`rana_dardo`)**: selvas, tres colores. Envenena al contacto sin sigilo. Con un frasco se le extrae **toxina** y con una flecha se impregna un **dardo tóxico**.
- **Jaguar (`jaguar`)**: solitario, en selvas. Acecha agazapado y salta sobre gallinas, conejos, cerdos y chigüiros. Se domestica con carne o pescado; domesticado sigue y defiende a su dueño y **hace brillar a los monstruos cercanos**.
- **Tucán (`tucan`)**: selvas. Se domestica con fruta, incluidas las de `gastronomia`. Con la vida completa, a cambio de otra fruta suelta **semillas** (cacao, melón, calabaza, brotes de selva y, rara vez, antorchiflor) cada 2 minutos.
- **Caimán (`caiman`)**: ríos, pantanos y manglares. En tierra no molesta, pero **ataca a quien nada** a menos de 10 bloques y lo hunde girando; salir del agua lo detiene. Suelta **escamas**.
- **Manatí (`manati`)**: ríos, manglares y océanos cálidos. Con pasto marino, algas o nenúfares da **Respiración acuática** (1 min) y **Gracia del delfín** (30 s) a quien lo alimenta y a los que nadan cerca, una vez por minuto.

Hay un logro por observar cada animal, uno por verlos todos y otros por domesticar, alimentar al manatí y fabricar las botas.

## Recetas

| Resultado | Ingredientes |
|---|---|
| 6 flechas | pedernal, palo y pluma de cóndor (en columna) |
| 3 dardos tóxicos | toxina, pluma de cóndor y palo |
| 4 dardos tóxicos | toxina y 4 flechas |
| Botas de caimán | 4 escamas de caimán, en cuadrado de 2×2. Aceleran el nado y se reparan con escamas |

## Configuración

`config/faunacriolla.json` se crea en el primer arranque. Los valores fuera de rango se corrigen; un archivo dañado se guarda como `.bak` y se regenera.

| Clave | Por defecto | Rango | Qué hace |
|---|---|---|---|
| `chiguiroAuraRadius` | `6.0` | 2–24 | Radio del aura del chigüiro, en bloques |
| `jaguarSenseRadius` | `16` | 4–32 | Distancia a la que un jaguar domesticado señala monstruos, en bloques |
| `caimanAmbushesSwimmers` | `true` | `true` / `false` | Si el caimán ataca a los jugadores que nadan cerca |

Lo que come cada animal y lo que cazan el jaguar y el caimán se cambia con un datapack: etiquetas de ítem `faunacriolla:jaguar_food`, `tucan_food`, `caiman_food` y `manati_food`, y de entidad `faunacriolla:jaguar_prey` y `caiman_prey`.

## Viene de `mitosyfauna`

Este contenido estaba en `mitosyfauna` 1.x. Los mundos guardados con los ids viejos cargan solos: `LegacyIds` registra un alias por cada entidad e ítem. Las opciones que tuvieras en `config/mitosyfauna.json` se copian la primera vez. No se puede combinar con `mitosyfauna` anterior a 2.0.0.

## Desarrollo

```bash
./gradlew test
```

## Licencia

CC0-1.0.

Los sonidos del jaguar, el tucán, el caimán y el manatí se generaron con IA (Stable Audio 3 Small SFX, mediante SFX Forge); no son grabaciones.
