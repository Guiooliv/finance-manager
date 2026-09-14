INSERT INTO users (name, email, password_hash, created_at)
SELECT
    'usuario1',
    'usuario1@exemplo.com',
    '$argon2id$v=19$m=16384,t=2,p=1$pLRNnC7lUw23n7oWinvKIg$/TUULXoO3qxFviPZryT1lmNzbrDaAg87Rzv2MYBJzaM', /* usuario1@ */
    CURRENT_TIMESTAMP
    WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE name = 'usuario1'
);

INSERT INTO users (name, email, password_hash, created_at)
SELECT
    'usuario2',
    'usuario2@exemplo.com',
    '$argon2id$v=19$m=16384,t=2,p=1$5QPSQpPbjetuhul+042XKQ$W9XIWRYcTk6n38Z+coj7ZiNtaDFDO5qLgH2NnFlRpuI', /* usuario2@ */
    CURRENT_TIMESTAMP
    WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE name = 'usuario2'
);