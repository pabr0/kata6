CREATE TABLE IF NOT EXISTS people (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    birthday INTEGER NOT NULL
);

INSERT INTO people (id, name, birthday) VALUES
    (1, 'Ana Garcia', 631152000),
    (2, 'Luis Perez', 694224000),
    (3, 'Marta Suarez', 757382400),
    (4, 'Carlos Ramos', 820454400),
    (5, 'Elena Santana', 883612800);
