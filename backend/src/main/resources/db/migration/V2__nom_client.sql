-- Les utilisateurs déjà présents sont conservés et reçoivent un libellé neutre.
ALTER TABLE utilisateurs ADD COLUMN nom_complet VARCHAR(120) NOT NULL DEFAULT 'Utilisateur de démonstration';
