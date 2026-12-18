CREATE TABLE IF NOT EXISTS battlefields (
    id INT PRIMARY KEY,
    width INT NOT NULL,
    height INT NOT NULL
);

CREATE TABLE IF NOT EXISTS battlefield_cells (
    id SERIAL PRIMARY KEY,
    battlefield_id INT NOT NULL REFERENCES battlefields (id) ON DELETE CASCADE,
    x INT NOT NULL,
    y INT NOT NULL
);

CREATE TABLE IF NOT EXISTS combatunits (
    id SERIAL PRIMARY KEY,
    speed INT NOT NULL,
    health INT NOT NULL,
    attack_range INT NOT NULL,
    damage INT NOT NULL
);

CREATE TABLE IF NOT EXISTS combatunits_cells (
    id SERIAL PRIMARY KEY,
    combatunits_id INT NOT NULL REFERENCES combatunits (id) ON DELETE CASCADE,
    x INT NOT NULL,
    y INT NOT NULL
);

CREATE TABLE IF NOT EXISTS staticobjects (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS staticobjects_cells (
    id SERIAL PRIMARY KEY,
    staticobjects_id INT NOT NULL REFERENCES staticobjects (id) ON DELETE CASCADE,
    x INT NOT NULL,
    y INT NOT NULL
);
