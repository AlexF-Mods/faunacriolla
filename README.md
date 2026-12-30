# Fauna Criolla (`faunacriolla`)

Fabric, Minecraft 26.3, Java 25. Fauna nativa colombiana. Hay que tenerlo en cliente y servidor.

- **Chigüiro (`chiguiro`)**: pacífico, en ríos, playas y manglares. Se domestica con caña de azúcar, sandía o manzana, se sienta o sigue a su dueño e irradia Regeneración leve.
- **Oso de anteojos (`oso_anteojos`)**: neutral, en montañas y laderas. Come bayas dulces, panales y bambú, y defiende a sus crías.
- **Cóndor de los Andes (`condor`)**: planea en círculos sobre las cumbres y muda **plumas de cóndor**, que reparan élitros con clic derecho y sirven para fabricar flechas.
- **Rana dardo venenosa (`rana_dardo`)**: selvas, tres colores. Envenena al contacto sin sigilo. Con un frasco se le extrae **toxina** y con una flecha se impregna un **dardo tóxico**.

## Recetas

| Resultado | Ingredientes |
|---|---|
| 6 flechas | pedernal, palo y pluma de cóndor (en columna) |
| 3 dardos tóxicos | toxina, pluma de cóndor y palo |
| 4 dardos tóxicos | toxina y 4 flechas |

## Configuración

`config/faunacriolla.json` se crea en el primer arranque. Los valores fuera de rango se corrigen; un archivo dañado se guarda como `.bak` y se regenera.

| Clave | Por defecto | Rango | Qué hace |
|---|---|---|---|
| `chiguiroAuraRadius` | `6.0` | 2–24 | Radio del aura del chigüiro, en bloques |

## Viene de `mitosyfauna`

Este contenido estaba en `mitosyfauna` 1.x. Los mundos guardados con los ids viejos cargan solos: `LegacyIds` registra un alias por cada entidad e ítem. Las opciones que tuvieras en `config/mitosyfauna.json` se copian la primera vez. No se puede combinar con `mitosyfauna` anterior a 2.0.0.

## Desarrollo

```bash
./gradlew test
```

## Licencia

CC0-1.0.
