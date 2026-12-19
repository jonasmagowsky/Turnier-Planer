-- Ein Turnier = ein JSON-Dokument (data) plus abgeleitete Spalten für Listen und Auswertungen.
create table tournament
(
    id         varchar(64) primary key,
    name       varchar(255) not null,
    event_date date,
    mode       varchar(20)  not null,
    champion   varchar(255),
    data       jsonb        not null,
    created_at timestamptz  not null,
    updated_at timestamptz  not null,
    version    bigint       not null default 0
);

create index idx_tournament_event_date on tournament (event_date desc);
