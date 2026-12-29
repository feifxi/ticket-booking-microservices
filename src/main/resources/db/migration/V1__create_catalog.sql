CREATE TABLE catalog_event (
  id        uuid PRIMARY KEY,
  version   bigint       NOT NULL,
  name      varchar(200) NOT NULL,
  venue     varchar(200) NOT NULL,
  starts_at timestamptz  NOT NULL
);

CREATE INDEX catalog_event_starts_at_idx ON catalog_event (starts_at);

CREATE TABLE catalog_seat (
  id          uuid PRIMARY KEY,
  event_id    uuid           NOT NULL REFERENCES catalog_event (id),
  row_label   varchar(5)     NOT NULL,
  seat_number integer        NOT NULL,
  price       numeric(12, 2) NOT NULL CHECK (price >= 0),
  UNIQUE (event_id, row_label, seat_number)
);
