const fs = require('fs');
const path = require('path');
const archiver = require('archiver');

// Créer le fichier ZIP
const output = fs.createWriteStream('boutique-angular-project.zip');
const archive = archiver('zip', {
  zlib: { level: 9 } // Niveau de compression maximum
});

// Écouter les événements
output.on('close', function() {
  console.log('✅ Archive créée avec succès !');
  console.log(`📦 Taille: ${archive.pointer()} bytes`);
  console.log('📁 Fichier: boutique-angular-project.zip');
});

archive.on('error', function(err) {
  console.error('❌ Erreur lors de la création de l\'archive:', err);
  throw err;
});

// Connecter l'archive au flux de sortie
archive.pipe(output);

// Ajouter tous les fichiers du projet
console.log('📦 Création de l\'archive en cours...');

// Ajouter les fichiers de configuration
archive.file('package.json', { name: 'package.json' });
archive.file('angular.json', { name: 'angular.json' });
archive.file('tsconfig.json', { name: 'tsconfig.json' });
archive.file('tsconfig.app.json', { name: 'tsconfig.app.json' });

// Ajouter le dossier src complet
archive.directory('src/', 'src');

// Exclure node_modules et autres dossiers inutiles
const excludeDirs = ['node_modules', 'dist', '.git', '.angular'];

// Finaliser l'archive
archive.finalize();