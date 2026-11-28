# Bienvenue sur la Documentation de wgpu4k

Ce site regroupe la documentation technique et les références d'API de **wgpu4k**, un binding Kotlin Multiplatform vers l'API C **wgpu-native** (WebGPU).

---

## 🚀 Fonctionnalités Clés

*   **wgpu-native sur desktop, iOS et JVM Windows** : l'API C WebGPU brute (`webgpu.h`) générée par kextract pour **JVM**, **macOS ARM64**, **Linux x64/ARM64**, **iOS (device + simulateur)** et **JVM Windows** (DLL `mingwX64`). Android compile ; son runtime GPU attend les archives `androidNative-*-shared` du packer.
*   **Natif vérifié** : prébuilds wgpu-packer vérifiés (`SHA256SUMS` de la release plus le `manifest.json` de chaque archive) et oracle ABI C.
*   **Runtime** : kffi côté JVM (bibliothèque partagée chargée par un bootstrap généré) et Kotlin/Native (liaison statique).

---

## 🧱 Organisation du Projet

*   **`:wgpu4k-native`** — bindings wgpu bas niveau générés (`org.graphiks.wgpu.native`), oracle ABI et configuration de liaison.
*   **`:wgpu4k-acid-tests`** — validation indépendante avec le registre acid WebGPU publié. Voir [Validation par les tests acid](acid-tests-verification.fr.md) pour l'exécution, la configuration des adaptateurs et l'interprétation des résultats.

Voir [Binding natif wgpu](native-binding.md) pour la génération et la liaison.

---

## 💻 Commandes Utiles

### Exécuter la suite de tests (Fast-Track JVM)
```bash
./gradlew :wgpu4k-native:jvmTest
```

### Lancer tous les tests (cibles de l'hôte)
```bash
./gradlew allTests
```

### Compiler localement le site MkDocs
```bash
mkdocs build -f docs/mkdocs.yml
```
