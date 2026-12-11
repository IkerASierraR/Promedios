#!/usr/bin/env bash
# Uso: validar-version.sh v2.0
# Falla si el tag no coincide con versionName o si versionCode no supera al de la versión anterior.
set -euo pipefail
tag="$1"
gradle=app/build.gradle.kts

valor() { sed -nE "s/^[[:space:]]*$1 = \"?([^\"[:space:]]+)\"?.*/\1/p" | head -1; }

codigo=$(git show "$tag:$gradle" | valor versionCode)
nombre=$(git show "$tag:$gradle" | valor versionName)
[[ "$codigo" =~ ^[0-9]+$ ]] || { echo "No se encontró versionCode en $tag"; exit 1; }
[[ "$tag" == "v$nombre" ]] || { echo "El tag $tag no coincide con versionName $nombre"; exit 1; }

# El mayor versionCode ya publicado en cualquier otro tag.
anterior=0
de="ninguna"
for t in $(git tag --list 'v*'); do
    [[ "$t" == "$tag" ]] && continue
    c=$(git show "$t:$gradle" 2>/dev/null | valor versionCode || true)
    if [[ "$c" =~ ^[0-9]+$ ]] && ((c > anterior)); then anterior=$c; de=$t; fi
done
((codigo > anterior)) || { echo "versionCode $codigo no es mayor que $anterior ($de)"; exit 1; }
echo "$tag: versionCode $codigo (anterior: $anterior, $de)"
