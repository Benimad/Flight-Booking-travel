# Audio Resources for Kids-Learning App

## Structure des fichiers audio

### Sons des lettres arabes
- `arabic/alif.mp3` - Son de la lettre أ
- `arabic/ba.mp3` - Son de la lettre ب
- `arabic/ta.mp3` - Son de la lettre ت
- ... (28 lettres au total)

### Sons des lettres françaises
- `french/a.mp3` - Son de la lettre A
- `french/b.mp3` - Son de la lettre B
- `french/c.mp3` - Son de la lettre C
- ... (26 lettres au total)

### Sons d'interface utilisateur
- `ui/button_click.mp3` - Son de clic de bouton
- `ui/success.mp3` - Son de réussite
- `ui/error.mp3` - Son d'erreur
- `ui/page_turn.mp3` - Son de changement de page

### Sons d'encouragement
- `encouragement/great_job.mp3` - "Très bien!"
- `encouragement/excellent.mp3` - "Excellent!"
- `encouragement/keep_going.mp3` - "Continue comme ça!"

## Format recommandé
- Format: MP3
- Qualité: 128 kbps
- Durée: 1-3 secondes pour les lettres
- Volume: Normalisé à -12dB

## Notes pour les développeurs
Les fichiers audio doivent être placés dans le dossier `assets/sounds/` et chargés via le `SoundPlayer` utility class.