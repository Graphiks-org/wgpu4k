# Binding natif wgpu

`wgpu4k-native` est le binding bas niveau vers [wgpu-native](https://github.com/Graphiks-org/wgpu-packer),
l'implémentation WebGPU servie par les prébuilds du wgpu-packer Graphiks. Il expose l'API C brute
(`wgpu.h` — le header unique du packer : `webgpu.h` plus tout ce que le packer ajoute en natif —
hooks de log, `wgpuDevicePoll`, interop Metal natif, ray tracing, mesh pipelines, immediates,
external textures, compteurs internes et les structs d'extras natifs) dans le package
`org.graphiks.wgpu.native` et ne dépend que de
[kffi](https://central.sonatype.com/artifact/org.graphiks.kffi/kffi) ; il **ne** dépend
**pas** du module de plus haut niveau `webgpu-api`.

## Couches

| Couche | Emplacement | Rôle |
| --- | --- | --- |
| API C brute | `wgpu4k-native/generated/src` | sortie de kextract ; jamais éditée à la main |
| Bootstrap JVM | `KextractNativeBootstrap` généré | extrait et charge la bibliothèque partagée embarquée |
| cinterop Kotlin/Native | `wgpu4k-native/src/nativeInterop/cinterop/wgpu.def` | package interne `webgpu.native` lié depuis `wgpu.h` à la bibliothèque statique |

Les sources générées sont versionnées. La compilation ordinaire les consomme et
n'exécute jamais kextract.

## Génération

Les entrées sont figées :

- `bindings/wgpu.lock.json` — la release wgpu-packer `v31.0.1.1` (crates wgpu
  `31.0.1`, révision des en-têtes `webgpu.h` `2023-11-01`) et le SHA-256 de chaque archive.
- `bindings/kextract.version` — le commit kextract utilisé pour générer.
- `bindings/callback-bindings.yml` — les contrats de callbacks validés.

Reproduire les sources générées avec :

```bash
bash scripts/generate-wgpu-bindings.sh
```

Le script construit le kextract figé dans un checkout dédié et ignoré par git, puis
régénère dans `wgpu4k-native/build/regenerated/src`. Relire ce diff et le promouvoir
dans `wgpu4k-native/generated/src`. `:wgpu4k-native:generateBindingsFromHeader` ne
fait jamais partie du graphe de compilation ordinaire.

## Bibliothèques natives

`./gradlew :wgpu4k-native:prepareWgpu` télécharge, vérifie et extrait les archives du
packer sous `wgpu4k-native/build/native/<target>/<linkage>/`. La vérification a deux
niveaux : le `SHA256SUMS` de la release doit correspondre aux hashs de chaque archive
du lock, et chaque archive extraite doit porter un `manifest.json` dont la version des
crates wgpu, la révision des en-têtes, la cible Kotlin, le linkage et les hashs par
artefact concordent avec le lock. L'extraction refuse les chemins absolus, la
traversée, les entrées qui ne sont ni fichier ni répertoire, la dérive de checksum
et les incohérences de manifeste.

- **JVM** lie la bibliothèque partagée au runtime. Les bundles vérifiés sont embarqués
  dans le JAR : `darwin-aarch64/libwgpu_packer.dylib`, `linux-x86-64/libwgpu_packer.so`,
  `linux-aarch64/libwgpu_packer.so` et `win32-x86-64/wgpu_packer.dll`. Le bootstrap
  généré vérifie leur SHA-256 et les
  extrait dans un répertoire de cache. Exécuter avec
  `--enable-native-access=ALL-UNNAMED`.
- **Kotlin/Native** lie la bibliothèque statique (`libwgpu_packer.a`) plus les
  bibliothèques système de la plateforme : les frameworks Apple (`Metal`,
  `Foundation`, `CoreGraphics`, `QuartzCore`, `IOKit`, `IOSurface`) pour macOS et iOS
  (device + simulateur ARM64), ou `-lpthread -ldl -lm` sous Linux. Sur Linux x64,
  l'ELF partagé est emballé dans un carrier cinterop relogeable plutôt qu'un chemin
  du checkout.
- **Carrier Linux** — `prepareLinuxWgpuCarrier` construit (ou vérifie, avec
  `-Pwgpu.nativeBundle.linuxX64`) le carrier cinterop Linux relogeable ; le runtime
  embarqué demande glibc 2.38 et libstdc++ avec `GLIBCXX_3.4.32`.
- **Android** — depuis wgpu-packer v30.0.2.2, les archives partagées
  `androidNativeArm64`/`androidNativeX64` sont livrées dans l'AAR
  `wgpu4k-native-android` (un `.so` par ABI) ; le gate de couverture du toolkit les
  exige toutes les deux.

Pas encore disponible (le packer ne sert aucune archive pour ces cibles) :

- **tvOS et `iosX64`** — le binding ne déclare plus de telles cibles Kotlin.

## Rapport de disposition générée

```bash
./gradlew :wgpu4k-native:dumpGeneratedAbi
```

écrit les tailles, alignements et offsets de champs des sources JVM générées dans
`wgpu4k-native/build/reports/abi/generated.json`. Ce rapport ne vérifie pas
indépendamment ces dispositions contre l'en-tête C natif.
