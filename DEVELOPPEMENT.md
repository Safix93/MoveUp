# MoveUp : notes de développement

## Publier une version

**Releases › Draft a new release** → *Choose a tag* : tapez `v1.0.0` (puis `v1.0.1`, `v1.1.0`…) → *Create new tag* → **Publish release**.
En 5 minutes environ, GitHub construit l'APK signé et l'ajoute à la Release. Le lien `releases/latest/download/moveup.apk` pointe toujours vers la dernière version.
Le rapport de chaque construction est publié sur la branche `ci-logs`.

## Clé de signature

4 secrets (Settings › Secrets and variables › Actions) : `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
Ne mettez jamais la clé dans le dépôt (exclue par `.gitignore`).

## Automatisation

- `.github/workflows/build.yml` : déclencheurs uniquement.
- `scripts/ci-check.sh` : compilation de contrôle et tests à chaque envoi sur `main`.
- `scripts/ci-release.sh` : APK signé pour chaque Release.

## Structure

```
app/src/main/java/com/moveup/app/
  data/      Room (exercices, séances, séries, objectifs) et préférences
  domain/    calculs : progression, records, statistiques, objectifs
  i18n/      traduction français / anglais (tr("…", "…"))
  ui/        écrans Compose
```
