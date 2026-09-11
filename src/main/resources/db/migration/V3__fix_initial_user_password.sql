UPDATE users
SET password_hash = '$argon2id$v=19$m=16384,t=2,p=1$6eNSRe3AEWXCsRSjDsnK/A$yFNsdl5MYwBUxAZ1l3uKmk5Jg0TCwS6zzWRAwy9+lO8',
    updated_at = CURRENT_TIMESTAMP
WHERE email = 'usuario1@exemplo.com';