# Contribuir

1. Crea una rama desde `main`.
2. Haz cambios pequeños, con un commit por idea: `feat(curso): …`, `fix(widget): …`, `docs: …`.
3. Ejecuta `./gradlew check`.
4. Abre un pull request y explica qué cambia y cómo lo probaste.

Reglas del proyecto:

- `:domain` no depende de Android.
- Los cálculos de notas usan `BigDecimal`, nunca `Double`.
- Todo cambio del esquema lleva su migración y su prueba.
- La app no pide permiso de internet.
- Usa notas inventadas en pruebas y capturas.

La guía completa está en la [wiki](https://github.com/IkerASierraR/Promedios/wiki/Contribuir).
