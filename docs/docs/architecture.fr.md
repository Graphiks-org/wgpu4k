# Architecture

`:wgpu4k` est le backend WebGPU de ce dépôt : il implémente le contrat WebGPU
public de Graphiks (`org.graphiks.webgpu`) au-dessus de l'API C wgpu-native
(`webgpu.h`). Cette page décrit la conception en couches, le modèle de threads
et les divergences délibérées du contrat que tout relecteur doit connaître : la
`ArrayBuffer` empruntée d'une plage mappée, l'absence d'un `GPUDevice.lost`
commun, et les deltas du moteur (pas de synchronisation implicite du device,
champs de limites indéfinis refusés, pas de callback de journalisation).

## Couches

| Couche | Emplacement | Rôle |
| --- | --- | --- |
| Bindings générés | `:wgpu4k-native` → `org.graphiks.wgpu.native` | sortie kextract sur la release wgpu-native figée (`webgpu.h`) ; jamais éditée à la main |
| Runtime & mailbox | `wgpu4k/.../internal/WgpuRuntime.kt`, `CallbackMailbox.kt`, `PendingOperation.kt` | appels directs, règlements de callbacks explicitement progressés et suivi de possession |
| Sessions device & possession des ressources | `wgpu4k/.../internal/DeviceSession.kt`, `OwnedReference.kt` | références adapter/device/queue possédées par la session ; ressources possédées individuellement par l'appelant |
| Wrappers & mappers | `wgpu4k/.../*.kt`, `wgpu4k/.../mapper/*` | une classe `Wgpu*` par interface WebGPU ; tables explicites de descripteurs/énumérations par nom |
| Point d'entrée public | `wgpu4k/.../WgpuContext.kt`, `Adapter.kt`, `Device.kt` | `WgpuContext.create(config)` → `requestAdapter` → `requestDevice` |

### Couche de possession du toolkit

`wgpu4k-webgpu-toolkit` → `wgpu4k` ajoute la durée de vie GPU, un propriétaire
fixé à un thread du système et la progression, les cibles natives retenues avec
choix d’un adapter compatible et les frames à portée définie, ainsi que les
fenêtres desktop et leur boucle sur le thread principal du processus sur JVM,
macOS ARM64 et Linux x64. Il reprend les cibles Kotlin du backend et ne
dépend pas de Compose. La démo utilise les factories publiques
du toolkit et conserve sa scène, ses contrôles et son redémarrage côté application.
Voir [wgpu4k toolkit](toolkit.fr.md) pour la possession, la libération des vues
mobiles, les modes de progression et la couverture réellement exécutée.

### Bindings générés

Le package `org.graphiks.wgpu.native` est généré par kextract depuis la
release wgpu-native figée dans `bindings/wgpu.lock.json` (voir
[Binding natif wgpu](native-binding.fr.md)). Le backend le consomme tel quel :
aucune constante numérique n'est jamais supposée, et chaque conversion
d'énumération/drapeau passe par une table de constantes nommées dans
`mapper/Enums.kt` et ses voisins.

### Threads et progression choisis par le consommateur

Le backend `:wgpu4k` ne crée **aucun worker, dispatcher ou job de pompe**. Les downcalls,
y compris l'émission des requêtes asynchrones, s'exécutent sur l'appelant.
L'application choisit ses threads, l'ordre, la fréquence et l'annulation.

Appeler explicitement `WgpuContext.processEvents()` : un lot fini de mailbox,
`wgpuInstanceProcessEvents`, un appel `wgpuInstanceWaitAny(0)` (le balayage de
progression en mode sondage du moteur), puis un autre lot fini. La progression concurrente
ou réentrante est refusée. Les callbacks d'erreur utilisateur s'exécutent sur cet
appelant ; aucune méthode suspendue/await ne pompe implicitement.
Les erreurs non capturées sont transmises au callback du descripteur sans
historique interne. Sans callback, ou s'il lève une exception, stderr reçoit le
type et le message de l'erreur GPU ; les exceptions du callback incluent aussi
leur stack trace sans interrompre la progression. La journalisation et la
conservation des erreurs appartiennent à l'application — l'en-tête du moteur
n'offre aucun callback de journalisation à enregistrer.
Annuler une attente n'annule pas
la livraison native : ses résultats tardifs sont libérés pendant la progression.
La fin native et le transfert de possession Kotlin sont suivis séparément.

Le moteur n'a pas de synchronisation native du device partagé : demander
`WgpuConfig(implicitDeviceSynchronization = true)` **fait refuser la requête
device** (le moteur n'annonce pas de feature `ImplicitDeviceSynchronization`).
Le défaut `false` laisse à l'appelant la synchronisation externe des appels
hors encodage, dont la progression qui ticke les devices. Aucune option ne
supprime cette responsabilité — c'est une politique de validation, pas une
feature ordonnançable.

Chaque tâche possède exclusivement son encoder et ses passes. Les ressources
immutables peuvent être partagées entre encoders indépendants. Joindre les tâches
avant publication des command buffers et ordonner la queue côté application.
Ne jamais courir map/unmap, accès mappés, destroy ou close contre l'utilisation.

Les scopes d'erreur sont **locaux au thread OS** : push, appels validés et
émission native du pop doivent garder le même thread. Un single-thread executor
possédé par le consommateur convient sur JVM ;
`Dispatchers.Default.limitedParallelism(1)` ne garantit pas cette identité.

### Sessions device et ressources possédées par l'appelant

Une `DeviceSession` possède la référence d'adapter qu'elle a acquise
(`wgpuAdapterAddRef`), le device et sa file. Chaque wrapper de ressource possède
individuellement sa référence native via un `OwnedReference` local :

- les objets **à simple refcount** (samplers, layouts, pipelines, encodeurs…)
  sont libérés par `close()` immédiatement ;
- les objets **à destruction** (buffers, textures, query sets) sont détruits
  par `close()`, qui libère immédiatement leur référence native ensuite.

L'appelant ferme les ressources avant leur device. Fermer une session libère sa
file, pas les wrappers de ressources : oublier close peut provoquer une fuite.
Les références device/adapter restent possédées jusqu'au règlement explicite de
la perte et de la quiescence des routes. Aucun registre, finalizer ou nettoyage
implicite par le GC n'est ajouté. Les actions natives s'exécutent sur l'appelant.

`close()` est idempotent. Les buffers, textures et query sets ne conservent plus
de handle détruit pour une validation tardive. Les métadonnées copiées restent
lisibles ; toute utilisation d'un handle fermé lève `IllegalStateException`
avant un appel natif. Les gardes ne protègent pas une course utilisation/close :
arrêter et joindre les utilisateurs, puis régler les opérations en attente avant
la fermeture. Un résultat asynchrone non réclamé reste possédé par son opération
jusqu'au transfert à l'appelant.

La livraison de la perte a une forme propre au moteur : le destroy du device
via les wrappers produit la perte Destroyed synthétisée, que la progression
explicite règle sur les chemins du wrapper. Un destroy natif brut (hors
wrappers) ne livre aucune perte — le moteur n'enregistre pas de
`DeviceLostClosure` aujourd'hui, donc la livraison de la perte pour un destroy
non géré attend un correctif du packer. Une requête device qui échoue à la
validation en synchrone renvoie NULL depuis le moteur ; le wrapper lève une
`IllegalStateException` au lieu de livrer un callback ou une perte.

### Wrappers, gardes et mappers

Chaque wrapper de ressource `Wgpu*` possède sa référence native ; `WgpuQueue`
emprunte seulement celle de la session. Les mappers castent les objets
WebGPU vers leurs wrappers wgpu ; la validation WebGPU du moteur vérifie les usages
inter-device. Les
passe-encoders libèrent leur handle sur `end()` et l'encodeur de render bundle
sur `close()`, donc chacun porte une garde Kotlin qui refuse les commandes
tardives avec une `IllegalStateException` **avant** le downcall — `finish()` du
command encoder ou du bundle encoder ne libère **pas** délibérément, donc
finir deux fois est laissé à la validation du moteur. Les labels sont des
métadonnées côté Kotlin : les vues C de label gardent leurs défauts sur chaque
downcall.

Les interfaces externes de render bundle et de passe n'ont pas de close.
`WgpuRenderBundle` implémente `AutoCloseable` : caster un bundle typé par
l'interface vers son wrapper wgpu pour le fermer. `WgpuComputePassEncoder` et
`WgpuRenderPassEncoder` proposent aussi close pour une passe abandonnée après
une exception, sans appeler end implicitement. Les vues temporaires de la passe
de rendu sont libérées sur end comme sur close.

## Mécanique de session du toolkit

Chaque composant du cycle de vie du toolkit garantit un invariant qu'un simple
ordonnancement ne peut pas assurer. Un contributeur modifiant `wgpu4k-webgpu-toolkit` doit savoir à quoi sert chaque
pièce ; les règles
publiques vivent dans [wgpu4k toolkit](toolkit.fr.md).

**Propriétaire d'exécution fixé à un thread.** Le dispatcher d'une session est
fixé à un thread du système et retient le premier thread vu : un changement de
thread échoue immédiatement au lieu de corrompre les scopes d'erreur du moteur,
locaux au thread OS. `limitedParallelism(1)` est sériel sans être fixé, donc un
dispatcher emprunté doit fournir lui-même cette garantie. Le propriétaire refuse
aussi la progression réentrante : les opérations de session ne s'exécutent pas
dans une pompe d'événements, et une pompe ne s'exécute pas dans elle-même.

**Admission.** `gpu.run` associe un mutex non réentrant à un marqueur de contexte
coroutine. Un `run` imbriqué voit le marqueur et rejoint l'admission externe au
lieu de s'interbloquer ; un arrêt attend cette même admission comme barrière de
drain du travail applicatif. `run` enregistre aussi son job auprès du cycle de vie :
c'est ainsi que la perte du device et les erreurs fatales annulent exactement le
travail admis.

**Bootstrap transactionnel.** Le démarrage acquiert les handles natifs dans
l'ordre — contexte, rétention, adapter, device, présentation — et chaque étape
est couverte par une action de rollback dans une transaction ; la rétention
enregistre la sienne avant l'acquisition, couvrant ainsi une annulation pendant
l'acquire. L'annulation de l'appelant n'exécute jamais ce rollback en place : il
appartient à un scope `NonCancellable`, borné par `shutdownTimeout` par
tentative, et rejoué jusqu'à transaction vide. L'échéance de démarrage
s'exécute sur l'horloge GPU réelle, pas sur le scheduler — potentiellement
virtuel — de l'appelant.

**Arrêt par étapes.** Un arrêt libère la présentation, puis ferme device, adapter
et contexte avec un drain entre chaque étape, en n'avançant son compteur d'étape
qu'après succès : une tentative rejouée reprend là où la précédente s'était
arrêtée. Les appelants concurrents partagent une seule tentative en vol ; un
timeout ou un échec préserve les handles non fermés, publie l'état et planifie
une
nouvelle tentative en arrière-plan sur le propriétaire, tandis que
l'application reste libre de rappeler `shutdown()`.

**Générations de cible.** L'identité native d'une cible est un compteur de
génération. Le watcher asynchrone de la présentation et un `replaceTarget` en
vol peuvent courir ensemble ; un `detachTarget` dont la génération ne correspond
plus à l'attachement actif ne fait rien, donc un detach tardif ne peut jamais
tuer la nouvelle cible. La rétention revérifie la génération après son `retain`
suspendu, car le handle peut changer d'identité pendant la constitution du bail.

**Acquittement de libération.** Le moteur garde des références natives vers une
surface après que l'application a cessé de l'utiliser : un hôte ne doit donc pas
détruire sa fenêtre ou sa vue de son propre chef. Le `retire()` d'un bail
s'exécute sur le propriétaire de plateforme et ne revient qu'une fois toutes les
références de surface disparues ; une libération échouée ou interrompue reste
enregistrée et rejouable au lieu d'être présumée acquittée.

## La limitation de la `ArrayBuffer` empruntée

`GPUBuffer.getMappedRange` renvoie une `ArrayBuffer` qui **enveloppe la mémoire
réellement mappée** — une vue empruntée, jamais une copie CPU. Dès que le
buffer est unmappé (ou fermé), la mémoire rend au device et la vue est
**invalide**. Ce n'est délibérément **pas gardé** : aucun wrapper ne peut savoir
quelles vues sont encore détenues. Ne lisez ni n'écrivez jamais une vue de
plage mappée après `unmap()` — le faire est un comportement indéfini, pas une
exception Kotlin.

## Contrat WebGPU publié

`GPUBuffer.usage` et `GPUTexture.usage` renvoient des masques typés qui préservent
les bits du descripteur, y compris les bits inconnus. Les `requiredLimits` du
device acceptent des `GPURequiredLimits` partielles : une propriété nulle reste à
la sentinelle indéfinie 32 ou 64 bits de `webgpu.h` ; un zéro explicite
reste zéro. Les limites de stockage par étage de compatibilité passent par la
chaîne `WGPUCompatibilityModeLimits`, que wgpu-packer 31.0.1.0 transmet : la
chaîne est liée quand l'une d'elles est demandée. Le moteur dérive les deux
limites par étage de la limite par étape de shader — le maximum d'elle-même et
des deux limites par étage demandées — donc une limite par étage demandée peut
la relever, jamais l'abaisser. Les slots nuls des layouts de
pipeline, buffers de vertex, cibles
couleur, attachments de passe et formats de bundle gardent leurs indices et
utilisent leur représentation native vide respective.

Les snapshots de limites relisent ce que C expose réellement : un champ que le
moteur laisse à sa sentinelle `WGPU_LIMIT_*_UNDEFINED` fait refuser tout le
snapshot par une `WgpuUndefinedLimitException` nommant le champ. La capacité
n'est jamais inventée depuis une sentinelle ; élargir le contrat pour un tel
champ est une évolution amont coordonnée, pas un défaut local. Sur wgpu-packer
31.0.1.0, le snapshot du device est complet, et celui de l'adaptateur aussi
sur Vulkan ; sur Metal, le snapshot de l'adaptateur laisse encore un champ
indéfini.

`GPUDevice.awaitLost()` observe un résultat natif `GPUDeviceLostInfo` partagé.
Annuler un observateur ne détruit ni le device ni les autres attentes. Le
consommateur progresse les notifications, même sans autre opération en vol.
Les deux routes sont fermées et leur arrêt prouvé avant le résultat terminal ;
les observateurs tardifs reçoivent le même résultat. `close()` détruit le device ;
les appels suivants à `processEvents()` règlent sa perte (Destroyed synthétisée
côté wrapper) et libèrent les références
device/adapter. Fermer pendant la progression, avec des opérations pertinentes
en vol ou des enfants contexte ouverts lève avant mutation. Arrêter/joindre les
producteurs, régler les résultats, fermer devices/adapters, drainer le teardown,
puis fermer le contexte. `hasPendingOperations()` est un snapshot, pas une barrière
de shutdown ; les routes permanentes inactives et observateurs de perte ne le
maintiennent pas indéfiniment à true.

## Couverture des cibles face à `:wgpu4k-native`

`:wgpu4k-native` publie des bindings pour la matrice servie par le packer : JVM
(runtimes partagés macOS ARM64, Linux x64/ARM64, DLL Windows x64), `macosArm64`
(partagé pour JVM, statique pour K/N), `linuxX64` (partagé, dans le carrier
cinterop relogeable), `linuxArm64` (partagé, JVM), `iosArm64` et
`iosSimulatorArm64` (statique), plus la cible Android compile-seulement. Le
backend `:wgpu4k` déclare la même matrice Kotlin : JVM, Android, `macosArm64`,
`linuxX64` et les deux cibles iOS. Il n'y a pas de cibles tvOS ni `iosX64` —
le packer ne sert aucune archive pour elles. La cible Android compile mais
aucun hôte ne livre encore son `.so` GPU (en attente des archives
`androidNative-*-shared` du packer) :

| Cible | `:wgpu4k-native` | `:wgpu4k` | Statut de validation |
| --- | --- | --- | --- |
| JVM | oui | oui (validée) | tests JVM et suite GPU sur Metal/Vulkan/D3D12 |
| `macosArm64` | oui | oui (validée, Metal) | tests K/N et suite GPU sur Metal |
| `linuxX64` | oui | oui | un hôte Linux avec GPU est requis pour valider |
| iOS (`arm64` + simulateur ARM64) | oui | oui | compilée, binaires de test désactivés comme `:wgpu4k-native` — la validation exige un device ou un simulateur démarré |
| Android | compile, pas de `.so` GPU | oui | compile ; le runtime attend les archives `androidNative-*-shared` du packer |

Sur Android, la vue empruntée de `getMappedRange` et le chemin rapide
d'upload passent par les fabriques publiques de `webgpu-api` :
`wrap(address, size)` pour la vue empruntée, et l'adresse du `ByteBuffer`
direct pour l'upload, avec repli par copie dès que l'accesseur d'adresse est
indisponible — le même contrat de dégradation que l'actual JVM. La dépendance
`suite-acid-tests` vit dans un source set de test intermédiaire desktop
uniquement, car la suite acid publiée n'a pas de variantes Apple mobiles.
Le témoin acid du contrat public (`PublicContractGpuTest`) tourne via les tâches
desktop standards ; les tests GPU communs tournent aussi sur les simulateurs
Apple. Les utilitaires de test signalent l'absence d'adapter, tandis que la CI
CPU stricte exige un adapter. Les runtimes JVM et Android partagent leurs
actuals de verrou via un source set `jvmSharedMain`.

## Règles de possession pour l'appelant

- fermez les **sessions avant leur runtime**, et les adapters/devices en ordre
  inverse de création (`WgpuContext.close()` est idempotent, comme chaque
  `close()`) ;
- une ressource appartient à exactement une session de device — la passer à un
  autre device est refusé avant qu'un handle ne soit lu ;
- un command buffer ne peut pas être re-soumis, et un encodeur fini ne doit pas
  être fini à nouveau (le moteur observe les deux comme des erreurs de validation
  non capturées).
